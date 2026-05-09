const counterEl = document.getElementById("alert-counter");

function animateBadge() {
  counterEl.classList.add("pop");
  setTimeout(() => counterEl.classList.remove("pop"), 300);
}

// Update badge count and animate
window.updateAlertBadge = (count) => {
  if (!counterEl) return;

  counterEl.textContent = count;

  if (count > 0) {
    counterEl.classList.add("new-alert");
    setTimeout(() => counterEl.classList.remove("new-alert"), 500);
    animateBadge();
  } else {
    counterEl.style.display = "none";
  }
};

// Fetch current urgent alerts and update badge
window.refreshBadge = async () => {
  try {
    const res = await fetch("http://localhost:8080/alerts/urgent");
    if (!res.ok) throw new Error("Failed to fetch alerts");
    const alerts = await res.json();
    const urgentCount = alerts.filter((a) => a.status === "URGENT").length;
    window.updateAlertBadge(urgentCount);
  } catch (err) {
    console.error("Error updating alert badge:", err);
  }
};

// Auto-refresh badge every 3 seconds
window.refreshBadge();
setInterval(window.refreshBadge, 3000);
