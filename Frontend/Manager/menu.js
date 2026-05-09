const API_BASE = "http://localhost:8080";

let allItems = [];
let editingId = null;
let deletingId = null;

// ── Toast ──────────────────────────────────────────────────────────────────

let toastTimer = null;
function showToast(message, type = "success") {
  let toast = document.getElementById("menu-toast");
  if (!toast) {
    toast = document.createElement("div");
    toast.id = "menu-toast";
    toast.className = "menu-toast";
    document.body.appendChild(toast);
  }
  toast.textContent = message;
  toast.className = `menu-toast ${type}`;
  requestAnimationFrame(() => {
    requestAnimationFrame(() => toast.classList.add("show"));
  });
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("show"), 3000);
}

// ── Data loading ───────────────────────────────────────────────────────────

async function loadMenu() {
  try {
    const res = await fetch(`${API_BASE}/menu`);
    if (!res.ok) throw new Error();
    allItems = await res.json();
    renderGrid(allItems);
  } catch {
    document.getElementById("menu-grid").innerHTML =
      `<p class="loading-text">Failed to load menu.</p>`;
  }
}

// ── Rendering ──────────────────────────────────────────────────────────────

function renderGrid(items) {
  const grid = document.getElementById("menu-grid");
  grid.innerHTML = "";

  if (items.length === 0) {
    grid.innerHTML = `<p class="loading-text">No items found.</p>`;
    return;
  }

  items.forEach((item, i) => {
    const card = buildCard(item);
    card.style.animationDelay = `${i * 30}ms`;
    grid.appendChild(card);
  });
}

function buildCard(item) {
  const tags =
    Array.isArray(item.tags) && item.tags.length > 0
      ? item.tags.map((t) => `<span class="menu-tag">${t}</span>`).join("")
      : `<span style="color:#aaa;font-size:12px;">No tags</span>`;

  const costPrice = item.costPrice ?? 0;
  const minPrice = costPrice > 0 ? costPrice / 0.4 : null;
  const marginOk = minPrice === null || item.price >= minPrice;
  const marginBadge =
    minPrice !== null
      ? `<span class="menu-margin-badge ${marginOk ? "margin-ok" : "margin-warn"}">
        ${
          marginOk
            ? `✓ ${(((item.price - costPrice) / item.price) * 100).toFixed(1)}% margin`
            : `⚠ Below 60% (min £${minPrice.toFixed(2)})`
        }
       </span>`
      : "";

  const card = document.createElement("div");
  card.className = "menu-card";
  card.innerHTML = `
    <div class="menu-card-header">
      <span class="menu-card-name">${item.name}</span>
      <span class="menu-avail-badge ${item.isAvailable ? "available" : "unavailable"}">
        ${item.isAvailable ? "Available" : "Unavailable"}
      </span>
    </div>
    <div class="menu-card-price-row">
      <span class="menu-card-price">£${Number(item.price).toFixed(2)}</span>
      ${costPrice > 0 ? `<span class="menu-card-cost">cost £${Number(costPrice).toFixed(2)}</span>` : ""}
      ${marginBadge}
    </div>
    <div class="menu-card-desc">${item.description || "—"}</div>
    <div class="menu-card-meta">
      <span class="menu-meta-item">🔥 ${item.calories ?? 0} kcal</span>
      <span class="menu-meta-item">⏱ ${item.preparingTime ?? 0} min</span>
      <span class="menu-meta-item">📦 ${item.units ?? 0} units</span>
    </div>
    <div class="menu-card-tags">${tags}</div>
    <div class="menu-card-actions">
      <button class="menu-edit-btn">Edit</button>
    </div>
  `;

  card
    .querySelector(".menu-edit-btn")
    .addEventListener("click", () => openEditModal(item));

  return card;
}

// ── Search ─────────────────────────────────────────────────────────────────

function handleSearch() {
  const query = document.getElementById("menu-search").value.toLowerCase();
  const filtered = allItems.filter(
    (item) =>
      item.name.toLowerCase().includes(query) ||
      (item.description ?? "").toLowerCase().includes(query),
  );
  renderGrid(filtered);
}

// ── Margin Advisor ─────────────────────────────────────────────────────────

function updateMarginAdvisor() {
  const price = parseFloat(document.getElementById("field-price").value) || 0;
  const costPrice =
    parseFloat(document.getElementById("field-cost-price").value) || 0;
  const advisor = document.getElementById("margin-advisor");
  const advisorText = document.getElementById("margin-advisor-text");

  if (costPrice <= 0) {
    advisor.classList.add("hidden");
    return;
  }

  const minPrice = costPrice / 0.4;
  advisor.classList.remove("hidden");

  if (price < minPrice) {
    advisor.className = "margin-advisor margin-warn";
    advisorText.textContent = `⚠ £${price.toFixed(2)} is below the 60% margin minimum. Raise price to at least £${minPrice.toFixed(2)}.`;
  } else {
    const margin = ((price - costPrice) / price) * 100;
    advisor.className = "margin-advisor margin-ok";
    advisorText.textContent = `✓ Margin is ${margin.toFixed(1)}% — above the 60% minimum (min £${minPrice.toFixed(2)}).`;
  }
}

// ── Edit / Add Modal ───────────────────────────────────────────────────────

function openAddModal() {
  editingId = null;
  document.getElementById("modal-title").textContent = "Add New Item";
  document.getElementById("field-name").value = "";
  document.getElementById("field-cost-price").value = "0.00";
  document.getElementById("field-price").value = "0.00";
  document.getElementById("field-calories").value = "0";
  document.getElementById("field-units").value = "0";
  document.getElementById("field-tags").value = "";
  document.getElementById("field-image").value = "";
  document.getElementById("field-available").value = "true";
  document.getElementById("modal-error").classList.add("hidden");
  document.getElementById("modal-delete-row").classList.add("hidden");
  document.getElementById("margin-advisor").classList.add("hidden");
  document.getElementById("item-overlay").classList.remove("hidden");
}

function openEditModal(item) {
  editingId = item.id;
  document.getElementById("modal-title").textContent = "Edit Item";
  document.getElementById("field-name").value = item.name ?? "";
  document.getElementById("field-cost-price").value = Number(
    item.costPrice ?? 0,
  ).toFixed(2);
  document.getElementById("field-price").value = Number(item.price).toFixed(2);
  document.getElementById("field-calories").value = item.calories ?? 0;
  document.getElementById("field-units").value = item.units ?? 0;
  document.getElementById("field-tags").value = Array.isArray(item.tags)
    ? item.tags.join(", ")
    : "";
  document.getElementById("field-image").value = item.image ?? "";
  document.getElementById("field-available").value = String(
    item.isAvailable ?? true,
  );
  document.getElementById("modal-error").classList.add("hidden");
  document.getElementById("modal-delete-row").classList.remove("hidden");
  document.getElementById("item-overlay").classList.remove("hidden");
  updateMarginAdvisor();
}

function closeEditModal() {
  editingId = null;
  document.getElementById("item-overlay").classList.add("hidden");
}

async function saveItem() {
  const name = document.getElementById("field-name").value.trim();
  const price = document.getElementById("field-price").value.trim();
  const errorEl = document.getElementById("modal-error");

  if (!name || !price || isNaN(Number(price)) || Number(price) < 0) {
    errorEl.textContent = "Name and a valid price are required.";
    errorEl.classList.remove("hidden");
    return;
  }

  errorEl.classList.add("hidden");

  const existingItem =
    editingId !== null ? allItems.find((i) => i.id === editingId) : null;

  const payload = {
    name,
    description: existingItem?.description ?? "",
    price: String(Number(price).toFixed(2)),
    costPrice: document.getElementById("field-cost-price").value || "0",
    calories: document.getElementById("field-calories").value || "0",
    preparingTime: String(existingItem?.preparingTime ?? 0),
    units: document.getElementById("field-units").value || "0",
    tags: document.getElementById("field-tags").value.trim(),
    image: document.getElementById("field-image").value.trim(),
    isAvailable: document.getElementById("field-available").value,
  };

  try {
    let res;
    if (editingId !== null) {
      payload.id = String(editingId);
      res = await fetch(`${API_BASE}/menuItem/update`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
    } else {
      res = await fetch(`${API_BASE}/menu/create`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
    }

    if (!res.ok) throw new Error();

    closeEditModal();
    await loadMenu();
    showToast(
      editingId !== null
        ? "Item updated successfully."
        : "Item added successfully.",
      "success",
    );
  } catch {
    showToast("Failed to save item. Please try again.", "error");
  }
}

// ── Delete Modal ───────────────────────────────────────────────────────────

function openDeleteModal(item) {
  deletingId = item.id;
  document.getElementById("delete-item-name").textContent = item.name;
  document.getElementById("delete-overlay").classList.remove("hidden");
}

function closeDeleteModal() {
  deletingId = null;
  document.getElementById("delete-overlay").classList.add("hidden");
}

async function deleteItem() {
  if (!deletingId) return;

  try {
    const res = await fetch(`${API_BASE}/menu/${deletingId}`, {
      method: "DELETE",
    });
    if (!res.ok) throw new Error();
    closeDeleteModal();
    await loadMenu();
    showToast("Item deleted successfully.", "success");
  } catch {
    showToast("Failed to delete item. Please try again.", "error");
  }
}

// ── Init ───────────────────────────────────────────────────────────────────

document.addEventListener("DOMContentLoaded", () => {
  loadMenu();

  document
    .getElementById("menu-search")
    .addEventListener("input", handleSearch);
  document
    .getElementById("add-item-btn")
    .addEventListener("click", openAddModal);
  document.getElementById("modal-save").addEventListener("click", saveItem);
  document
    .getElementById("modal-cancel")
    .addEventListener("click", closeEditModal);
  document
    .getElementById("delete-confirm")
    .addEventListener("click", deleteItem);
  document
    .getElementById("delete-cancel")
    .addEventListener("click", closeDeleteModal);
  document.getElementById("modal-delete").addEventListener("click", () => {
    const item = allItems.find((i) => i.id === editingId);
    if (!item) return;
    closeEditModal();
    openDeleteModal(item);
  });
  document
    .getElementById("field-price")
    .addEventListener("input", updateMarginAdvisor);
  document
    .getElementById("field-cost-price")
    .addEventListener("input", updateMarginAdvisor);
});
