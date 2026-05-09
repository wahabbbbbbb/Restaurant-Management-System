const API_BASE = "http://localhost:8080";
const WAITER_ID = 1;
const LATE_THRESHOLD_MS = 15 * 60 * 1000;

let pendingOrders = [];
let readyOrders = [];
let paymentOrders = [];
let previousOrders = [];
let currentViewingOrder = null;
let editableMenu = [];
let isPreviousPanelOpen = false;
let isAlertsPanelOpen = false;
let myAlerts = [];
let sharedAlerts = [];
let hasLoadedReadyOrdersOnce = false;
let knownReadyOrderIds = new Set();
let currentFilter = "all";

const previousToggle = document.getElementById("previous-toggle");
const previousPanel = document.getElementById("previous-panel");
const previousContainer = document.getElementById("previous-orders");
const previousBackdrop = document.getElementById("previous-backdrop");

const alertsToggle = document.getElementById("alerts-toggle");
const alertsPanel = document.getElementById("alerts-panel");
const alertsBackdrop = document.getElementById("alerts-backdrop");
const alertsMineContainer = document.getElementById("alerts-mine");
const alertsSharedContainer = document.getElementById("alerts-shared");

function formatDuration(ms) {
  const totalSeconds = Math.floor(ms / 1000);
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;
  return minutes + "m " + String(seconds).padStart(2, "0") + "s";
}

function formatMoney(n) {
  return "£" + Number(n).toFixed(2);
}

function getElapsedText(order) {
  if (!order.timePlaced) return "Unknown";
  const startedAt = new Date(order.timePlaced).getTime();
  return formatDuration(Date.now() - startedAt);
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

function isLate(order) {
  if (!order.timePlaced) return false;
  const startedAt = new Date(order.timePlaced).getTime();
  return (
    Date.now() - startedAt > LATE_THRESHOLD_MS &&
    order.status !== "DELIVERED" &&
    order.status !== "CANCELED"
  );
}

function getOrderSortTime(order) {
  if (order.timeDelivered) return new Date(order.timeDelivered).getTime();
  if (order.timePlaced) return new Date(order.timePlaced).getTime();
  return 0;
}

function sortOrdersForDisplay(orders) {
  return orders.slice().sort((a, b) => {
    const lateA = isLate(a) ? 1 : 0;
    const lateB = isLate(b) ? 1 : 0;

    if (lateA !== lateB) {
      return lateB - lateA;
    }

    const timeA = a.timePlaced ? new Date(a.timePlaced).getTime() : 0;
    const timeB = b.timePlaced ? new Date(b.timePlaced).getTime() : 0;
    return timeA - timeB;
  });
}

function getCurrentWaiterId() {
  const sessionId = sessionStorage.getItem("userId");
  return sessionId ? String(sessionId) : String(WAITER_ID);
}

function isOrderAssignedToCurrentWaiter(order) {
  const tableWaiterId = order?.table?.waiter?.id;
  if (tableWaiterId == null) {
    return false;
  }
  return String(tableWaiterId) === getCurrentWaiterId();
}

function getAssignmentWarningHtml(order) {
  return isOrderAssignedToCurrentWaiter(order)
    ? ""
    : `<div class="order-sub not-assigned">Not your table</div>`;
}

function getTimeAgo(timestamp) {
  const diff = Math.floor((Date.now() - timestamp) / 1000);
  const mins = Math.floor(diff / 60);
  const secs = diff % 60;
  if (mins === 0) return `${secs}s ago`;
  return `${mins}m ${secs}s ago`;
}

let toastTimer = null;
function showToast(message, type = "success") {
  let toast = document.getElementById("toast");

  if (!toast) {
    toast = document.createElement("div");
    toast.id = "toast";
    toast.className = "toast";
    toast.setAttribute("aria-live", "polite");
    document.body.appendChild(toast);
  }

  toast.className = "toast";
  toast.textContent = message;

  if (type === "error") {
    toast.classList.add("toast-error");
  } else if (type === "info") {
    toast.classList.add("toast-info");
  } else {
    toast.classList.add("toast-success");
  }

  toast.classList.add("show");

  if (toastTimer) clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    toast.classList.remove("show");
  }, 2600);
}

function markReadyNotifications(orders) {
  const currentAssignedReadyIds = new Set(
    orders
      .filter((order) => isOrderAssignedToCurrentWaiter(order))
      .map((order) => String(order.id)),
  );

  if (!hasLoadedReadyOrdersOnce) {
    knownReadyOrderIds = currentAssignedReadyIds;
    hasLoadedReadyOrdersOnce = true;
    return;
  }

  const newReadyOrders = orders.filter(
    (order) =>
      isOrderAssignedToCurrentWaiter(order) &&
      !knownReadyOrderIds.has(String(order.id)),
  );

  newReadyOrders.forEach((order) => {
    const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";
    showToast(
      `🔔 Order #${order.id} for Table ${tableDisplay} is ready`,
      "info",
    );
  });

  knownReadyOrderIds = currentAssignedReadyIds;
}

async function loadMenu() {
  const response = await fetch(`${API_BASE}/menu`);
  if (!response.ok) {
    throw new Error("Failed to fetch menu");
  }
  editableMenu = await response.json();
}

async function loadPendingOrders() {
  const response = await fetch(`${API_BASE}/orders/byStatus?status=PENDING`);
  if (!response.ok) {
    throw new Error("Failed to fetch pending orders");
  }
  pendingOrders = await response.json();
}

async function loadReadyOrders() {
  const response = await fetch(`${API_BASE}/orders/current`);
  if (!response.ok) {
    throw new Error("Failed to fetch current orders");
  }

  const orders = await response.json();
  readyOrders = orders.filter((o) => o.status === "PREPARED");
  markReadyNotifications(readyOrders);
}

async function loadPaymentOrders() {
  const response = await fetch(`${API_BASE}/orders/payments`);
  if (!response.ok) {
    throw new Error("Failed to fetch payment orders");
  }

  paymentOrders = await response.json();
}

async function loadPreviousOrders() {
  const response = await fetch(`${API_BASE}/orders/previous`);
  if (!response.ok) {
    throw new Error("Failed to fetch previous orders");
  }

  previousOrders = await response.json();
}

async function loadAlerts() {
  const waiterId = getCurrentWaiterId();

  const [mineResponse, sharedResponse] = await Promise.all([
    fetch(`${API_BASE}/alerts/waiter/${waiterId}/mine`),
    fetch(`${API_BASE}/alerts/shared`),
  ]);

  if (!mineResponse.ok || !sharedResponse.ok) {
    throw new Error("Failed to fetch alerts");
  }

  myAlerts = await mineResponse.json();
  sharedAlerts = await sharedResponse.json();
}

async function loadAllCurrentData() {
  try {
    await Promise.all([
      loadMenu(),
      loadPendingOrders(),
      loadReadyOrders(),
      loadPaymentOrders(),
      loadPreviousOrders(),
      loadAlerts(),
    ]);
    renderOrders();
    renderPreviousOrders();
    renderAlerts();
  } catch (error) {
    console.error("Error loading current orders:", error);
    document.getElementById("message").textContent =
      "Failed to load current orders.";
  }
}

async function refreshOrdersOnly() {
  try {
    await Promise.all([
      loadPendingOrders(),
      loadReadyOrders(),
      loadPaymentOrders(),
      loadPreviousOrders(),
      loadAlerts(),
    ]);
    renderOrders();
    renderPreviousOrders();
    renderAlerts();
  } catch (error) {
    console.error("Error refreshing current orders:", error);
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
  const modalItems = document.getElementById("current-modal-items");
  const modalTotal = document.getElementById("current-modal-total");

  try {
    const items = await loadOrderItems(order.id);
    order.items = items;
    order.total = calcTotalFromItems(items);

    modalItems.innerHTML = "";

    if (items.length === 0) {
      modalItems.innerHTML = `
        <div class="modal-row">
          <span class="item-name">No items in this order.</span>
        </div>
      `;
      modalTotal.textContent = formatMoney(0);
      return;
    }

    items.forEach((it) => {
      const row = document.createElement("div");
      row.className = "modal-row";

      const isPendingOrder =
        order.status === "PENDING" && isOrderAssignedToCurrentWaiter(order);

      row.innerHTML = `
        <div class="modal-item-left">
          ${
            isPendingOrder
              ? `
                <button class="qty-btn minus">
                  ${it.quantity === 1 ? `<img src="../../Waiter/assets/Bin.png" class="bin-icon">` : "−"}
                </button>
                <span class="qty">${it.quantity}</span>
                <button class="qty-btn plus">+</button>
              `
              : `
                <span class="qty">${it.quantity}</span>
              `
          }
          <span class="item-name">${it.item?.name || "Unknown item"}</span>
        </div>
        <span class="item-total">${formatMoney((it.quantity || 0) * (it.item?.price || 0))}</span>
      `;

      if (isPendingOrder) {
        row.querySelector(".minus").addEventListener("click", async () => {
          if (it.quantity === 1) {
            await deleteOrderItem(it.id);
          } else {
            await updateOrderItemQuantity(it.id, it.quantity - 1);
          }
          await renderViewModal(order);
          await refreshOrdersOnly();
        });

        row.querySelector(".plus").addEventListener("click", async () => {
          await updateOrderItemQuantity(it.id, it.quantity + 1);
          await renderViewModal(order);
          await refreshOrdersOnly();
        });
      }

      modalItems.appendChild(row);
    });

    modalTotal.textContent = formatMoney(calcTotalFromItems(items));
  } catch (error) {
    console.error("Error rendering modal:", error);
    modalItems.innerHTML = `
      <div class="modal-row">
        <span class="item-name">Failed to load order items.</span>
      </div>
    `;
    modalTotal.textContent = formatMoney(0);
  }
}

function openCurrentModal(order) {
  currentViewingOrder = order;
  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";

  document.getElementById("current-modal-title").textContent =
    `Order #${order.id} (Table ${tableDisplay})`;

  const editBtn = document.getElementById("current-modal-edit");
  editBtn.style.display =
    order.status === "PENDING" && isOrderAssignedToCurrentWaiter(order)
      ? "inline-flex"
      : "none";

  document.getElementById("current-modal-overlay").classList.add("open");
  renderViewModal(order);
}

function closeCurrentModal() {
  document.getElementById("current-modal-overlay").classList.remove("open");
  currentViewingOrder = null;
}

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
  if (!isOrderAssignedToCurrentWaiter(order)) {
    showToast("Only the assigned waiter can edit this order", "error");
    return;
  }

  const overlay = document.getElementById("edit-overlay");
  const menuContainer = document.getElementById("edit-menu");
  const totalEl = document.getElementById("edit-total");
  const currentModalOverlay = document.getElementById("current-modal-overlay");

  menuContainer.innerHTML = "";

  if (currentModalOverlay) {
    currentModalOverlay.classList.remove("open");
  }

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
  const order = pendingOrders.find((o) => o.id === orderId);
  if (!order || !isValidOrder(order)) {
    showToast(`Order #${orderId} is invalid and cannot be confirmed`, "error");
    return;
  }

  if (!isOrderAssignedToCurrentWaiter(order)) {
    showToast("Only the assigned waiter can confirm this order", "error");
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
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        order_id: String(orderId),
        waiter_id: String(getCurrentWaiterId()),
        status_confirmed: "CONFIRMED",
      }),
    });

    if (!response.ok) {
      throw new Error("Failed to confirm order");
    }

    setTimeout(async () => {
      pendingOrders = pendingOrders.filter((o) => o.id !== orderId);
      renderOrders();
      showToast(`✓ Order #${orderId} confirmed`, "success");
      await refreshOrdersOnly();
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

  if (!isOrderAssignedToCurrentWaiter(order)) {
    showToast("Only the assigned waiter can cancel this order", "error");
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
      renderOrders();
      showToast(`✕ Order #${orderId} cancelled`, "error");
      await refreshOrdersOnly();
    }, 350);
  } catch (error) {
    console.error("Error cancelling order:", error);
    showToast(`Failed to cancel order #${orderId}`, "error");
  }
}

async function cancelReadyOrder(orderId, cardEl) {
  const order = readyOrders.find((o) => o.id === orderId);
  if (!order || !isValidOrder(order)) {
    showToast(`Order #${orderId} is invalid and cannot be cancelled`, "error");
    return;
  }

  if (!isOrderAssignedToCurrentWaiter(order)) {
    showToast("Only the assigned waiter can cancel this order", "error");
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
      throw new Error("Failed to cancel ready order");
    }

    if (cardEl) cardEl.classList.add("removing");

    setTimeout(async () => {
      readyOrders = readyOrders.filter((o) => o.id !== orderId);
      renderOrders();
      renderPreviousOrders();
      showToast(`✕ Order #${orderId} cancelled`, "error");
      await refreshOrdersOnly();
    }, 350);
  } catch (error) {
    console.error("Error cancelling ready order:", error);
    showToast(`Failed to cancel order #${orderId}`, "error");
  }
}

async function markDelivered(orderId, cardEl) {
  const order = readyOrders.find((o) => o.id === orderId);
  if (!order) return;

  if (!isOrderAssignedToCurrentWaiter(order)) {
    showToast("Only the assigned waiter can mark this as delivered", "error");
    return;
  }

  if (order.status !== "PREPARED") {
    showToast("Only PREPARED orders can be marked as delivered", "error");
    return;
  }

  try {
    const response = await fetch(`${API_BASE}/orders/confirmDelivery`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        order_id: String(orderId),
        status_delivered: "DELIVERED",
      }),
    });

    if (!response.ok) {
      throw new Error("Failed to mark order as delivered");
    }

    if (cardEl) cardEl.classList.add("removing");

    setTimeout(async () => {
      readyOrders = readyOrders.filter((o) => o.id !== orderId);
      renderOrders();
      renderPreviousOrders();
      showToast(`✓ Order #${orderId} delivered`, "success");
      await refreshOrdersOnly();
    }, 350);
  } catch (error) {
    console.error("Error marking delivered:", error);
    showToast("Failed to mark order as delivered", "error");
  }
}

async function markOrderPaid(orderId, cardEl) {
  const order = paymentOrders.find((o) => o.id === orderId);
  if (!order) return;

  if (!isOrderAssignedToCurrentWaiter(order)) {
    showToast("Only the assigned waiter can mark this payment", "error");
    return;
  }

  try {
    const response = await fetch(`${API_BASE}/orders/markPaid`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        order_id: String(orderId),
      }),
    });

    if (!response.ok) {
      throw new Error("Failed to mark order as paid");
    }

    if (cardEl) cardEl.classList.add("removing");

    setTimeout(async () => {
      paymentOrders = paymentOrders.filter((o) => o.id !== orderId);
      renderOrders();
      showToast(`✓ Order #${orderId} marked as paid`, "success");
      await refreshOrdersOnly();
    }, 350);
  } catch (error) {
    console.error("Error marking paid:", error);
    showToast("Failed to mark payment as paid", "error");
  }
}

async function resolveAlert(alertId) {
  const response = await fetch(`${API_BASE}/alerts/${alertId}/resolve`, {
    method: "PATCH",
  });

  if (!response.ok) {
    throw new Error("Failed to resolve alert");
  }
}

async function shareAlert(alertId) {
  const response = await fetch(`${API_BASE}/alerts/${alertId}/share`, {
    method: "PATCH",
  });

  if (!response.ok) {
    throw new Error("Failed to share alert");
  }
}

async function sendSharedWaiterAlert(order) {
  const tableId = order?.table?.id ?? order?.table;
  if (!tableId) {
    showToast("Could not determine table for alert", "error");
    return;
  }

  try {
    const response = await fetch(`${API_BASE}/alerts/waiter-request`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        table: String(tableId),
        waiter_id: String(getCurrentWaiterId()),
        order_id: String(order.id),
      }),
    });

    if (!response.ok) {
      throw new Error("Failed to send waiter alert");
    }

    await refreshOrdersOnly();
    showToast(`🔔 Shared alert sent for Table ${tableId}`, "info");
  } catch (error) {
    console.error(error);
    showToast("Failed to send shared alert", "error");
  }
}

function makeConfirmCard(order) {
  const card = document.createElement("div");
  card.className = "order-card confirm-card";

  const valid = isValidOrder(order);
  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";
  const isAssigned = isOrderAssignedToCurrentWaiter(order);

  card.innerHTML = `
    <div class="order-main">
      <div class="order-title">Order #${order.id}</div>
      <div class="order-table-line">(Table ${tableDisplay})</div>
      <div class="order-sub"><span class="order-time">${getElapsedText(order)}</span></div>
      ${getAssignmentWarningHtml(order)}
    </div>
  `;

  if (isLate(order)) {
    card.classList.add("late");
  }

  card.addEventListener("click", () => openCurrentModal(order));

  const actions = document.createElement("div");
  actions.className = "confirm-actions-vertical";

  const bellBtn = document.createElement("button");
  bellBtn.className = "alert-btn";
  bellBtn.innerHTML = "🔔";
  bellBtn.title = "Send shared waiter alert";
  bellBtn.disabled = !isAssigned;

  bellBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await sendSharedWaiterAlert(order);
  });

  const confirmBtn = document.createElement("button");
  confirmBtn.className = "confirm-btn";
  confirmBtn.textContent = "Confirm";
  confirmBtn.disabled = !valid || !isAssigned;

  confirmBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await confirmOrder(order.id, card);
  });

  const cancelBtn = document.createElement("button");
  cancelBtn.className = "cancel-btn";
  cancelBtn.textContent = "Cancel";
  cancelBtn.disabled = !isAssigned;

  cancelBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await cancelOrder(order.id, card);
  });

  const btnStack = document.createElement("div");
  btnStack.className = "confirm-btn-stack";
  btnStack.appendChild(confirmBtn);
  btnStack.appendChild(cancelBtn);

  actions.appendChild(bellBtn);
  actions.appendChild(btnStack);

  card.appendChild(actions);

  return card;
}

function makeReadyCard(order) {
  const card = document.createElement("div");
  card.className = "order-card confirm-card ready-card";
  card.dataset.orderId = String(order.id);

  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";
  const isAssigned = isOrderAssignedToCurrentWaiter(order);

  card.innerHTML = `
    <div class="order-main">
      <div class="order-title">Order #${order.id}</div>
      <div class="order-table-line">(Table ${tableDisplay})</div>
      <div class="order-sub">
        <span class="order-time">${getElapsedText(order)}</span>
      </div>
      ${getAssignmentWarningHtml(order)}
    </div>
  `;

  if (isLate(order)) {
    card.classList.add("late");
  }

  if (isAssigned && knownReadyOrderIds.has(String(order.id))) {
    card.classList.add("ready-attention");
  }

  card.addEventListener("click", () => openCurrentModal(order));

  const actions = document.createElement("div");
  actions.className = "confirm-actions-vertical";

  const bellBtn = document.createElement("button");
  bellBtn.className = "alert-btn";
  bellBtn.innerHTML = "🔔";
  bellBtn.title = "Send shared waiter alert";
  bellBtn.disabled = !isAssigned;
  bellBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await sendSharedWaiterAlert(order);
  });

  const deliverBtn = document.createElement("button");
  deliverBtn.className = "confirm-btn";
  deliverBtn.textContent = "Deliver";
  deliverBtn.disabled = order.status !== "PREPARED" || !isAssigned;
  deliverBtn.title = !isAssigned
    ? "Only the assigned waiter can mark this as delivered"
    : "";
  deliverBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await markDelivered(order.id, card);
  });

  const cancelBtn = document.createElement("button");
  cancelBtn.className = "cancel-btn";
  cancelBtn.textContent = "Cancel";
  cancelBtn.disabled = !isAssigned;
  cancelBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await cancelReadyOrder(order.id, card);
  });

  const btnStack = document.createElement("div");
  btnStack.className = "confirm-btn-stack";
  btnStack.appendChild(deliverBtn);
  btnStack.appendChild(cancelBtn);

  actions.appendChild(bellBtn);
  actions.appendChild(btnStack);
  card.appendChild(actions);

  return card;
}

function makePaymentCard(order) {
  const card = document.createElement("div");
  card.className = "order-card payment-card";

  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";
  const isAssigned = isOrderAssignedToCurrentWaiter(order);

  card.innerHTML = `
    <div class="order-main">
      <div class="order-title">Order #${order.id} (Table ${tableDisplay})</div>
      <div class="order-sub">Outstanding bill: <strong>${formatMoney(order.total ?? 0)}</strong></div>
      ${getAssignmentWarningHtml(order)}
    </div>
  `;

  card.addEventListener("click", () => openCurrentModal(order));

  const actions = document.createElement("div");
  actions.className = "payment-actions-horizontal";

  const paidBtn = document.createElement("button");
  paidBtn.className = "payment-circle-btn payment-paid-btn";
  paidBtn.innerHTML = "✓";
  paidBtn.title = "Mark as paid";
  paidBtn.disabled = !isAssigned;
  paidBtn.addEventListener("click", async (e) => {
    e.stopPropagation();
    await markOrderPaid(order.id, card);
  });

  actions.appendChild(paidBtn);
  card.appendChild(actions);

  return card;
}

function makePreviousOrderCard(order) {
  const card = document.createElement("button");
  card.type = "button";
  card.className = "previous-order-card";
  card.dataset.status = order.status;

  const placed = order.timePlaced ? new Date(order.timePlaced).getTime() : null;
  const finished = order.timeDelivered
    ? new Date(order.timeDelivered).getTime()
    : null;
  const elapsed =
    placed && finished ? formatDuration(finished - placed) : "Unknown";
  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";

  card.innerHTML = `
    <div class="previous-order-main">
      <div class="previous-order-title">Order #${order.id} (Table ${tableDisplay})</div>
      <div class="previous-order-sub">${order.status} after ${elapsed}</div>
    </div>
  `;

  card.addEventListener("click", () => openCurrentModal(order));
  return card;
}

function makeAlertCard(alert, isShared) {
  const card = document.createElement("div");
  card.className = "order-card alert-card late";

  const tableNum = parseInt(alert.tableId, 10);
  const message = alert.message || "Waiter assistance requested";
  const source = alert.source || "CUSTOMER";

  card.innerHTML = `
    <div class="order-main">
      <div class="order-title">Table ${tableNum}</div>
      <div class="order-sub">
        ${message}
      </div>
      <div class="order-sub">
        ${source} • ${getTimeAgo(alert.createdAt)}
      </div>
      ${
        isShared
          ? `<div class="order-sub">Shared with all waiters</div>`
          : `<div class="order-sub">Assigned to your table</div>`
      }
    </div>
  `;

  const actions = document.createElement("div");
  actions.className = "alert-card-actions";

  const resolveBtn = document.createElement("button");
  resolveBtn.className = "deliver-btn";
  resolveBtn.textContent = "Resolve";
  resolveBtn.addEventListener("click", async () => {
    try {
      await resolveAlert(alert.id);
      await refreshOrdersOnly();
      showToast(`✓ Alert for Table ${tableNum} resolved`, "success");
    } catch (error) {
      console.error(error);
      showToast("Failed to resolve alert", "error");
    }
  });

  actions.appendChild(resolveBtn);

  if (!isShared) {
    const shareBtn = document.createElement("button");
    shareBtn.className = "share-btn";
    shareBtn.textContent = "Share Alert";
    shareBtn.addEventListener("click", async () => {
      try {
        await shareAlert(alert.id);
        await refreshOrdersOnly();
        showToast(`🔔 Alert for Table ${tableNum} shared`, "info");
      } catch (error) {
        console.error(error);
        showToast("Failed to share alert", "error");
      }
    });
    actions.appendChild(shareBtn);
  }

  card.appendChild(actions);
  return card;
}

function renderOrders() {
  const confirmEl = document.getElementById("orders-confirm");
  const readyEl = document.getElementById("orders-ready");
  const paymentsEl = document.getElementById("orders-payments");
  const confirmEmpty = document.getElementById("confirm-empty");

  confirmEl.innerHTML = "";
  readyEl.innerHTML = "";
  paymentsEl.innerHTML = "";

  const filteredPending =
    currentFilter === "mine"
      ? pendingOrders.filter((o) => isOrderAssignedToCurrentWaiter(o))
      : pendingOrders;

  const filteredReady =
    currentFilter === "mine"
      ? readyOrders.filter((o) => isOrderAssignedToCurrentWaiter(o))
      : readyOrders;

  const sortedPending = sortOrdersForDisplay(filteredPending);
  const sortedReady = sortOrdersForDisplay(filteredReady);
  const sortedPayments = paymentOrders
    .slice()
    .sort((a, b) => getOrderSortTime(b) - getOrderSortTime(a));

  if (sortedPending.length === 0) {
    confirmEmpty.style.display = "block";
  } else {
    confirmEmpty.style.display = "none";
    sortedPending.forEach((order) => {
      confirmEl.appendChild(makeConfirmCard(order));
    });
  }

  if (sortedReady.length === 0) {
    readyEl.innerHTML = `
      <div class="order-card payment-placeholder">
        <div class="order-main">
          <div class="order-sub empty-box-text">Prepared orders will appear here.</div>
        </div>
      </div>
    `;
  } else {
    sortedReady.forEach((order) => {
      readyEl.appendChild(makeReadyCard(order));
    });
  }

  if (sortedPayments.length === 0) {
    paymentsEl.innerHTML = `
      <div class="order-card payment-placeholder">
        <div class="order-main">
          <div class="order-sub empty-box-text">Pay-later orders will appear here.</div>
        </div>
      </div>
    `;
  } else {
    sortedPayments.forEach((order) => {
      paymentsEl.appendChild(makePaymentCard(order));
    });
  }
}

function renderPreviousOrders() {
  previousContainer.innerHTML = "";

  if (previousOrders.length === 0) {
    previousContainer.innerHTML = `
      <div class="order-card payment-placeholder">
        <div class="order-main">
          <div class="order-sub empty-box-text">Delivered/cancelled orders will appear here.</div>
        </div>
      </div>
    `;
    return;
  }

  previousOrders
    .slice()
    .sort((a, b) => getOrderSortTime(b) - getOrderSortTime(a))
    .forEach((order) => {
      previousContainer.appendChild(makePreviousOrderCard(order));
    });
}

function renderAlerts() {
  alertsMineContainer.innerHTML = "";
  alertsSharedContainer.innerHTML = "";

  if (myAlerts.length === 0) {
    alertsMineContainer.innerHTML = `
      <div class="order-card alert-empty-card">
        <div class="order-main">
          <div class="order-sub empty-box-text">No active alerts for your tables.</div>
        </div>
      </div>
    `;
  } else {
    myAlerts.forEach((alert) => {
      alertsMineContainer.appendChild(makeAlertCard(alert, false));
    });
  }

  if (sharedAlerts.length === 0) {
    alertsSharedContainer.innerHTML = `
      <div class="order-card alert-empty-card">
        <div class="order-main">
          <div class="order-sub empty-box-text">No shared alerts.</div>
        </div>
      </div>
    `;
  } else {
    sharedAlerts.forEach((alert) => {
      alertsSharedContainer.appendChild(makeAlertCard(alert, true));
    });
  }

  const visibleAlertCount = myAlerts.length + sharedAlerts.length;
  const counter = document.getElementById("alert-counter");
  if (counter) {
    counter.textContent = String(visibleAlertCount);
  }
  if (window.updateAlertBadge) {
    window.updateAlertBadge(visibleAlertCount);
  }
}

function setPreviousPanelOpen(open) {
  if (open) {
    const drawer = document.getElementById("drawer");
    const drawerBackdrop = document.getElementById("drawer-backdrop");
    if (drawer && drawer.classList.contains("open")) {
      drawer.classList.remove("open");
      drawerBackdrop?.classList.remove("open");
      document.body.classList.remove("drawer-open");
    }
    setAlertsPanelOpen(false);
  }

  isPreviousPanelOpen = open;
  document.body.classList.toggle("previous-open", open);
  previousPanel.classList.toggle("open", open);
  previousToggle.classList.toggle("open", open);
  previousBackdrop.classList.toggle("open", open);
  previousToggle.setAttribute("aria-expanded", String(open));
  previousPanel.setAttribute("aria-hidden", String(!open));
}

function setAlertsPanelOpen(open) {
  if (open) {
    const drawer = document.getElementById("drawer");
    const drawerBackdrop = document.getElementById("drawer-backdrop");
    if (drawer && drawer.classList.contains("open")) {
      drawer.classList.remove("open");
      drawerBackdrop?.classList.remove("open");
      document.body.classList.remove("drawer-open");
    }
    setPreviousPanelOpen(false);
  }

  isAlertsPanelOpen = open;
  document.body.classList.toggle("alerts-open", open);
  alertsPanel.classList.toggle("open", open);
  alertsToggle.classList.toggle("open", open);
  alertsBackdrop.classList.toggle("open", open);
  alertsToggle.setAttribute("aria-expanded", String(open));
  alertsPanel.setAttribute("aria-hidden", String(!open));
}

document.addEventListener("DOMContentLoaded", async () => {
  document
    .getElementById("current-modal-close")
    .addEventListener("click", closeCurrentModal);

  document
    .getElementById("current-modal-edit")
    .addEventListener("click", () => {
      if (!currentViewingOrder || currentViewingOrder.status !== "PENDING") {
        return;
      }
      openEditModal(currentViewingOrder);
    });

  document.getElementById("edit-close").addEventListener("click", async () => {
    document.getElementById("edit-overlay").classList.remove("open");

    if (currentViewingOrder) {
      await renderViewModal(currentViewingOrder);
      document.getElementById("current-modal-overlay").classList.add("open");
    }

    await refreshOrdersOnly();
  });

  document.addEventListener("click", (e) => {
    if (e.target?.id === "current-modal-overlay") {
      closeCurrentModal();
    }
  });

  previousBackdrop.addEventListener("click", () => {
    setPreviousPanelOpen(false);
  });

  alertsBackdrop.addEventListener("click", () => {
    setAlertsPanelOpen(false);
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      if (
        document
          .getElementById("current-modal-overlay")
          .classList.contains("open")
      ) {
        closeCurrentModal();
      } else if (isAlertsPanelOpen) {
        setAlertsPanelOpen(false);
      } else if (isPreviousPanelOpen) {
        setPreviousPanelOpen(false);
      }
    }
  });

  previousToggle.addEventListener("click", () => {
    setPreviousPanelOpen(!isPreviousPanelOpen);
  });

  alertsToggle.addEventListener("click", () => {
    setAlertsPanelOpen(!isAlertsPanelOpen);
  });

  document.getElementById("filter-all").addEventListener("click", () => {
    currentFilter = "all";
    document.getElementById("filter-all").classList.add("active");
    document.getElementById("filter-mine").classList.remove("active");
    renderOrders();
  });

  document.getElementById("filter-mine").addEventListener("click", () => {
    currentFilter = "mine";
    document.getElementById("filter-mine").classList.add("active");
    document.getElementById("filter-all").classList.remove("active");
    renderOrders();
  });

  await loadAllCurrentData();

  await loadAllCurrentData();
  setInterval(refreshOrdersOnly, 3000);
  setInterval(renderOrders, 1000);
  setInterval(renderAlerts, 1000);
});
