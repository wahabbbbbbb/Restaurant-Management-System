const API_BASE = "http://localhost:8080";

let allEmployees = [];
let allTables = [];
let allTableOrders = {};
let pendingStaff = [];
let currentFilter = "ALL";
let activeTab = "employees";

// ── Data loading ───────────────────────────────────────────────────────────

async function loadEmployees() {
  const [waiterRes, kitchenRes] = await Promise.all([
    fetch(`${API_BASE}/api/users/byRole/WAITER`)
      .then((r) => r.json())
      .catch(() => []),
    fetch(`${API_BASE}/api/users/byRole/KITCHEN`)
      .then((r) => r.json())
      .catch(() => []),
  ]);
  allEmployees = [...waiterRes, ...kitchenRes];
}

async function loadTables() {
  const results = await Promise.all(
    Array.from({ length: 12 }, (_, i) =>
      fetch(`${API_BASE}/table/${i + 1}`)
        .then((r) => (r.ok ? r.json() : null))
        .catch(() => null),
    ),
  );
  allTables = results.filter(Boolean);
}

/**
 * Loads all orders for every table and stores them keyed by tableId.
 */
async function loadAllTableOrders() {
  const results = await Promise.all(
    Array.from({ length: 12 }, (_, i) =>
      fetch(`${API_BASE}/orders/byTable/${i + 1}`)
        .then((r) => (r.ok ? r.json() : []))
        .catch(() => []),
    ),
  );
  allTableOrders = {};
  results.forEach((orders, i) => {
    allTableOrders[i + 1] = orders;
  });
}

async function loadPending() {
  try {
    pendingStaff = await fetch(`${API_BASE}/api/users/pending`).then((r) =>
      r.json(),
    );
  } catch {
    pendingStaff = [];
  }
}

function getAssignedTables(userId) {
  return allTables
    .filter((t) => t.waiter && String(t.waiter.id) === String(userId))
    .map((t) => t.id)
    .sort((a, b) => a - b);
}

/**
 * Calculates total delivered sales for a waiter across their assigned tables.
 * @param {number[]} tableIds
 * @returns {number}
 */
function calcWaiterSales(tableIds) {
  let total = 0;
  tableIds.forEach((tableId) => {
    const orders = allTableOrders[tableId] ?? [];
    orders.forEach((order) => {
      if (order.status === "DELIVERED") {
        total += Number(order.total ?? 0);
      }
    });
  });
  return total;
}

// ── Render employees ───────────────────────────────────────────────────────

function renderEmployees() {
  const grid = document.getElementById("employees-grid");
  const filtered =
    currentFilter === "ALL"
      ? allEmployees
      : allEmployees.filter((e) => e.role === currentFilter);

  if (filtered.length === 0) {
    grid.innerHTML = `<p class="loading-text">No employees found.</p>`;
    return;
  }

  grid.innerHTML = "";
  filtered.forEach((emp, i) => {
    const card = buildEmployeeCard(emp);
    card.style.animationDelay = `${i * 40}ms`;
    grid.appendChild(card);
  });
}

function buildEmployeeCard(emp) {
  const fullName = `${emp.firstName ?? ""} ${emp.lastName ?? ""}`.trim() || "—";
  const role = emp.role ?? "UNKNOWN";
  const roleClass = role.toLowerCase();
  const isOnline = emp.online === true || emp.isOnline === true;
  const assignedTables = role === "WAITER" ? getAssignedTables(emp.id) : [];
  const sales = role === "WAITER" ? calcWaiterSales(assignedTables) : null;

  const tablesHtml =
    role === "WAITER"
      ? assignedTables.length > 0
        ? assignedTables
            .map((id) => `<span class="emp-table-chip">Table ${id}</span>`)
            .join("")
        : `<span class="emp-no-tables">No tables assigned</span>`
      : `<span class="emp-no-tables">N/A</span>`;

  const salesHtml =
    role === "WAITER"
      ? `
    <div class="emp-info-row">
      <span class="emp-info-label">Total Sales</span>
      <span class="emp-info-value emp-sales">£${sales.toFixed(2)}</span>
    </div>`
      : "";

  const card = document.createElement("div");
  card.className = "emp-card";
  card.innerHTML = `
    <div class="emp-card-header">
      <span class="emp-name">${fullName}</span>
      <span class="emp-role-badge ${roleClass}">${role}</span>
    </div>
    <div class="emp-info-row">
      <span class="emp-info-label">Email</span>
      <span class="emp-info-value">${emp.email ?? "—"}</span>
    </div>
    <div class="emp-info-row">
      <span class="emp-info-label">Status</span>
      <span class="emp-status">
        <span class="emp-status-dot ${isOnline ? "online" : "offline"}"></span>
        ${isOnline ? "Online" : "Offline"}
      </span>
    </div>
    ${salesHtml}
    <div class="emp-tables">
      <span class="emp-tables-label">Tables:</span>
      ${tablesHtml}
    </div>
  `;
  return card;
}

// ── Render pending ─────────────────────────────────────────────────────────

function renderPending() {
  const grid = document.getElementById("pending-grid");
  const badge = document.getElementById("pending-badge");

  badge.textContent = pendingStaff.length;
  if (pendingStaff.length > 0) {
    badge.classList.remove("hidden");
  } else {
    badge.classList.add("hidden");
  }

  if (pendingStaff.length === 0) {
    grid.innerHTML = `
      <div style="grid-column:1/-1; text-align:center; padding:40px 0;">
        <p style="font-family:monospace; color:#aaa; font-size:14px;">
          No pending registrations.
        </p>
      </div>`;
    return;
  }

  grid.innerHTML = "";
  pendingStaff.forEach((p, i) => {
    const card = buildPendingCard(p);
    card.style.animationDelay = `${i * 40}ms`;
    grid.appendChild(card);
  });
}

function buildPendingCard(p) {
  const fullName = `${p.firstName ?? ""} ${p.lastName ?? ""}`.trim() || "—";
  const time = p.requestedAt
    ? new Date(p.requestedAt).toLocaleString("en-GB")
    : "Unknown";

  const card = document.createElement("div");
  card.className = "pending-card";
  card.innerHTML = `
    <div class="pending-card-header">
      <span class="pending-name">${fullName}</span>
      <span class="pending-time">${time}</span>
    </div>
    <div class="pending-email-row">${p.email ?? "—"}</div>
    <div class="pending-actions">
      <button class="pending-approve-waiter">Approve as Waiter</button>
      <button class="pending-approve-kitchen">Approve as Kitchen</button>
      <button class="pending-reject">Reject</button>
    </div>
  `;

  card
    .querySelector(".pending-approve-waiter")
    .addEventListener("click", () => approveStaff(p.id, "WAITER", card));
  card
    .querySelector(".pending-approve-kitchen")
    .addEventListener("click", () => approveStaff(p.id, "KITCHEN", card));
  card
    .querySelector(".pending-reject")
    .addEventListener("click", () => rejectStaff(p.id, card));

  return card;
}

async function approveStaff(id, role, cardEl) {
  try {
    const res = await fetch(`${API_BASE}/api/users/pending/${id}/approve`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ role }),
    });
    if (!res.ok) throw new Error("Approval failed");
    cardEl.style.opacity = "0";
    cardEl.style.transition = "opacity 0.3s ease";
    setTimeout(async () => {
      await Promise.all([loadPending(), loadEmployees()]);
      renderPending();
      renderEmployees();
    }, 300);
  } catch (err) {
    console.error("Failed to approve:", err);
    alert("Failed to approve staff member. Please try again.");
  }
}

async function rejectStaff(id, cardEl) {
  try {
    const res = await fetch(`${API_BASE}/api/users/pending/${id}`, {
      method: "DELETE",
    });
    if (!res.ok) throw new Error("Rejection failed");
    cardEl.style.opacity = "0";
    cardEl.style.transition = "opacity 0.3s ease";
    setTimeout(async () => {
      await loadPending();
      renderPending();
    }, 300);
  } catch (err) {
    console.error("Failed to reject:", err);
    alert("Failed to reject registration. Please try again.");
  }
}

// ── Tab switching ──────────────────────────────────────────────────────────

function initTabs() {
  document.getElementById("tab-employees").addEventListener("click", () => {
    activeTab = "employees";
    document.getElementById("tab-employees").classList.add("active");
    document.getElementById("tab-pending").classList.remove("active");
    document.getElementById("panel-employees").classList.remove("hidden");
    document.getElementById("panel-pending").classList.add("hidden");
  });

  document.getElementById("tab-pending").addEventListener("click", () => {
    activeTab = "pending";
    document.getElementById("tab-pending").classList.add("active");
    document.getElementById("tab-employees").classList.remove("active");
    document.getElementById("panel-pending").classList.remove("hidden");
    document.getElementById("panel-employees").classList.add("hidden");
  });
}

function initFilters() {
  document.querySelectorAll(".emp-filter-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document
        .querySelectorAll(".emp-filter-btn")
        .forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      currentFilter = btn.getAttribute("data-role");
      renderEmployees();
    });
  });
}

// ── Init ───────────────────────────────────────────────────────────────────

async function init() {
  try {
    await Promise.all([
      loadEmployees(),
      loadTables(),
      loadPending(),
      loadAllTableOrders(),
    ]);
    renderEmployees();
    renderPending();
  } catch (err) {
    console.error("Failed to load:", err);
  }
}

document.addEventListener("DOMContentLoaded", () => {
  initTabs();
  initFilters();
  init();

  // Refresh every 10 seconds
  setInterval(async () => {
    await Promise.all([
      loadPending(),
      loadEmployees(),
      loadTables(),
      loadAllTableOrders(),
    ]);
    renderPending();
    renderEmployees();
  }, 10000);
});
