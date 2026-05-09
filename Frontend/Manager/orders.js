const API_BASE = "http://localhost:8080";

let activeOrders = [];
let previousOrders = [];
let activeTab = "active";

// ── Toast ──────────────────────────────────────────────────────────────────

let toastTimer = null;
function showToast(message, type = "success") {
  let toast = document.getElementById("mgr-toast");
  if (!toast) {
    toast = document.createElement("div");
    toast.id = "mgr-toast";
    toast.className = "mgr-toast";
    document.body.appendChild(toast);
  }
  toast.textContent = message;
  toast.className = `mgr-toast ${type}`;
  requestAnimationFrame(() => {
    requestAnimationFrame(() => toast.classList.add("show"));
  });
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("show"), 3000);
}

// ── Data loading ───────────────────────────────────────────────────────────

async function loadActiveOrders() {
  const [pending, current] = await Promise.all([
    fetch(`${API_BASE}/orders/byStatus?status=PENDING`)
      .then((r) => r.json())
      .catch(() => []),
    fetch(`${API_BASE}/orders/current`)
      .then((r) => r.json())
      .catch(() => []),
  ]);
  activeOrders = [...pending, ...current].sort((a, b) => {
    const at = a.timePlaced ? new Date(a.timePlaced).getTime() : 0;
    const bt = b.timePlaced ? new Date(b.timePlaced).getTime() : 0;
    return at - bt;
  });
}

async function loadPreviousOrders() {
  previousOrders = await fetch(`${API_BASE}/orders/previous`)
    .then((r) => r.json())
    .catch(() => []);
  previousOrders.sort((a, b) => {
    const at = a.timeDelivered ? new Date(a.timeDelivered).getTime() : 0;
    const bt = b.timeDelivered ? new Date(b.timeDelivered).getTime() : 0;
    return bt - at;
  });
}

async function loadOrderItems(orderId) {
  return fetch(`${API_BASE}/order_item/byOrder/${orderId}`)
    .then((r) => r.json())
    .catch(() => []);
}

// ── Actions ────────────────────────────────────────────────────────────────

async function confirmOrder(orderId, cardEl) {
  try {
    const res = await fetch(`${API_BASE}/orders/confirmOrder`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        order_id: String(orderId),
        waiter_id: sessionStorage.getItem("userId") || "1",
        status_confirmed: "CONFIRMED",
      }),
    });
    if (!res.ok) throw new Error();
    animateRemove(cardEl, async () => {
      await refreshAll();
      showToast(`Order #${orderId} confirmed`, "success");
    });
  } catch {
    showToast(`Failed to confirm order #${orderId}`, "error");
  }
}

async function deliverOrder(orderId, cardEl) {
  try {
    const res = await fetch(`${API_BASE}/orders/confirmDelivery`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        order_id: String(orderId),
        status_delivered: "DELIVERED",
      }),
    });
    if (!res.ok) throw new Error();
    animateRemove(cardEl, async () => {
      await refreshAll();
      showToast(`Order #${orderId} delivered`, "success");
    });
  } catch {
    showToast(`Failed to deliver order #${orderId}`, "error");
  }
}

async function cancelOrder(orderId, cardEl) {
  try {
    const res = await fetch(`${API_BASE}/orders/cancelOrder`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        order_id: String(orderId),
        status_canceled: "CANCELED",
      }),
    });
    if (!res.ok) throw new Error();
    animateRemove(cardEl, async () => {
      await refreshAll();
      showToast(`Order #${orderId} cancelled`, "error");
    });
  } catch {
    showToast(`Failed to cancel order #${orderId}`, "error");
  }
}

function animateRemove(cardEl, callback) {
  if (cardEl) {
    cardEl.style.opacity = "0";
    cardEl.style.transition = "opacity 0.3s ease";
  }
  setTimeout(callback, 300);
}

// ── Rendering ──────────────────────────────────────────────────────────────

function statusBadgeClass(status) {
  return (status ?? "").toLowerCase();
}

async function buildOrderCard(order, isActive) {
  const items = await loadOrderItems(order.id);
  const tableId = order.table?.id ?? "—";
  const time = order.timePlaced
    ? new Date(order.timePlaced).toLocaleString("en-GB")
    : "Unknown";
  const total = `£${Number(order.total ?? 0).toFixed(2)}`;
  const status = order.status ?? "UNKNOWN";

  const itemsHtml =
    items.length > 0
      ? items
          .map(
            (it) => `
        <div class="mgr-order-item-row">
          <span>${it.quantity}×</span>
          <span>${it.item?.name ?? "Unknown"}</span>
        </div>`,
          )
          .join("")
      : `<span style="color:#aaa;">No items</span>`;

  const card = document.createElement("div");
  card.className = "mgr-order-card";
  card.style.animationDelay = "0ms";

  card.innerHTML = `
    <div class="mgr-order-header">
      <span class="mgr-order-id">Order #${order.id} — Table ${tableId}</span>
      <span class="mgr-status-badge ${statusBadgeClass(status)}">${status}</span>
    </div>
    <div class="mgr-order-info">
      <span>${time}</span>
      <span class="mgr-order-total">${total}</span>
    </div>
    <div class="mgr-order-items">${itemsHtml}</div>
  `;

  if (isActive) {
    const actions = document.createElement("div");
    actions.className = "mgr-order-actions";

    if (status === "PENDING") {
      const confirmBtn = document.createElement("button");
      confirmBtn.className = "mgr-confirm-btn";
      confirmBtn.textContent = "Confirm";
      confirmBtn.addEventListener("click", () => confirmOrder(order.id, card));
      actions.appendChild(confirmBtn);
    }

    if (status === "PREPARED") {
      const deliverBtn = document.createElement("button");
      deliverBtn.className = "mgr-deliver-btn";
      deliverBtn.textContent = "Deliver";
      deliverBtn.addEventListener("click", () => deliverOrder(order.id, card));
      actions.appendChild(deliverBtn);
    }

    const cancelBtn = document.createElement("button");
    cancelBtn.className = "mgr-cancel-btn";
    cancelBtn.textContent = "Cancel";
    cancelBtn.addEventListener("click", () => cancelOrder(order.id, card));
    actions.appendChild(cancelBtn);

    card.appendChild(actions);
  }

  return card;
}

async function renderActive() {
  const grid = document.getElementById("active-grid");
  grid.innerHTML = "";

  if (activeOrders.length === 0) {
    grid.innerHTML = `<div class="mgr-empty">No active orders.</div>`;
    return;
  }

  for (const order of activeOrders) {
    const card = await buildOrderCard(order, true);
    grid.appendChild(card);
  }
}

async function renderPrevious() {
  const grid = document.getElementById("previous-grid");
  grid.innerHTML = "";

  if (previousOrders.length === 0) {
    grid.innerHTML = `<div class="mgr-empty">No previous orders.</div>`;
    return;
  }

  for (const order of previousOrders) {
    const card = await buildOrderCard(order, false);
    grid.appendChild(card);
  }
}

async function refreshAll() {
  await Promise.all([loadActiveOrders(), loadPreviousOrders()]);
  if (activeTab === "active") {
    await renderActive();
  } else {
    await renderPrevious();
  }
}

// ── Tabs ───────────────────────────────────────────────────────────────────

function initTabs() {
  document.getElementById("tab-active").addEventListener("click", async () => {
    activeTab = "active";
    document.getElementById("tab-active").classList.add("active");
    document.getElementById("tab-previous").classList.remove("active");
    document.getElementById("panel-active").classList.remove("hidden");
    document.getElementById("panel-previous").classList.add("hidden");
    await renderActive();
  });

  document
    .getElementById("tab-previous")
    .addEventListener("click", async () => {
      activeTab = "previous";
      document.getElementById("tab-previous").classList.add("active");
      document.getElementById("tab-active").classList.remove("active");
      document.getElementById("panel-previous").classList.remove("hidden");
      document.getElementById("panel-active").classList.add("hidden");
      await renderPrevious();
    });
}

// ── Init ───────────────────────────────────────────────────────────────────

document.addEventListener("DOMContentLoaded", async () => {
  initTabs();
  await refreshAll();
  setInterval(refreshAll, 10000);
});
