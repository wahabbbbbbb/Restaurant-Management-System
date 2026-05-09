const API_BASE = "http://localhost:8080";
const container = document.getElementById("previous-orders-container");
let previousOrders = [];

function formatMoney(n) {
  return "£" + Number(n).toFixed(2);
}

function formatDuration(ms) {
  const totalSeconds = Math.floor(ms / 1000);
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;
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
  if (order.timePlaced) return new Date(order.timePlaced).getTime();
  return 0;
}

async function loadPreviousOrders() {
  try {
    const response = await fetch(`${API_BASE}/orders/previous`);
    if (!response.ok) {
      throw new Error("Failed to fetch previous orders");
    }

    previousOrders = await response.json();
    renderPreviousOrders();
  } catch (error) {
    console.error("Error loading previous orders:", error);
    container.innerHTML = `
      <div class="order-card">
        <div class="order-main">
          <div class="order-title">Previous Orders</div>
          <div class="order-sub">Failed to load previous orders.</div>
        </div>
      </div>
    `;
  }
}

async function loadOrderItems(orderId) {
  const response = await fetch(`${API_BASE}/order_item/byOrder/${orderId}`);
  if (!response.ok) {
    throw new Error("Failed to fetch order items");
  }
  return await response.json();
}

async function openPreviousModal(order) {
  const modalTitle = document.getElementById("previous-modal-title");
  const modalItems = document.getElementById("previous-modal-items");
  const modalTotal = document.getElementById("previous-modal-total");
  const overlay = document.getElementById("previous-modal-overlay");

  const tableDisplay = order.table ? (order.table.id ?? order.table) : "N/A";
  modalTitle.textContent = `Order #${order.id} (Table ${tableDisplay})`;

  modalItems.innerHTML = `
    <div class="modal-row">
      <div class="modal-item-left">
        <span class="item-name">Loading order details...</span>
      </div>
    </div>
  `;
  modalTotal.textContent = formatMoney(order.total ?? 0);

  overlay.classList.add("open");

  try {
    const items = await loadOrderItems(order.id);

    modalItems.innerHTML = "";

    if (!items || items.length === 0) {
      modalItems.innerHTML = `
        <div class="modal-row">
          <div class="modal-item-left">
            <span class="item-name">No items recorded for this order.</span>
          </div>
        </div>
      `;
      modalTotal.textContent = formatMoney(order.total ?? 0);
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
    modalItems.innerHTML = `
      <div class="modal-row">
        <div class="modal-item-left">
          <span class="item-name">Could not load item details for this order.</span>
        </div>
      </div>
    `;
    modalTotal.textContent = formatMoney(order.total ?? 0);
  }
}

function closePreviousModal() {
  document.getElementById("previous-modal-overlay").classList.remove("open");
}

function renderPreviousOrders() {
  if (previousOrders.length === 0) {
    container.innerHTML = `
      <div class="order-card">
        <div class="order-main">
          <div class="order-title">Previous Orders</div>
          <div class="order-sub">
            Delivered/cancelled orders will appear here.
          </div>
        </div>
      </div>
    `;
    return;
  }

  container.innerHTML = "";

  previousOrders
    .slice()
    .sort((a, b) => getOrderSortTime(b) - getOrderSortTime(a))
    .forEach((order) => {
      const card = document.createElement("div");
      card.classList.add("order-card");

      const placed = order.timePlaced
        ? new Date(order.timePlaced).getTime()
        : null;
      const finished = order.timeDelivered
        ? new Date(order.timeDelivered).getTime()
        : null;

      const elapsed =
        placed && finished ? formatDuration(finished - placed) : "Unknown";

      const tableDisplay = order.table
        ? (order.table.id ?? order.table)
        : "N/A";

      card.innerHTML = `
        <div class="order-main">
          <div class="order-title">
            Order #${order.id} (Table ${tableDisplay})
          </div>
          <div class="order-sub">
            ${order.status} after ${elapsed}
          </div>
        </div>
      `;

      card.addEventListener("click", () => openPreviousModal(order));
      container.appendChild(card);
    });
}

document.addEventListener("DOMContentLoaded", () => {
  document
    .getElementById("previous-modal-close")
    .addEventListener("click", closePreviousModal);

  document.addEventListener("click", (e) => {
    if (e.target?.id === "previous-modal-overlay") {
      closePreviousModal();
    }
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      closePreviousModal();
    }
  });

  loadPreviousOrders();
  setInterval(loadPreviousOrders, 3000);
});
