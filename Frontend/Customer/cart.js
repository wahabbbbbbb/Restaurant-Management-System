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
 * Reads the cart data from localStorage and reformats it into an array.
 * @returns an empty array if the user's cart was empty, else returns the reformatted cart array.
 */
function readCart() {
  const data = localStorage.getItem("cart");
  if (!data) return [];
  try {
    const parseData = JSON.parse(data);
    if (Array.isArray(parseData)) {
      return parseData;
    } else {
      return [];
    }
  } catch {
    return [];
  }
}

/**
 * Removes one instance of an item from the cart.
 * @param {Array} cart
 * @param {String} name
 * @param {String} request
 * @returns {Array}
 */
function removeItem(cart, name, request) {
  const newCart = [];
  let removed = 0;

  for (let i = 0; i < cart.length; i++) {
    const item = cart[i];
    const itemRequest = item.request || "";

    if (removed == 0 && item.name == name && itemRequest == request) {
      removed = 1;
      continue;
    }

    newCart.push(item);
  }
  return newCart;
}

/**
 * Rebuilds cart into grouped items with quantities.
 * @param {Array} cart
 * @returns {Array}
 */
function rebuildCart(cart) {
  const currentItems = [];

  for (let i = 0; i < cart.length; i++) {
    const item = cart[i];
    if (!item) continue;

    const id = item.id;
    const name = item.name;
    const price = Number(item.price);
    const image = item.image;
    const request = item.request || "";

    let exists = -1;

    for (let j = 0; j < currentItems.length; j++) {
      if (
        currentItems[j].name == name &&
        (currentItems[j].request || "") == (item.request || "")
      ) {
        exists = j;
        break;
      }
    }

    if (exists != -1) {
      currentItems[exists].qty += 1;
    } else {
      currentItems.push({
        id: id,
        name: name,
        price: price,
        image: image,
        qty: 1,
        request: request,
      });
    }
  }
  return currentItems;
}

/**
 * Displays all cart items on the cart page.
 * @returns {void}
 */
function displayCart() {
  const cart = readCart();
  const items = rebuildCart(cart);

  const cartList = document.getElementById("cart-list");
  const cartTotal = document.getElementById("cart-total");
  const cartEmpty = document.getElementById("cart-empty");

  cartList.innerHTML = "";

  if (items.length == 0) {
    cartEmpty.style.display = "block";
    cartTotal.textContent = "Total Price: £0.00";
    return;
  }

  cartEmpty.style.display = "none";

  let total = 0;

  for (let i = 0; i < items.length; i++) {
    const item = items[i];
    const subtotal = item.price * item.qty;
    total += subtotal;

    const row = document.createElement("div");
    row.className = "cart-item";

    let requestText = "";
    if (item.request) {
      requestText = "<br><small>Request: " + item.request + "</small>";
    }

    row.innerHTML =
      "<p>" +
      item.name +
      " (" +
      item.qty +
      ") - £" +
      subtotal.toFixed(2) +
      requestText +
      ' <button class="minus-button">-</button></p>';

    const minusButton = row.querySelector(".minus-button");

    minusButton.addEventListener("click", function () {
      const current = readCart();
      const updatedCart = removeItem(current, item.name, item.request);
      localStorage.setItem("cart", JSON.stringify(updatedCart));
      displayCart();
    });

    cartList.appendChild(row);
  }

  cartTotal.textContent = `Total Price: £${total.toFixed(2)}`;
}

document.addEventListener("DOMContentLoaded", function () {
  applyTableId();
  displayCart();

  const confirmButton = document.getElementById("confirm-order");
  const callWaiterButton = document.getElementById("call-waiter");

  if (confirmButton) {
    confirmButton.addEventListener("click", function () {
      const cart = readCart();
      if (cart.length == 0) {
        showCustomerToast("✗ Your cart is empty.", "error");
        return;
      }
      window.location.href = "payment.html";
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

/**
 * Applies the stored table ID to the header label.
 */
function applyTableId() {
  const label = document.getElementById("table-id");
  const stored = sessionStorage.getItem("tableId");
  if (label && stored) {
    label.textContent = `TABLE ID ${String(stored).padStart(2, "0")}`;
  }
}
