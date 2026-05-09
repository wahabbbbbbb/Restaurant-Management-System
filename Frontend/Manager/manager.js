const API_BASE = "http://localhost:8080";

// ── Data loading ───────────────────────────────────────────────────────────

async function loadDashboard() {
  try {
    const data = await fetch(`${API_BASE}/manager/overview`).then((r) =>
      r.json(),
    );
    renderTables(data.tables ?? []);
    renderOrders(data.orders ?? {});
    renderServiceRequests(data.serviceRequests ?? []);
    renderStock(data.stock ?? []);
  } catch (err) {
    console.error("Failed to load dashboard:", err);
    setError("tables-list");
    setError("orders-summary");
    setError("service-requests");
    setError("stock-list");
  }
}

// ── Rendering ──────────────────────────────────────────────────────────────

function renderTables(tables) {
  const el = document.getElementById("tables-list");
  el.innerHTML = "";

  if (tables.length === 0) {
    el.innerHTML = `<p class="loading-text">No tables found.</p>`;
    return;
  }

  tables.forEach((table) => {
    const hasOrders = table.activeOrders && table.activeOrders.length > 0;
    const waiterName = table.waiterName ?? "Unassigned";

    let badgeClass, badgeText;
    if (table.hasAlert) {
      badgeClass = "badge-urgent";
      badgeText = "Alert";
    } else if (hasOrders) {
      badgeClass = "badge-occupied";
      badgeText = "Occupied";
    } else {
      badgeClass = "badge-free";
      badgeText = "Free";
    }

    const row = document.createElement("div");
    row.className = "info-row";
    row.innerHTML = `
      <div class="info-main">
        <span class="info-label">Table ${table.tableId}</span>
        <span class="info-sub">Waiter: ${waiterName}</span>
      </div>
      <span class="badge ${badgeClass}">${badgeText}</span>
    `;
    el.appendChild(row);
  });
}

function renderOrders(orders) {
  const el = document.getElementById("orders-summary");

  const pending = (orders.pending ?? []).length;
  const inKitchen = (orders.inKitchen ?? []).length;
  const ready = (orders.ready ?? []).length;
  const delivered = (orders.delivered ?? []).length;

  el.innerHTML = `
    <div class="summary-grid">
      <div class="summary-box">
        <div class="summary-number">${pending}</div>
        <div class="summary-label">Pending</div>
      </div>
      <div class="summary-box">
        <div class="summary-number">${inKitchen}</div>
        <div class="summary-label">In Kitchen</div>
      </div>
      <div class="summary-box">
        <div class="summary-number">${ready}</div>
        <div class="summary-label">Ready</div>
      </div>
      <div class="summary-box">
        <div class="summary-number">${delivered}</div>
        <div class="summary-label">Delivered</div>
      </div>
    </div>
  `;
}

function renderServiceRequests(requests) {
  const el = document.getElementById("service-requests");
  el.innerHTML = "";

  if (requests.length === 0) {
    el.innerHTML = `<p class="loading-text">No outstanding requests.</p>`;
    return;
  }

  requests.forEach((req) => {
    const source = req.source ?? "UNKNOWN";
    const message = req.message ?? "No message";
    const age = req.createdAt ? formatAge(req.createdAt) : "";

    const row = document.createElement("div");
    row.className = "info-row";
    row.innerHTML = `
      <div class="info-main">
        <span class="info-label">Table ${req.tableId}</span>
        <span class="info-sub">${message}</span>
      </div>
      <div class="info-main" style="align-items: flex-end;">
        <span class="badge badge-urgent">${source}</span>
        <span class="info-sub">${age}</span>
      </div>
    `;
    el.appendChild(row);
  });
}

function renderStock(items) {
  const el = document.getElementById("stock-list");
  el.innerHTML = "";

  if (items.length === 0) {
    el.innerHTML = `<p class="loading-text">No menu items found.</p>`;
    return;
  }

  items.forEach((item) => {
    let badgeClass, badgeText;
    if (item.stockStatus === "OUT") {
      badgeClass = "badge-out";
      badgeText = "Out";
    } else if (item.stockStatus === "LOW") {
      badgeClass = "badge-low";
      badgeText = `Low (${item.units})`;
    } else {
      badgeClass = "badge-free";
      badgeText = `${item.units} units`;
    }

    const row = document.createElement("div");
    row.className = "info-row";
    row.innerHTML = `
      <div class="info-main">
        <span class="info-label">${item.name}</span>
        <span class="info-sub">£${Number(item.price).toFixed(2)}</span>
      </div>
      <span class="badge ${badgeClass}">${badgeText}</span>
    `;
    el.appendChild(row);
  });
}

// ── Helpers ────────────────────────────────────────────────────────────────

function formatAge(createdAt) {
  const diffMs = Date.now() - createdAt;
  const diffMin = Math.floor(diffMs / 60000);
  if (diffMin < 1) return "just now";
  if (diffMin === 1) return "1 min ago";
  return `${diffMin} min ago`;
}

function setError(elementId) {
  const el = document.getElementById(elementId);
  if (el) {
    el.innerHTML = `<p class="loading-text">Failed to load.</p>`;
  }
}

// ── Init ───────────────────────────────────────────────────────────────────

document.addEventListener("DOMContentLoaded", () => {
  loadDashboard();
  setInterval(loadDashboard, 10000);
});
