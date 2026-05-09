const API_BASE = "http://localhost:8080";

let tableOrders = {};
let allWaiters = [];

/**
 * Fetches all registered waiters and caches them.
 */
async function loadWaiters() {
  try {
    allWaiters = await fetch(`${API_BASE}/waiters`).then((r) => r.json());
  } catch (err) {
    console.error("Failed to load waiters:", err);
    allWaiters = [];
  }
}

/**
 * Fetches all orders and builds a map of tableId -> most recent order.
 */
async function loadOrdersForTables() {
  const [pending, current, previous] = await Promise.all([
    fetch(`${API_BASE}/orders/byStatus?status=PENDING`)
      .then((r) => r.json())
      .catch(() => []),
    fetch(`${API_BASE}/orders/current`)
      .then((r) => r.json())
      .catch(() => []),
    fetch(`${API_BASE}/orders/previous`)
      .then((r) => r.json())
      .catch(() => []),
  ]);

  const all = [...pending, ...current, ...previous];
  tableOrders = {};

  all.forEach((order) => {
    const tid = order.table?.id;
    if (!tid) return;
    const existing = tableOrders[tid];
    if (!existing) {
      tableOrders[tid] = order;
    } else {
      const existingTime = existing.timePlaced
        ? new Date(existing.timePlaced).getTime()
        : 0;
      const newTime = order.timePlaced
        ? new Date(order.timePlaced).getTime()
        : 0;
      if (newTime > existingTime) tableOrders[tid] = order;
    }
  });
}

/**
 * Fetches all 12 tables from the backend and renders cards.
 */
async function loadTables() {
  const grid = document.getElementById("tables-grid");

  try {
    await Promise.all([loadOrdersForTables(), loadWaiters()]);

    const results = await Promise.all(
      Array.from({ length: 12 }, (_, i) =>
        fetch(`${API_BASE}/table/${i + 1}`)
          .then((r) => (r.ok ? r.json() : null))
          .catch(() => null),
      ),
    );

    const tables = results.filter(Boolean);

    if (tables.length === 0) {
      grid.innerHTML = `<p class="loading-text">No tables found.</p>`;
      return;
    }

    grid.innerHTML = "";
    tables.forEach((table, i) => {
      const card = buildCard(table);
      card.style.animationDelay = `${i * 40}ms`;
      grid.appendChild(card);
    });
  } catch (err) {
    console.error("Failed to load tables:", err);
    grid.innerHTML = `<p class="loading-text">Failed to load tables.</p>`;
  }
}

/**
 * Builds a single table card DOM element.
 */
function buildCard(table) {
  const order = tableOrders[table.id] ?? null;

  const hasPaid = order?.paid === true;
  const total = order ? `£${Number(order.total ?? 0).toFixed(2)}` : "—";
  const waiterName = table.waiter
    ? `${table.waiter.firstName ?? ""} ${table.waiter.lastName ?? ""}`.trim() ||
      "Unassigned"
    : "Unassigned";

  let paidLabel, paidClass;
  if (!order) {
    paidLabel = "No orders";
    paidClass = "no-order";
  } else if (hasPaid) {
    paidLabel = "Paid";
    paidClass = "paid";
  } else {
    paidLabel = "Unpaid";
    paidClass = "unpaid";
  }

  const card = document.createElement("div");
  card.className = "table-card";
  card.innerHTML = `
    <div class="table-card-header">
      <span class="table-number">Table ${table.id}</span>
      <span class="paid-badge ${paidClass}">${paidLabel}</span>
    </div>
    <div class="table-info-row">
      <span class="table-info-label">Amount</span>
      <span class="table-info-value">${total}</span>
    </div>
    <div class="table-waiter-row">
      <span class="table-info-label">Waiter: <strong>${waiterName}</strong></span>
      <button class="assign-waiter-btn" data-table-id="${table.id}">Assign Waiter</button>
    </div>
  `;

  card.querySelector(".assign-waiter-btn").addEventListener("click", (e) => {
    e.stopPropagation();
    openAssignModal(table.id);
  });

  card.addEventListener("click", () => {
    openOrderModal(table.id);
  });

  return card;
}

// ── Order Detail Modal ─────────────────────────────────────────────────────

async function openOrderModal(tableId) {
  document.getElementById("order-table-label").textContent = tableId;
  const listEl = document.getElementById("order-list");
  listEl.innerHTML = `<p class="loading-text">Loading...</p>`;
  document.getElementById("order-overlay").classList.remove("hidden");

  try {
    const orders = await fetch(`${API_BASE}/orders/byTable/${tableId}`).then(
      (r) => r.json(),
    );

    if (!orders || orders.length === 0) {
      listEl.innerHTML = `
        <div class="order-empty-state">
          <span class="order-empty-icon">🪑</span>
          <p class="order-empty-title">No customers at this table</p>
          <p class="order-empty-sub">No orders have been placed for Table ${tableId} yet.</p>
        </div>`;
      return;
    }

    // Sort most recent first
    orders.sort((a, b) => {
      const at = a.timePlaced ? new Date(a.timePlaced).getTime() : 0;
      const bt = b.timePlaced ? new Date(b.timePlaced).getTime() : 0;
      return bt - at;
    });

    listEl.innerHTML = "";

    orders.forEach((order) => {
      const items = order.items ?? [];
      const total = `£${Number(order.total ?? 0).toFixed(2)}`;
      const time = order.timePlaced
        ? new Date(order.timePlaced).toLocaleString("en-GB")
        : "Unknown time";

      const paidBadge = order.paid
        ? `<span class="order-paid-badge paid">Paid</span>`
        : `<span class="order-paid-badge unpaid">Unpaid</span>`;

      const itemRows =
        items.length > 0
          ? items
              .map((i) => {
                const name = i.item?.name ?? "Unknown item";
                const price =
                  i.item?.price != null
                    ? `£${Number(i.item.price).toFixed(2)}`
                    : "";
                const request = i.request
                  ? `<span class="order-item-request">Note: ${i.request}</span>`
                  : "";
                return `
              <div class="order-item-row">
                <span class="order-item-qty">${i.quantity}×</span>
                <span class="order-item-name">${name}</span>
                <span class="order-item-price">${price}</span>
                ${request}
              </div>`;
              })
              .join("")
          : `<p class="order-no-items">No item details available</p>`;

      const card = document.createElement("div");
      card.className = "order-card";
      card.innerHTML = `
        <div class="order-card-header">
          <span class="order-id">Order #${order.id}</span>
          <div class="order-card-badges">
            <span class="order-status">${order.status ?? "—"}</span>
            ${paidBadge}
          </div>
        </div>
        <div class="order-time">${time}</div>
        <div class="order-items-block">
          ${itemRows}
        </div>
        <div class="order-total-row">
          <span>Total</span>
          <span class="order-total">${total}</span>
        </div>
      `;
      listEl.appendChild(card);
    });
  } catch (err) {
    console.error("Failed to load orders:", err);
    listEl.innerHTML = `<p class="order-empty-title">Failed to load orders.</p>`;
  }
}

function closeOrderModal() {
  document.getElementById("order-overlay").classList.add("hidden");
}

// ── Assign Waiter Modal ────────────────────────────────────────────────────

let assigningTableId = null;

function openAssignModal(tableId) {
  assigningTableId = tableId;
  document.getElementById("assign-table-label").textContent = tableId;

  const select = document.getElementById("assign-waiter-select");
  select.innerHTML = "";

  if (allWaiters.length === 0) {
    const opt = document.createElement("option");
    opt.value = "";
    opt.textContent = "No waiters registered";
    opt.disabled = true;
    opt.selected = true;
    select.appendChild(opt);
  } else {
    const defaultOpt = document.createElement("option");
    defaultOpt.value = "";
    defaultOpt.textContent = "— Select a waiter —";
    select.appendChild(defaultOpt);

    allWaiters.forEach((w) => {
      const opt = document.createElement("option");
      opt.value = w.id;
      const fullName = `${w.firstName ?? ""} ${w.lastName ?? ""}`.trim();
      opt.textContent = fullName || w.email || `Waiter #${w.id}`;
      select.appendChild(opt);
    });
  }

  document.getElementById("assign-error").classList.add("hidden");
  document.getElementById("assign-overlay").classList.remove("hidden");
  select.focus();
}

function closeAssignModal() {
  assigningTableId = null;
  document.getElementById("assign-overlay").classList.add("hidden");
}

async function submitAssign() {
  const select = document.getElementById("assign-waiter-select");
  const errorEl = document.getElementById("assign-error");
  const val = select.value;

  if (!val) {
    errorEl.textContent = "Please select a waiter.";
    errorEl.classList.remove("hidden");
    return;
  }

  errorEl.classList.add("hidden");

  try {
    const response = await fetch(`${API_BASE}/table/update`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        id: String(assigningTableId),
        waiterId: String(val),
      }),
    });

    if (!response.ok) {
      throw new Error(`Server returned ${response.status}`);
    }

    closeAssignModal();
    await loadTables();
  } catch (err) {
    console.error("Failed to assign waiter:", err);
    errorEl.textContent = "Could not assign waiter. Please try again.";
    errorEl.classList.remove("hidden");
  }
}

// ── Init ───────────────────────────────────────────────────────────────────

document.addEventListener("DOMContentLoaded", () => {
  document
    .getElementById("assign-confirm")
    .addEventListener("click", submitAssign);
  document
    .getElementById("assign-cancel")
    .addEventListener("click", closeAssignModal);
  document
    .getElementById("order-close")
    .addEventListener("click", closeOrderModal);

  document
    .getElementById("assign-waiter-select")
    .addEventListener("keydown", (e) => {
      if (e.key === "Escape") closeAssignModal();
    });

  loadTables();
  setInterval(loadTables, 5000);
});
