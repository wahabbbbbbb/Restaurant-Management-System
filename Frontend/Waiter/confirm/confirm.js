const API_BASE = "http://localhost:8080";
const WAITER_ID = parseInt(sessionStorage.getItem("userId") || "0", 10);

let pendingOrders = [];
let currentViewingOrder = null;
let editableMenu = [];

function formatMoney(n) {
  return "£" + Number(n).toFixed(2);
}

function calcTotalFromItems(items) {
  return items.reduce(
    (sum, it) => sum + (it.quantity || 0) * (it.item?.price || 0),
    0,
  );
}

function isValidOrder(order) {
  return order && order.id != null;
}

let toastTimer = null;
function showToast(message, type = "success") {
  const toast = document.getElementById("toast");
  toast.className = "toast";
  toast.textContent = message;
  toast.classList.add(type === "error" ? "toast-error" : "toast-success");
  toast.classList.add("show");

  if (toastTimer) clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    toast.classList.remove("show");
  }, 2000);
}

async function loadMenu() {
  const response = await fetch(`${API_BASE}/menu`);
  if (!response.ok) {
    throw new Error("Failed to fetch menu");
  }
  editableMenu = await response.json();
}

async function loadPendingOrders() {
  try {
    const response = await fetch(`${API_BASE}/orders/byStatus?status=PENDING`);
    if (!response.ok) {
      throw new Error("Failed to fetch pending orders");
    }

    pendingOrders = await response.json();
    renderPending();
  } catch (error) {
    console.error("Error loading pending orders:", error);
    showToast("Failed to load pending orders", "error");
  }
}

async function loadOrderItems(orderId) {
  const response = await fetch(`${API_BASE}/order_item/byOrder/${orderId}`);
  if (!response.ok) {
    throw new Error("Failed to fetch order items");
  }
  return await response.json();
}

async function renderViewModal(order) {
  const modalItems = document.getElementById("modal-items");
  const modalTotal = document.getElementById("modal-total");

  try {
    const items = await loadOrderItems(order.id);
    order.items = items;
    order.total = calcTotalFromItems(items);

    modalItems.innerHTML = "";

    if (items.length === 0) {
      modalItems.innerHTML = `<div class="modal-row"><span class="item-name">No items in this order.</span></div>`;
      modalTotal.textContent = formatMoney(0);
      return;
    }

    items.forEach((it) => {
      const row = document.createElement("div");
      row.className = "modal-row";
      row.innerHTML = `
        <div class="modal-item-left">
          <button class="qty-btn minus">
            ${it.quantity === 1 ? `<img src="../../Waiter/assets/Bin.png" class="bin-icon">` : "−"}
          </button>
          <span class="qty">${it.quantity}</span>
          <button class="qty-btn plus">+</button>
          <span class="item-name">${it.item?.name || "Unknown item"}</span>
        </div>
        <span class="item-total">${formatMoney((it.quantity || 0) * (it.item?.price || 0))}</span>
      `;

      row.querySelector(".minus").addEventListener("click", async () => {
        if (it.quantity === 1) {
          await deleteOrderItem(it.id);
        } else {
          await updateOrderItemQuantity(it.id, it.quantity - 1);
        }
        await renderViewModal(order);
        renderPending();
      });

      row.querySelector(".plus").addEventListener("click", async () => {
        await updateOrderItemQuantity(it.id, it.quantity + 1);
        await renderViewModal(order);
        renderPending();
      });

      modalItems.appendChild(row);
    });

    modalTotal.textContent = formatMoney(calcTotalFromItems(items));
  } catch (error) {
    console.error("Error rendering modal:", error);
    modalItems.innerHTML = `<div class="modal-row"><span class="item-name">Failed to load order items.</span></div>`;
    modalTotal.textContent = formatMoney(0);
  }
}

function openModal(order) {
  currentViewingOrder = order;
  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";
  document.getElementById("modal-title").textContent =
    `Order #${order.id} (Table ${tableDisplay})`;
  document.getElementById("modal-overlay").classList.add("open");
  renderViewModal(order);
}

function closeModal() {
  document.getElementById("modal-overlay").classList.remove("open");
  renderPending();
}

document.addEventListener("click", (e) => {
  if (e.target?.id === "modal-overlay") closeModal();
});

document.addEventListener("keydown", (e) => {
  if (e.key === "Escape") closeModal();
});

async function createOrderItem(orderId, menuId) {
  const response = await fetch(`${API_BASE}/order_item/create`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      order_id: String(orderId),
      menu_id: String(menuId),
      quantity: "1",
      request: "",
    }),
  });

  if (!response.ok) {
    throw new Error("Failed to add item to order");
  }
}

async function updateOrderItemQuantity(orderItemId, quantity) {
  const response = await fetch(`${API_BASE}/order_item/updateQuantity`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      order_item_id: String(orderItemId),
      quantity: String(quantity),
    }),
  });

  if (!response.ok && response.status !== 204) {
    throw new Error("Failed to update item quantity");
  }
}

async function deleteOrderItem(orderItemId) {
  const response = await fetch(`${API_BASE}/order_item/delete`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      order_item_id: String(orderItemId),
    }),
  });

  if (!response.ok && response.status !== 204) {
    throw new Error("Failed to delete item");
  }
}

function openEditModal(order) {
  const overlay = document.getElementById("edit-overlay");
  const menuContainer = document.getElementById("edit-menu");
  const totalEl = document.getElementById("edit-total");

  menuContainer.innerHTML = "";

  editableMenu.forEach((item) => {
    const card = document.createElement("div");
    card.className = "menu-item-card";
    card.innerHTML = `
      <img class="menu-item-img" src="../../Customer/${item.image}" alt="${item.name}" />
      <span class="menu-item-name">${item.name}</span>
      <span class="menu-item-price">£${Number(item.price).toFixed(2)}</span>
      <button class="add-btn">Add</button>
    `;

    card.querySelector(".add-btn").addEventListener("click", async () => {
      try {
        await createOrderItem(order.id, item.id);
        const refreshedItems = await loadOrderItems(order.id);
        order.items = refreshedItems;
        order.total = calcTotalFromItems(refreshedItems);
        totalEl.textContent = formatMoney(order.total);
        await renderViewModal(order);
        renderPending();
      } catch (error) {
        console.error("Error adding menu item:", error);
        showToast("Failed to add item", "error");
      }
    });

    menuContainer.appendChild(card);
  });

  totalEl.textContent = formatMoney(calcTotalFromItems(order.items || []));
  overlay.classList.add("open");
}

async function confirmOrder(orderId, cardEl) {
  if (!WAITER_ID || WAITER_ID === 0) {
    showToast("Could not identify waiter. Please log in again.", "error");
    return;
  }

  const order = pendingOrders.find((o) => o.id === orderId);
  if (!order || !isValidOrder(order)) {
    showToast(`Order #${orderId} is invalid and cannot be confirmed`, "error");
    return;
  }

  const items = await loadOrderItems(orderId);
  if (items.length === 0) {
    showToast(
      `Order #${orderId} has no items and cannot be confirmed`,
      "error",
    );
    return;
  }

  if (cardEl) cardEl.classList.add("removing");

  try {
    const response = await fetch(`${API_BASE}/orders/confirmOrder`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        order_id: String(orderId),
        waiter_id: String(WAITER_ID),
        status_confirmed: "CONFIRMED",
      }),
    });

    if (!response.ok) {
      throw new Error("Failed to confirm order");
    }

    setTimeout(async () => {
      pendingOrders = pendingOrders.filter((o) => o.id !== orderId);
      renderPending();
      showToast(`Order #${orderId} confirmed`, "success");
      await loadPendingOrders();
    }, 350);
  } catch (error) {
    console.error("Error confirming order:", error);
    showToast(`Failed to confirm order #${orderId}`, "error");
  }
}

async function cancelOrder(orderId, cardEl) {
  const order = pendingOrders.find((o) => o.id === orderId);
  if (!order || !isValidOrder(order)) {
    showToast(`Order #${orderId} is invalid and cannot be cancelled`, "error");
    return;
  }

  try {
    const response = await fetch(`${API_BASE}/orders/cancelOrder`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        order_id: String(orderId),
        status_canceled: "CANCELED",
      }),
    });

    if (!response.ok) {
      throw new Error("Failed to cancel order");
    }

    if (cardEl) cardEl.classList.add("removing");

    setTimeout(async () => {
      pendingOrders = pendingOrders.filter((o) => o.id !== orderId);
      renderPending();
      showToast(`Order #${orderId} cancelled`, "error");
      await loadPendingOrders();
    }, 350);
  } catch (error) {
    console.error("Error cancelling order:", error);
    showToast(`Failed to cancel order #${orderId}`, "error");
  }
}

function renderPending() {
  const list = document.getElementById("confirm-orders-list");
  const empty = document.getElementById("confirm-empty");

  list.innerHTML = "";

  if (pendingOrders.length === 0) {
    empty.style.display = "block";
    return;
  }

  empty.style.display = "none";

  pendingOrders.forEach((order) => {
    const card = document.createElement("div");
    card.className = "order-card confirm-card";

    const valid = isValidOrder(order);
    const total = Number(order.total ?? 0);
    const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";

    // Check if this waiter is assigned to the order's table
    const tableWaiterId = order.table?.waiter?.id;
    const isAssigned =
      tableWaiterId != null && String(tableWaiterId) === String(WAITER_ID);

    if (!isAssigned) {
      showToast("Only the assigned waiter can confirm this order", "error");
      return;
    }

    card.innerHTML = `
      <div class="order-main">
        <div class="order-title">Order #${order.id} (Table ${tableDisplay})</div>
        <div class="order-sub">${valid ? "Pending confirmation" : "Invalid order (cannot confirm)"}</div>
        <div class="order-sub"><strong>${formatMoney(total)}</strong></div>
        ${!isAssigned ? `<div class="order-sub" style="color:#e57373;font-size:11px;">You are not assigned to this table</div>` : ""}
      </div>
    `;

    card.addEventListener("click", () => openModal(order));

    const actions = document.createElement("div");
    actions.className = "confirm-actions";

    const confirmBtn = document.createElement("button");
    confirmBtn.className = "confirm-btn";
    confirmBtn.textContent = "Confirm";
    confirmBtn.disabled = !valid || !isAssigned;
    confirmBtn.title = !isAssigned
      ? "Only the assigned waiter can confirm this order"
      : "";
    confirmBtn.addEventListener("click", async (e) => {
      e.stopPropagation();
      await confirmOrder(order.id, card);
    });

    const cancelBtn = document.createElement("button");
    cancelBtn.className = "cancel-btn";
    cancelBtn.textContent = "Cancel";
    cancelBtn.disabled = !isAssigned;
    cancelBtn.title = !isAssigned
      ? "Only the assigned waiter can cancel this order"
      : "";
    cancelBtn.addEventListener("click", async (e) => {
      e.stopPropagation();
      await cancelOrder(order.id, card);
    });

    actions.appendChild(confirmBtn);
    actions.appendChild(cancelBtn);
    card.appendChild(actions);
    list.appendChild(card);
  });
}

document.addEventListener("DOMContentLoaded", async () => {
  document.getElementById("modal-close").addEventListener("click", closeModal);

  document.getElementById("modal-edit").addEventListener("click", () => {
    if (!currentViewingOrder) return;
    openEditModal(currentViewingOrder);
  });

  document.getElementById("edit-close").addEventListener("click", () => {
    document.getElementById("edit-overlay").classList.remove("open");
  });

  try {
    await loadMenu();
    await loadPendingOrders();
  } catch (error) {
    console.error(error);
  }
});
