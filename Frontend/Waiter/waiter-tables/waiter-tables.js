(function () {
  const API_BASE = "http://localhost:8080";

  function injectDrawer() {
    const toggle = document.createElement("button");
    toggle.className = "drawer-toggle";
    toggle.id = "drawer-toggle";
    toggle.setAttribute("aria-label", "Open waiter tables");
    toggle.textContent = "MY TABLES";

    const backdrop = document.createElement("div");
    backdrop.className = "drawer-backdrop";
    backdrop.id = "drawer-backdrop";

    const drawer = document.createElement("div");
    drawer.className = "drawer";
    drawer.id = "drawer";
    drawer.setAttribute("role", "dialog");
    drawer.setAttribute("aria-modal", "true");
    drawer.innerHTML = `
      <div class="drawer-header">
        <div>
          <p class="drawer-name" id="drawer-name">Loading...</p>
          <p class="drawer-email" id="drawer-email"></p>
        </div>
        <button class="drawer-close" id="drawer-close">✕ Close</button>
      </div>
      <div class="drawer-body">
        <div>
          <p class="drawer-section-title">Status</p>
          <div class="drawer-summary">
            <span class="drawer-pill online">● Online</span>
          </div>
        </div>
        <div>
          <p class="drawer-section-title">Assigned Tables</p>
          <div class="drawer-tables" id="drawer-tables">
            <p class="drawer-empty">Loading tables...</p>
          </div>
        </div>
      </div>
    `;

    document.body.appendChild(toggle);
    document.body.appendChild(backdrop);
    document.body.appendChild(drawer);
  }

  function openDrawer() {
    document.getElementById("drawer").classList.add("open");
    document.getElementById("drawer-backdrop").classList.add("open");
    document.body.classList.add("drawer-open");
  }

  function closeDrawer() {
    document.getElementById("drawer").classList.remove("open");
    document.getElementById("drawer-backdrop").classList.remove("open");
    document.body.classList.remove("drawer-open");
  }

  async function loadWaiterInfo() {
    const userId = sessionStorage.getItem("userId");
    const firstName = sessionStorage.getItem("firstName");

    if (!userId) {
      document.getElementById("drawer-name").textContent =
        firstName || "Unknown";
      document.getElementById("drawer-tables").innerHTML =
        `<p class="drawer-empty">Could not load table info — please log in again.</p>`;
      return;
    }

    try {
      const res = await fetch(`${API_BASE}/waiters/${userId}`);
      if (res.ok) {
        const waiter = await res.json();
        const fullName =
          waiter.firstName && waiter.lastName
            ? `${waiter.firstName} ${waiter.lastName}`
            : firstName || "Waiter";
        document.getElementById("drawer-name").textContent = fullName;
        document.getElementById("drawer-email").textContent =
          waiter.email || "";
      } else {
        document.getElementById("drawer-name").textContent =
          firstName || "Waiter";
      }
    } catch {
      document.getElementById("drawer-name").textContent =
        firstName || "Waiter";
    }

    try {
      const results = await Promise.all(
        Array.from({ length: 12 }, (_, i) =>
          fetch(`${API_BASE}/table/${i + 1}`)
            .then((r) => (r.ok ? r.json() : null))
            .catch(() => null),
        ),
      );

      const allTables = results.filter(Boolean);
      const myTables = allTables.filter(
        (t) => t.waiter && String(t.waiter.id) === String(userId),
      );

      const tablesEl = document.getElementById("drawer-tables");

      if (myTables.length === 0) {
        tablesEl.innerHTML = `<p class="drawer-empty">No tables assigned to you yet.</p>`;
        return;
      }

      const [pending, current] = await Promise.all([
        fetch(`${API_BASE}/orders/byStatus?status=PENDING`)
          .then((r) => r.json())
          .catch(() => []),
        fetch(`${API_BASE}/orders/current`)
          .then((r) => r.json())
          .catch(() => []),
      ]);

      const activeOrders = [...pending, ...current];
      const activeTableIds = new Set(
        activeOrders.map((o) => o.table?.id).filter(Boolean),
      );

      tablesEl.innerHTML = "";
      myTables
        .sort((a, b) => a.id - b.id)
        .forEach((table) => {
          const hasOrder = activeTableIds.has(table.id);
          const row = document.createElement("div");
          row.className = "drawer-table-row";
          row.innerHTML = `
            <span class="drawer-table-num">Table ${table.id}</span>
            <span class="drawer-table-status ${hasOrder ? "has-order" : "no-order"}">
              ${hasOrder ? "Active order" : "No orders"}
            </span>
          `;
          tablesEl.appendChild(row);
        });
    } catch (err) {
      console.error("Failed to load tables for drawer:", err);
      document.getElementById("drawer-tables").innerHTML =
        `<p class="drawer-empty">Failed to load table info.</p>`;
    }
  }

  function closePreviousPanelIfOpen() {
    const previousPanel = document.getElementById("previous-panel");
    if (!previousPanel || !previousPanel.classList.contains("open")) return;

    const previousToggle = document.getElementById("previous-toggle");
    const previousBackdrop = document.getElementById("previous-backdrop");

    previousPanel.classList.remove("open");
    previousBackdrop?.classList.remove("open");
    previousToggle?.classList.remove("open");
    previousToggle?.setAttribute("aria-expanded", "false");
    previousPanel.setAttribute("aria-hidden", "true");
    document.body.classList.remove("previous-open");
  }

  document.addEventListener("DOMContentLoaded", () => {
    injectDrawer();

    document.getElementById("drawer-toggle").addEventListener("click", () => {
      const drawer = document.getElementById("drawer");
      const isOpen = drawer.classList.contains("open");

      if (isOpen) {
        closeDrawer();
      } else {
        closePreviousPanelIfOpen();
        openDrawer();
        loadWaiterInfo();
      }
    });

    document
      .getElementById("drawer-close")
      .addEventListener("click", closeDrawer);

    document
      .getElementById("drawer-backdrop")
      .addEventListener("click", closeDrawer);

    document.addEventListener("keydown", (e) => {
      if (
        e.key === "Escape" &&
        document.body.classList.contains("drawer-open")
      ) {
        closeDrawer();
      }
    });
  });
})();
