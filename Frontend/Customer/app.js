/**
 * Shows a temporary toast notification to the customer.
 * @param {string} message - the message to display
 * @param {string} type - "success" or "error"
 */
function showCustomerToast(message, type = "success") {
  let toast = document.getElementById("customer-toast");
  if (!toast) {
    toast = document.createElement("div");
    toast.id = "customer-toast";
    toast.className = "customer-toast";
    document.body.appendChild(toast);
  }

  toast.textContent = message;
  toast.className = `customer-toast ${type}`;

  requestAnimationFrame(() => {
    requestAnimationFrame(() => toast.classList.add("show"));
  });

  clearTimeout(toast._hideTimer);
  toast._hideTimer = setTimeout(() => {
    toast.classList.remove("show");
  }, 4000);
}

/**
 * Executes when the DOM content fully loads and ensures that
 * the HTML is ready before making any changes to it through this file.
 */
document.addEventListener("DOMContentLoaded", () => {
  initTableId();

  loadMenuItems();
  filter();

  let checkoutButton = document.getElementById("checkout-button");
  let cartButton = document.getElementById("cart-button");
  const callWaiterButton = document.getElementById("call-waiter");

  if (checkoutButton) {
    checkoutButton.addEventListener("click", function () {
      window.location.href = "cart.html";
    });
  }

  if (cartButton) {
    cartButton.addEventListener("click", function () {
      window.location.href = "cart.html";
    });
  }

  if (callWaiterButton) {
    callWaiterButton.addEventListener("click", async () => {
      const tableId = sessionStorage.getItem("tableId") || "1";

      try {
        const response = await fetch(
          "http://localhost:8080/alerts/call-waiter",
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ table: tableId }),
          },
        );

        if (!response.ok) throw new Error("Network error");

        showCustomerToast("✓ Waiter has been notified!", "success");
      } catch (err) {
        console.error(err);
        showCustomerToast(
          "✗ Failed to notify waiter. Please try again.",
          "error",
        );
      }
    });
  }
});

let menuItems = [];
let cart = [];
const selectedFilters = new Set();
let selectedCategory = "All";

const currCart = localStorage.getItem("cart");
if (currCart) {
  cart = JSON.parse(currCart);
}
syncCart();
updateCart();

/**
 * Shows a modal prompting the customer to enter their table number.
 * If a table ID is already stored in sessionStorage it is applied immediately
 * and the modal is skipped entirely.
 */
function initTableId() {
  const overlay = document.getElementById("table-modal-overlay");
  const input = document.getElementById("table-id-input");
  const confirmBtn = document.getElementById("table-modal-confirm");
  const errorMsg = document.getElementById("table-modal-error");
  const tableLabel = document.getElementById("table-id");

  const stored = sessionStorage.getItem("tableId");
  if (stored) {
    applyTableId(stored, tableLabel);
    overlay.classList.add("hidden");
    return;
  }

  overlay.classList.remove("hidden");

  function confirm() {
    const val = input.value.trim();
    const num = parseInt(val, 10);

    if (!val || isNaN(num) || num < 1 || num > 12) {
      errorMsg.classList.remove("hidden");
      input.focus();
      return;
    }

    errorMsg.classList.add("hidden");
    sessionStorage.setItem("tableId", num);
    applyTableId(num, tableLabel);

    overlay.classList.add("table-modal-fade-out");
    overlay.addEventListener(
      "animationend",
      () => overlay.classList.add("hidden"),
      { once: true },
    );
  }

  confirmBtn.addEventListener("click", confirm);

  input.addEventListener("keydown", function (e) {
    if (e.key === "Enter") confirm();
  });
}

/**
 * Updates the header TABLE ID label.
 * @param {number|string} id - The table number.
 * @param {HTMLElement} label - The #table-id element in the header.
 */
function applyTableId(id, label) {
  if (label) {
    label.textContent = `TABLE ID ${String(id).padStart(2, "0")}`;
  }
}

/**
 * Normalises a raw menu item from the backend.
 */
function normaliseItems(item) {
  return {
    id: Number(item.id),
    name: item.name,
    price: Number(item.price),
    tags: Array.isArray(item.tags) ? item.tags : [],
    category: item.category,
    image: item.image,
    calories: item.calories ?? 0,
    description: item.description || "",
    isAvailable: item.isAvailable ?? item.available ?? true,
  };
}

/**
 * Syncs the in-memory cart with localStorage.
 */
function syncCart() {
  try {
    const currCart = localStorage.getItem("cart");
    cart = currCart ? JSON.parse(currCart) : [];
    if (!Array.isArray(cart)) {
      cart = [];
    }
  } catch (error) {
    console.error("syncCart error", error);
    cart = [];
  }
}

/**
 * Updates the cart counter badge in the header.
 */
function updateCart() {
  const counter = document.getElementById("cart-counter");
  counter.textContent = cart.length;
}

/**
 * Fetches menu data from the backend and renders it.
 * @function loadMenuItems
 */
async function loadMenuItems() {
  const menuContainer = document.getElementById("menu");

  try {
    const response = await fetch("http://localhost:8080/menu/vat");
    if (!response.ok) {
      throw new Error("Network response error.");
    }

    const menuData = await response.json();
    menuItems = menuData.map(normaliseItems);
    console.log(menuItems);
    filter();

    filterMenu();
    syncCart();
    updateCart();
  } catch (error) {
    console.error(
      "An error occurred while attempting to load the menu. Error:",
      error,
    );
    menuContainer.innerHTML = "<p>Failed to load menu.</p>";
  }
}

/**
 * Filters the menu based on selected filter tags.
 */
function filterMenu() {
  const menuContainer = document.getElementById("menu");
  menuContainer.innerHTML = "";

  let filtered = [];

  for (let i = 0; i < menuItems.length; i++) {
    const item = menuItems[i];

    if (!item.isAvailable) {
      continue;
    }

    let matchCategory = false;

    if (selectedCategory == "All") {
      matchCategory = true;
    } else if (item.category == selectedCategory) {
      matchCategory = true;
    }

    if (!matchCategory) {
      continue;
    }

    const itemTags = item.tags || [];
    let matchTags = true;

    for (const tag of selectedFilters) {
      if (!itemTags.includes(tag)) {
        matchTags = false;
        break;
      }
    }
    if (matchTags) {
      filtered.push(item);
    }
  }

  for (let i = 0; i < filtered.length; i++) {
    const menuItemDiv = createMenuItem(filtered[i]);
    menuContainer.appendChild(menuItemDiv);
  }
}

/**
 * Adds click functionality to filter buttons.
 */
function filter() {
  const filterBar = document.getElementById("filter-bar");
  if (!filterBar) return;

  filterBar.innerHTML = "";

  const categories = ["All", "Main", "Side", "Dessert"];

  let newTags = [];

  for (let i = 0; i < menuItems.length; i++) {
    const itemTags = menuItems[i].tags || [];
    for (let j = 0; j < itemTags.length; j++) {
      if (!newTags.includes(itemTags[j])) {
        newTags.push(itemTags[j]);
      }
    }
  }

  const categorySection = document.createElement("div");

  categorySection.className = "filter-section";

  const categoryTag = document.createElement("p");
  categoryTag.className = "filter-tag";
  categorySection.appendChild(categoryTag);

  const categoryButton = document.createElement("div");
  categoryButton.className = "filter-group";

  for (let i = 0; i < categories.length; i++) {
    const category = categories[i];
    const button = document.createElement("button");
    button.className = "filter-button";
    button.textContent = category;

    if (selectedCategory == category) {
      button.classList.add("clicked");
    }

    button.addEventListener("click", function () {
      selectedCategory = category;
      filter();
      filterMenu();
    });

    categoryButton.appendChild(button);
  }

  categorySection.appendChild(categoryButton);

  const tagSection = document.createElement("div");
  tagSection.className = "filter-section";

  const dietTags = document.createElement("p");
  dietTags.className = "filter-tag";
  tagSection.appendChild(dietTags);

  const tagButtons = document.createElement("div");
  tagButtons.className = "filter-group";

  for (let i = 0; i < newTags.length; i++) {
    const tag = newTags[i];
    const button = document.createElement("button");
    button.className = "filter-button";
    button.textContent = tag;

    if (selectedFilters.has(tag)) {
      button.classList.add("clicked");
    }

    button.addEventListener("click", function () {
      if (selectedFilters.has(tag)) {
        selectedFilters.delete(tag);
      } else {
        selectedFilters.add(tag);
      }

      filter();
      filterMenu();
    });
    tagButtons.appendChild(button);
  }

  tagSection.appendChild(tagButtons);
  filterBar.appendChild(categorySection);
  filterBar.appendChild(tagSection);
}

/**
 * Creates a DOM element for a single menu item.
 * @param {Object} item - A menu item object retrieved from the backend.
 * @returns {HTMLDivElement}
 */
function createMenuItem(item) {
  const div = document.createElement("div");
  div.classList.add("menu-item");

  if (!item.isAvailable) {
    div.classList.add("menu-item-unavailable");
  }

  div.innerHTML = `
    <div class="menu-image-wrapper">
      <img src="${item.image}" class="menu-image" alt="${item.name}">
      ${!item.isAvailable ? `<div class="out-of-stock-overlay"><span class="out-of-stock-label">Not in stock</span></div>` : ""}
    </div>
    <h3>${item.name}</h3>
    <div class="menu-row">
      <p class="price">£${item.price.toFixed(2)}</p>
      <button class="add-button" data-id="${item.name}" ${!item.isAvailable ? "disabled" : ""}>
        <img src="resources/add.png" class="add-logo"/>
      </button>
    </div>
  `;

  const addBtn = div.querySelector(".add-button");

  if (item.isAvailable) {
    addBtn.addEventListener("click", function (event) {
      event.stopPropagation();
      syncCart();
      cart.push(item);
      localStorage.setItem("cart", JSON.stringify(cart));
      updateCart();
    });

    div.addEventListener("click", function () {
      window.location.href = `details.html?id=${item.id}`;
    });
  }

  return div;
}

// Show back button if navigated from manager panel
const params = new URLSearchParams(window.location.search);
if (params.get("from") === "manager") {
  sessionStorage.setItem("fromManager", "true");
}

if (sessionStorage.getItem("fromManager") === "true") {
  const btn = document.getElementById("managerBackBtn");
  if (btn) btn.classList.remove("hidden");
}

document.addEventListener("DOMContentLoaded", () => {
  initTableId();

  loadMenuItems();
  filter();

  let checkoutButton = document.getElementById("checkout-button");
  let cartButton = document.getElementById("cart-button");
  const callWaiterButton = document.getElementById("call-waiter");

  if (checkoutButton) {
    checkoutButton.addEventListener("click", function () {
      window.location.href = "cart.html";
    });
  }

  if (cartButton) {
    cartButton.addEventListener("click", function () {
      window.location.href = "cart.html";
    });
  }

  if (callWaiterButton) {
    callWaiterButton.addEventListener("click", async () => {
      const tableId = sessionStorage.getItem("tableId") || "1";

      try {
        const response = await fetch(
          "http://localhost:8080/alerts/call-waiter",
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ table: tableId }),
          },
        );

        if (!response.ok) throw new Error("Network error");

        showCustomerToast("✓ Waiter has been notified!", "success");
      } catch (err) {
        console.error(err);
        showCustomerToast(
          "✗ Failed to notify waiter. Please try again.",
          "error",
        );
      }
    });
  }

  setInterval(loadMenuItems, 10000);
});
