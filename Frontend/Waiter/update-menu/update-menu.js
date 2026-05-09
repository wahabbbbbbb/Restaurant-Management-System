const API_BASE = "http://localhost:8080";

let menuItems = [];
let filteredItems = [];

/**
 * Shows a temporary toast notification.
 * @param {string} message
 * @param {string} type - "success" or "error"
 */
function showToast(message, type = "success") {
  let toast = document.getElementById("update-menu-toast");
  if (!toast) {
    toast = document.createElement("div");
    toast.id = "update-menu-toast";
    toast.style.cssText = `
      position: fixed;
      top: 20px;
      right: 20px;
      z-index: 9999;
      min-width: 240px;
      padding: 12px 16px;
      border-radius: 10px;
      font-family: monospace;
      font-size: 13px;
      font-weight: 700;
      box-shadow: 0 4px 16px rgba(0,0,0,0.15);
      border: 2px solid transparent;
      opacity: 0;
      transform: translateX(40px);
      transition: opacity 0.3s ease, transform 0.3s ease;
      pointer-events: none;
    `;
    document.body.appendChild(toast);
  }

  toast.textContent = message;

  if (type === "success") {
    toast.style.background = "#f0faf0";
    toast.style.color = "darkolivegreen";
    toast.style.borderColor = "darkolivegreen";
  } else {
    toast.style.background = "#fff0f0";
    toast.style.color = "#b00020";
    toast.style.borderColor = "#b00020";
  }

  requestAnimationFrame(() => {
    requestAnimationFrame(() => {
      toast.style.opacity = "1";
      toast.style.transform = "translateX(0)";
    });
  });

  clearTimeout(toast._hideTimer);
  toast._hideTimer = setTimeout(() => {
    toast.style.opacity = "0";
    toast.style.transform = "translateX(40px)";
  }, 3000);
}

/**
 * Loads all menu items from the backend.
 */
async function loadMenuItems() {
  try {
    const response = await fetch(`${API_BASE}/menu`);

    if (!response.ok) {
      throw new Error("Failed to fetch menu items");
    }

    const data = await response.json();
    menuItems = data;
    filteredItems = [...menuItems];
    renderMenuItems(filteredItems);
  } catch (error) {
    console.error("Error loading menu items:", error);
    const container = document.getElementById("menu-items-container");
    container.innerHTML = "<p>Failed to load menu items.</p>";
  }
}

/**
 * Renders the given list of menu items into the container.
 * @param {Array} items
 */
function renderMenuItems(items) {
  const container = document.getElementById("menu-items-container");
  container.innerHTML = "";

  if (items.length === 0) {
    container.innerHTML = "<p>No menu items found.</p>";
    return;
  }

  items.forEach((item) => {
    const itemDiv = document.createElement("div");
    itemDiv.className = "menu-item";
    itemDiv.dataset.id = item.id;

    itemDiv.innerHTML = `
      <span class="item-name">${item.name}</span>
      <label>
        Price (£):
        <input
          type="number"
          min="0"
          step="0.01"
          value="${Number(item.price).toFixed(2)}"
          class="price-input"
        />
      </label>
      <button class="avail-btn ${item.isAvailable ? "available" : "unavailable"}">
        ${item.isAvailable ? "Available" : "Unavailable"}
      </button>
    `;

    const priceInput = itemDiv.querySelector(".price-input");
    const availBtn = itemDiv.querySelector(".avail-btn");

    priceInput.addEventListener("input", () => {
      item.price = parseFloat(priceInput.value) || 0;
    });

    availBtn.addEventListener("click", () => {
      item.isAvailable = !item.isAvailable;
      availBtn.classList.toggle("available", item.isAvailable);
      availBtn.classList.toggle("unavailable", !item.isAvailable);
      availBtn.textContent = item.isAvailable ? "Available" : "Unavailable";
    });

    container.appendChild(itemDiv);
  });
}

/**
 * Filters displayed items based on the search input.
 */
function searchItems() {
  const query = document.getElementById("menuSearch").value.toLowerCase();
  filteredItems = menuItems.filter((item) =>
    item.name.toLowerCase().includes(query),
  );
  renderMenuItems(filteredItems);
}

/**
 * Saves all menu item changes to the backend.
 */
async function saveChanges() {
  try {
    for (const item of menuItems) {
      if (item.price < 0) {
        showToast(`✗ Price for ${item.name} cannot be negative.`, "error");
        return;
      }

      const payload = {
        id: String(item.id),
        name: item.name || "",
        description: item.description || "",
        price: String(item.price),
        image: item.image || "",
        tags: Array.isArray(item.tags) ? item.tags.join(",") : "",
        units: String(item.units ?? 0),
        isAvailable: String(item.isAvailable),
        preparingTime: String(item.preparingTime ?? 0),
        calories: String(item.calories ?? 0),
      };

      const response = await fetch(`${API_BASE}/menuItem/update`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (!response.ok) {
        const errorText = await response.text();
        console.error(`Failed to update item ${item.name}:`, errorText);
        throw new Error(`Failed to update item ${item.name}`);
      }
    }

    showToast("✓ Menu changes saved successfully.", "success");
    await loadMenuItems();
  } catch (error) {
    console.error("Error saving menu changes:", error);
    showToast("✗ Failed to save menu changes.", "error");
  }
}

document.addEventListener("DOMContentLoaded", () => {
  loadMenuItems();

  const searchInput = document.getElementById("menuSearch");
  const saveButton = document.getElementById("saveChangesBtn");

  searchInput.addEventListener("input", searchItems);
  saveButton.addEventListener("click", saveChanges);
});
