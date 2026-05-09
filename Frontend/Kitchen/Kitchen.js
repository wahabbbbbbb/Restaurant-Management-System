const API_BASE = "http://localhost:8080";

let incomingOrders = [];
let preparingOrders = [];
let previousOrders = [];
let isLoading = false;
let isPreviousPanelOpen = false;

const pendingContainer = document.getElementById("pending-orders");
const preparingContainer = document.getElementById("preparing-orders");
const previousContainer = document.getElementById("previous-orders");
const messageEl = document.getElementById("message");

const previousToggle = document.getElementById("previous-toggle");
const previousPanel = document.getElementById("previous-panel");
const previousBackdrop = document.getElementById("previous-backdrop");

function formatMoney(n) {
  return "£" + Number(n || 0).toFixed(2);
}

function formatDuration(ms) {
  if (ms == null || Number.isNaN(ms) || ms < 0) {
    return "0m 00s";
  }

  const totalSeconds = Math.floor(ms / 1000);
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = totalSeconds % 60;

  if (hours > 0) {
    return (
      hours +
      "h " +
      String(minutes).padStart(2, "0") +
      "m " +
      String(seconds).padStart(2, "0") +
      "s"
    );
  }

  return minutes + "m " + String(seconds).padStart(2, "0") + "s";
}

function calcTotalFromItems(items) {
  return items.reduce(
    (sum, it) => sum + (it.quantity || 0) * (it.item?.price || 0),
    0,
  );
}

function getOrderSortTime(order) {
  if (order.timeDelivered) return new Date(order.timeDelivered).getTime();
  if (order.timePrepared) return new Date(order.timePrepared).getTime();
  if (order.timeAcknowledged) return new Date(order.timeAcknowledged).getTime();
  if (order.timePlaced) return new Date(order.timePlaced).getTime();
  return 0;
}

function showToast(text, type = "success") {
  const toast = document.createElement("div");
  toast.className = `kitchen-toast ${type}`;
  toast.textContent = text;

  document.body.appendChild(toast);

  requestAnimationFrame(() => {
    toast.classList.add("show");
  });

  setTimeout(() => {
    toast.classList.remove("show");
    setTimeout(() => {
      toast.remove();
    }, 250);
  }, 2400);
}

function showMessage(text, isError = false) {
  if (!messageEl) return;
  messageEl.textContent = text;
  messageEl.className = isError ? "message error" : "message success";

  setTimeout(() => {
    messageEl.textContent = "";
    messageEl.className = "message";
  }, 2000);
}

async function fetchJson(url, options = {}) {
  const response = await fetch(url, options);
  if (!response.ok) {
    throw new Error(`Request failed: ${response.status}`);
  }
  return await response.json();
}

async function loadOrderItems(orderId) {
  return await fetchJson(`${API_BASE}/order_item/byOrder/${orderId}`);
}

function getPlacedMillis(order) {
  return order.timePlaced ? new Date(order.timePlaced).getTime() : null;
}

function getAcknowledgedMillis(order) {
  return order.timeAcknowledged
    ? new Date(order.timeAcknowledged).getTime()
    : null;
}

function getPreparedMillis(order) {
  return order.timePrepared ? new Date(order.timePrepared).getTime() : null;
}

function getDeliveredMillis(order) {
  return order.timeDelivered ? new Date(order.timeDelivered).getTime() : null;
}

function getIncomingTimerText(order) {
  const placed = getPlacedMillis(order);
  if (!placed) return "Placed time unavailable";
  return `Waiting ${formatDuration(Date.now() - placed)}`;
}

function getPreparingTimerText(order) {
  const acknowledged = getAcknowledgedMillis(order);
  const placed = getPlacedMillis(order);

  if (acknowledged) {
    return `Preparing for ${formatDuration(Date.now() - acknowledged)}`;
  }

  if (placed) {
    return `Preparing for ${formatDuration(Date.now() - placed)}`;
  }

  return "Preparing time unavailable";
}

function getPreviousTimerText(order) {
  const placed = getPlacedMillis(order);
  const acknowledged = getAcknowledgedMillis(order);
  const prepared = getPreparedMillis(order);
  const delivered = getDeliveredMillis(order);

  if (acknowledged && prepared) {
    return `${order.status} after ${formatDuration(prepared - acknowledged)} in kitchen`;
  }

  if (placed && delivered) {
    return `${order.status} after ${formatDuration(delivered - placed)}`;
  }

  if (acknowledged && delivered) {
    return `${order.status} after ${formatDuration(delivered - acknowledged)} in kitchen`;
  }

  return `${order.status}`;
}

async function loadKitchenOrders() {
  try {
    isLoading = true;
    renderOrders();

    const [incoming, preparing, previous] = await Promise.all([
      fetchJson(`${API_BASE}/orders/kitchen/incoming`),
      fetchJson(`${API_BASE}/orders/kitchen/preparing`),
      fetchJson(`${API_BASE}/orders/kitchen/previous`),
    ]);

    const incomingWithItems = await Promise.all(
      incoming.map(async (order) => {
        try {
          const items = await loadOrderItems(order.id);
          return { ...order, loadedItems: items };
        } catch {
          return { ...order, loadedItems: [] };
        }
      }),
    );

    const preparingWithItems = await Promise.all(
      preparing.map(async (order) => {
        try {
          const items = await loadOrderItems(order.id);
          return { ...order, loadedItems: items };
        } catch {
          return { ...order, loadedItems: [] };
        }
      }),
    );

    const previousWithItems = await Promise.all(
      previous.map(async (order) => {
        try {
          const items = await loadOrderItems(order.id);
          return { ...order, loadedItems: items };
        } catch {
          return { ...order, loadedItems: [] };
        }
      }),
    );

    incomingOrders = incomingWithItems;
    preparingOrders = preparingWithItems;
    previousOrders = previousWithItems;

    isLoading = false;
    renderOrders();
  } catch (error) {
    isLoading = false;
    console.error("Error loading kitchen orders:", error);
    showToast("Failed to load kitchen orders", "error");
    renderOrders();
  }
}

async function updateOrderStatus(url, body, successMessage, successType) {
  try {
    const response = await fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(body),
    });

    if (!response.ok) {
      throw new Error("Failed to update order");
    }

    showToast(successMessage, successType);
    await loadKitchenOrders();
  } catch (error) {
    console.error(error);
    showToast("Failed to update order", "error");
  }
}

async function acceptOrder(orderId) {
  await updateOrderStatus(
    `${API_BASE}/orders/kitchen/accept`,
    {
      order_id: String(orderId),
      status_acknowledged: "ACKNOWLEDGED",
    },
    `✓ Order #${orderId} accepted`,
    "success",
  );
}

async function rejectOrder(orderId) {
  await updateOrderStatus(
    `${API_BASE}/orders/kitchen/reject`,
    {
      order_id: String(orderId),
      status_canceled: "CANCELED",
    },
    `✕ Order #${orderId} rejected`,
    "error",
  );
}

async function markOrderReady(orderId) {
  await updateOrderStatus(
    `${API_BASE}/orders/kitchen/ready`,
    {
      order_id: String(orderId),
      status_prepared: "PREPARED",
    },
    `✓ Order #${orderId} marked ready`,
    "info",
  );
}

async function openKitchenModal(order, type = "incoming") {
  const modalTitle = document.getElementById("kitchen-modal-title");
  const modalItems = document.getElementById("kitchen-modal-items");
  const modalTotal = document.getElementById("kitchen-modal-total");
  const overlay = document.getElementById("kitchen-modal-overlay");

  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";
  modalTitle.textContent = `Order #${order.id} (Table ${tableDisplay})`;

  let timingHtml = "";

  if (type === "previous") {
    const placed = getPlacedMillis(order);
    const acknowledged = getAcknowledgedMillis(order);
    const prepared = getPreparedMillis(order);
    const delivered = getDeliveredMillis(order);

    timingHtml = `
      <div class="modal-timing">
        <div class="modal-timing-row"><strong>Status:</strong> ${order.status || "Unknown"}</div>
        <div class="modal-timing-row"><strong>Placed:</strong> ${order.timePlaced || "N/A"}</div>
        <div class="modal-timing-row"><strong>Acknowledged:</strong> ${order.timeAcknowledged || "N/A"}</div>
        <div class="modal-timing-row"><strong>Prepared:</strong> ${order.timePrepared || "N/A"}</div>
        <div class="modal-timing-row"><strong>Delivered/Closed:</strong> ${order.timeDelivered || "N/A"}</div>
        ${
          placed && acknowledged
            ? `<div class="modal-timing-row"><strong>Wait to kitchen:</strong> ${formatDuration(acknowledged - placed)}</div>`
            : ""
        }
        ${
          acknowledged && prepared
            ? `<div class="modal-timing-row"><strong>Kitchen prep time:</strong> ${formatDuration(prepared - acknowledged)}</div>`
            : ""
        }
        ${
          placed && delivered
            ? `<div class="modal-timing-row"><strong>Total order time:</strong> ${formatDuration(delivered - placed)}</div>`
            : ""
        }
      </div>
    `;
  }

  modalItems.innerHTML = `
    ${timingHtml}
    <div class="modal-row">
      <span class="item-name">Loading order details...</span>
    </div>
  `;
  modalTotal.textContent = formatMoney(order.total ?? 0);
  overlay.classList.add("open");

  try {
    const items = await loadOrderItems(order.id);

    modalItems.innerHTML = timingHtml;

    if (!items || items.length === 0) {
      modalItems.innerHTML += `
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
      row.innerHTML = `
        <div class="modal-item-left">
          <span class="qty">${it.quantity}</span>
          <span class="item-name">${it.item?.name || "Unknown item"}</span>
        </div>
        <span class="item-total">${formatMoney((it.quantity || 0) * (it.item?.price || 0))}</span>
      `;
      modalItems.appendChild(row);
    });

    modalTotal.textContent = formatMoney(calcTotalFromItems(items));
  } catch (error) {
    console.error("Error loading order items:", error);
    modalItems.innerHTML += `
      <div class="modal-row">
        <span class="item-name">Could not load item details.</span>
      </div>
    `;
    modalTotal.textContent = formatMoney(order.total ?? 0);
  }
}

function closeKitchenModal() {
  document.getElementById("kitchen-modal-overlay").classList.remove("open");
}

function buildItemsPreview(items) {
  if (!items || items.length === 0) {
    return `<div class="order-item-line">No items available.</div>`;
  }

  return items
    .map((it) => {
      const qty = it.quantity ?? 0;
      const name = it.item?.name || "Unknown item";
      return `<div class="order-item-line">${qty} × ${name}</div>`;
    })
    .join("");
}

function createOrderCard(order, type) {
  const card = document.createElement("div");
  card.className = "order-card";

  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";

  let subtitle = "";
  let actionsHtml = "";

  if (type === "incoming") {
    subtitle = getIncomingTimerText(order);
    actionsHtml = `
      <div class="order-actions">
        <button class="confirm-btn">Accept</button>
        <button class="reject-btn">Reject</button>
      </div>
    `;
  } else if (type === "preparing") {
    subtitle = getPreparingTimerText(order);
    actionsHtml = `
      <div class="order-actions">
        <button class="ready-btn">Ready</button>
        <button class="reject-btn">Cancel</button>
      </div>
    `;
  } else {
    subtitle = getPreviousTimerText(order);
  }

  card.innerHTML = `
    <div class="order-main">
      <div class="order-title">Order #${order.id} (Table ${tableDisplay})</div>
      <div class="order-sub order-time">${subtitle}</div>
      ${
        type === "previous"
          ? ""
          : `<div class="order-items-preview">${buildItemsPreview(order.loadedItems)}</div>`
      }
    </div>
    ${actionsHtml}
  `;

  card.addEventListener("click", () => openKitchenModal(order, type));

  if (type === "incoming") {
    card.querySelector(".confirm-btn").addEventListener("click", (e) => {
      e.stopPropagation();
      acceptOrder(order.id);
    });

    card.querySelector(".reject-btn").addEventListener("click", (e) => {
      e.stopPropagation();
      rejectOrder(order.id);
    });
  }

  if (type === "preparing") {
    card.querySelector(".ready-btn").addEventListener("click", (e) => {
      e.stopPropagation();
      markOrderReady(order.id);
    });

    card.querySelector(".reject-btn").addEventListener("click", (e) => {
      e.stopPropagation();
      rejectOrder(order.id);
    });
  }

  return card;
}

function createPreviousOrderCard(order) {
  const card = document.createElement("button");
  card.type = "button";
  card.className = "order-card previous-order-card";
  card.dataset.status = order.status;

  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";

  card.innerHTML = `
    <div class="previous-order-main">
      <div class="previous-order-title">Order #${order.id} (Table ${tableDisplay})</div>
      <div class="previous-order-sub">${getPreviousTimerText(order)}</div>
    </div>
  `;

  card.addEventListener("click", () => openKitchenModal(order, "previous"));
  return card;
}

function renderPreviousOrders() {
  previousContainer.innerHTML = "";

  if (previousOrders.length === 0) {
    previousContainer.innerHTML = `
      <div class="empty-text">No previous kitchen orders.</div>
    `;
    return;
  }

  previousOrders
    .slice()
    .sort((a, b) => getOrderSortTime(b) - getOrderSortTime(a))
    .forEach((order) => {
      previousContainer.appendChild(createPreviousOrderCard(order));
    });
}

function renderOrders() {
  pendingContainer.innerHTML = "";
  preparingContainer.innerHTML = "";

  if (isLoading) {
    pendingContainer.innerHTML = `<p class="empty-text">Loading incoming orders...</p>`;
    preparingContainer.innerHTML = `<p class="empty-text">Loading preparing orders...</p>`;
    renderPreviousOrders();
    return;
  }

  if (incomingOrders.length === 0) {
    pendingContainer.innerHTML = `<p class="empty-text">No incoming orders.</p>`;
  } else {
    incomingOrders
      .slice()
      .sort((a, b) => getOrderSortTime(a) - getOrderSortTime(b))
      .forEach((order) => {
        pendingContainer.appendChild(createOrderCard(order, "incoming"));
      });
  }

  if (preparingOrders.length === 0) {
    preparingContainer.innerHTML = `<p class="empty-text">No orders currently being prepared.</p>`;
  } else {
    preparingOrders
      .slice()
      .sort((a, b) => {
        const aTime = getAcknowledgedMillis(a) ?? getPlacedMillis(a) ?? 0;
        const bTime = getAcknowledgedMillis(b) ?? getPlacedMillis(b) ?? 0;
        return aTime - bTime;
      })
      .forEach((order) => {
        preparingContainer.appendChild(createOrderCard(order, "preparing"));
      });
  }

  renderPreviousOrders();
}

function setPreviousPanelOpen(open) {
  isPreviousPanelOpen = open;
  document.body.classList.toggle("previous-open", open);
  previousPanel.classList.toggle("open", open);
  previousBackdrop.classList.toggle("open", open);
  previousToggle.setAttribute("aria-expanded", String(open));
  previousPanel.setAttribute("aria-hidden", String(!open));
}

document.addEventListener("DOMContentLoaded", () => {
  document
    .getElementById("kitchen-modal-close")
    .addEventListener("click", closeKitchenModal);

  document.addEventListener("click", (e) => {
    if (e.target?.id === "kitchen-modal-overlay") {
      closeKitchenModal();
    }
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      if (
        document
          .getElementById("kitchen-modal-overlay")
          .classList.contains("open")
      ) {
        closeKitchenModal();
      } else if (isPreviousPanelOpen) {
        setPreviousPanelOpen(false);
      }
    }
  });

  previousToggle.addEventListener("click", () => {
    setPreviousPanelOpen(!isPreviousPanelOpen);
  });

  previousBackdrop.addEventListener("click", () => {
    setPreviousPanelOpen(false);
  });

  loadKitchenOrders();
  setInterval(loadKitchenOrders, 3000);
  setInterval(renderOrders, 1000);

  const params = new URLSearchParams(window.location.search);
  if (params.get("from") === "manager") {
    const btn = document.getElementById("managerBackBtn");
    if (btn) btn.classList.remove("hidden");
  }
});
