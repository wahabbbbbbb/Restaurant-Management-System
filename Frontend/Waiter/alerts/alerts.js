document.addEventListener("DOMContentLoaded", () => {
  const urgentEl = document.getElementById("alerts-urgent");
  const resolvedEl = document.getElementById("alerts-resolved");

  let alerts = [];

  function getTimeAgo(timestamp) {
    const diff = Math.floor((Date.now() - timestamp) / 1000);
    const mins = Math.floor(diff / 60);
    const secs = diff % 60;
    if (mins === 0) return `${secs}s ago`;
    return `${mins}m ${secs}s ago`;
  }

  function getResolveTime(createdAt, resolvedAt) {
    const diff = Math.floor((resolvedAt - createdAt) / 1000);
    const mins = Math.floor(diff / 60);
    const secs = diff % 60;
    if (mins === 0) return `Resolved after ${secs}s`;
    return `Resolved after ${mins}m ${secs}s`;
  }

  function updateAllTimes() {
    document.querySelectorAll(".time-el").forEach((el) => {
      const createdAt = parseInt(el.dataset.time);
      el.textContent = getTimeAgo(createdAt);
    });
  }

  async function fetchAndRenderAlerts() {
    try {
      const res = await fetch("http://localhost:8080/alerts");
      if (!res.ok) throw new Error("Failed to fetch alerts");
      alerts = await res.json();

      urgentEl.innerHTML = "";
      resolvedEl.innerHTML = "";

      if (alerts.length === 0) {
        urgentEl.innerHTML = `
          <div class="order-card">
            <div class="order-main">
              <div class="order-title">Alerts</div>
              <div class="order-sub">No active alerts.</div>
            </div>
          </div>`;
        return;
      }

      alerts
        .slice()
        .sort((a, b) => a.createdAt - b.createdAt)
        .forEach((alert) => {
          const card = document.createElement("div");
          card.classList.add("order-card");

          const tableNum = parseInt(alert.tableId);

          if (alert.status === "URGENT") {
            card.classList.add("late");
            card.innerHTML = `
              <div class="order-main">
                <div class="order-title">Table ${tableNum}</div>
                <div class="order-sub">
                  URGENT • <span class="time-el" data-time="${alert.createdAt}"></span>
                </div>
              </div>`;

            const button = document.createElement("button");
            button.classList.add("deliver-btn");
            button.textContent = "Mark Resolved";
            button.addEventListener("click", async () => {
              try {
                const res = await fetch(
                  `http://localhost:8080/alerts/${alert.id}/resolve`,
                  { method: "PATCH" },
                );
                if (!res.ok) throw new Error("Failed to resolve alert");
                fetchAndRenderAlerts();
                window.refreshBadge();
              } catch (err) {
                console.error(err);
                window.alert("Failed to resolve alert");
              }
            });

            card.appendChild(button);
            urgentEl.appendChild(card);
          } else if (alert.status === "RESOLVED") {
            card.classList.add("ready");
            card.innerHTML = `
              <div class="order-main">
                <div class="order-title">Table ${tableNum}</div>
                <div class="order-sub">
                  ${getResolveTime(alert.createdAt, alert.resolvedAt || Date.now())}
                </div>
              </div>`;
            resolvedEl.appendChild(card);
          }
        });

      const urgentCount = alerts.filter((a) => a.status === "URGENT").length;
      if (window.updateAlertBadge) window.updateAlertBadge(urgentCount);
    } catch (err) {
      console.error("Error fetching alerts:", err);
      urgentEl.innerHTML = `
        <div class="order-card">
          <div class="order-main">
            <div class="order-title">Error loading alerts</div>
          </div>
        </div>`;
    }
    updateAllTimes();
  }

  fetchAndRenderAlerts();
  setInterval(updateAllTimes, 1000);
  setInterval(fetchAndRenderAlerts, 3000);
});
