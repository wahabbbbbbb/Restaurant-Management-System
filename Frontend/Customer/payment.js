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
      if (currentItems[j].name == name && currentItems[j].request == request) {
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
 * Clears the cart from localStorage.
 */
function clearCart() {
  localStorage.removeItem("cart");
}

/**
 * Calculates the total price of the cart.
 * @param {Array} items
 * @returns {number}
 */
function calculateTotal(items) {
  return items.reduce(function (total, item) {
    return total + item.price * item.qty;
  }, 0);
}

/**
 * Submits the order to the backend and returns the created order.
 * @param {Array} currCart
 * @param {boolean} paid
 * @returns {Object} the created order
 */
async function submitOrder(currCart) {
  const total = calculateTotal(currCart);
  const tableId = sessionStorage.getItem("tableId") || "";

  const orderResponse = await fetch("http://localhost:8080/orders/create", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      total: total.toString(),
      table_id: tableId,
    }),
  });

  if (!orderResponse.ok) {
    alert(
      "Issue creating order; please try again later or contact wait staff.",
    );
  }

  const createdOrder = await orderResponse.json();
  const orderId = createdOrder.id;
  if (!orderId) {
    alert("no ID");
  }
  window.sessionStorage.setItem("orderId", orderId);

  for (let i = 0; i < currCart.length; i++) {
    const item = currCart[i];

    const itemResponse = await fetch(
      "http://localhost:8080/order_item/create",
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          order_id: orderId.toString(),
          menu_id: item.id.toString(),
          quantity: item.qty.toString(),
          request: item.request || "",
        }),
      },
    );

    if (!itemResponse.ok) {
      throw new Error("item response error.");
    }
  }

  return createdOrder;
}

document.addEventListener("DOMContentLoaded", function () {
  applyTableId();

  const cart = readCart();
  if (cart.length == 0) {
    showCustomerToast("✗ Your cart is empty.", "error");
    setTimeout(() => {
      window.location.href = "index.html";
    }, 2000);
    return;
  }

  const payByCard = document.getElementById("pay-card");
  const payAtTable = document.getElementById("pay-manual");
  const cardDetails = document.getElementById("card-details");
  const cardNumber = document.getElementById("card-number");
  const cardCVV = document.getElementById("card-cvv");
  const confirmPayment = document.getElementById("confirm-card");
  const thankYou = document.getElementById("thank-you");

  payByCard.addEventListener("click", async function () {
    const currCart = rebuildCart(readCart());
    try {
      await submitOrder(currCart);
      clearCart();
      window.location.href = "../Stripe/checkout.html";
    } catch (error) {
      console.log(error);
      alert("Could not place order, please try again.");
    }
    thankYou.style.display = "none";
  });

  payAtTable.addEventListener("click", async function () {
    const currCart = rebuildCart(readCart());

    try {
      const createdOrder = await submitOrder(currCart);
      clearCart();
      showCustomerToast(
        "✓ Order placed! Your waiter will confirm the order shortly.",
        "success",
      );
      setTimeout(() => {
        window.location.href = `order-status.html?orderId=${createdOrder.id}`;
      }, 2000);
    } catch (error) {
      console.error(error);
      showCustomerToast("✗ Could not place order. Please try again.", "error");
    }
  });

  confirmPayment.addEventListener("click", async function () {
    const cardNumberTemp = cardNumber.value.replace(/\D/g, "");
    if (
      cardNumberTemp.length != 16 ||
      cardCVV.value.length > 4 ||
      cardCVV.value.length == 0
    ) {
      showCustomerToast("✗ Please enter a valid card number.", "error");
      return;
    }

    const currCart = rebuildCart(readCart());

    try {
      await submitOrder(currCart);
      clearCart();
      showCustomerToast("✓ Payment successful — thank you!", "success");
      setTimeout(() => {
        window.location.href = `order-status.html?orderId=${createdOrder.id}`;
      }, 2000);
    } catch (error) {
      console.error(error);
      showCustomerToast("✗ Could not place order. Please try again.", "error");
    }
  });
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
