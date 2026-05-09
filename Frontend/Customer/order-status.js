function displayTableId() {
  const currTable = document.getElementById("table-id");
  const stored = sessionStorage.getItem("tableId");

  if (currTable && stored) {
    currTable.textContent = `TABLE ID ${stored}`;
  }
}

function getOrderId() {
  const params = new URLSearchParams(window.location.search);
  const url = params.get("orderId");

  if (url) {
    return url;
  }

  return localStorage.getItem("latestOrderId");
}

function formatDateTime(value) {
  if (!value) return "";
  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return value;
  }

  return date.toLocaleString();
}

function showToast(text, type = "success") {
  const toast = document.createElement("div");
  toast.className = `customer-toast ${type}`;
  toast.textContent = text;

  document.body.appendChild(toast);

  requestAnimationFrame(() => {
    toast.classList.add("show");
  });

  setTimeout(() => {
    toast.classList.remove("show");
    setTimeout(() => {
      toast.remove();
    }, 250);
  }, 2400);
}

function getOrderStatus(status) {
  switch (status) {
    case "PENDING":
      return {
        label: "Order received",
        message: "We have received your order!",
        part: 1,
      };
    case "CONFIRMED":
      return {
        label: "Confirmed",
        message: "A staff member has confirmed your order.",
        part: 2,
      };
    case "ACKNOWLEDGED":
      return {
        label: "Preparing",
        message: "The kitchen is preparing your order.",
        part: 3,
      };
    case "PREPARED":
      return {
        label: "Ready",
        message: "Your order is ready.",
        part: 4,
      };
    case "DELIVERED":
    case "CLOSED":
      return {
        label: "Completed",
        message: "Your order has been completed.",
        part: 5,
      };
    case "CANCELED":
      return {
        label: "Canceled",
        message: "This order was canceled.",
        part: 0,
      };
    case "ERROR":
      return {
        label: "Problem with order.",
        message:
          "There was a problem with this order, please contact a waiter.",
        part: 0,
      };
    default:
      return {
        label: "Unknown status.",
        message: "Unknown order status, please contact a waiter.",
        part: 0,
      };
  }
}

function clearHighlight() {
  const statusIds = [
    "status-received",
    "status-confirmed",
    "status-preparing",
    "status-ready",
    "status-completed",
  ];

  for (let i = 0; i < statusIds.length; i++) {
    const part = document.getElementById(statusIds[i]);
    if (part) {
      part.classList.remove("active-status");
    }
  }
}

function updateStatus(partNumber) {
  clearHighlight();

  const orderedStatus = [
    "status-received",
    "status-confirmed",
    "status-preparing",
    "status-ready",
    "status-completed",
  ];

  for (let i = 0; i < partNumber; i++) {
    const part = document.getElementById(orderedStatus[i]);
    if (part) {
      part.classList.add("active-status");
    }
  }
}

async function loadOrder(orderId) {
  const response = await fetch(`http://localhost:8080/orders/${orderId}`);

  if (!response.ok) {
    throw new Error("loadOrder() error");
  }
  return response.json();
}

async function loadOrderItems(orderId) {
  const response = await fetch(
    `http://localhost:8080/order_item/byOrder/${orderId}`,
  );

  if (!response.ok) {
    throw new Error("loadOrderItems() error");
  }
  return response.json();
}

function displayOrder(order) {
  const info = getOrderStatus(order.status);

  document.getElementById("order-id").textContent = `Order #${order.id}`;
  document.getElementById("status-loading").textContent = info.label;
  document.getElementById("status-message").textContent = info.message;
  document.getElementById("status-time-placed").textContent = order.timePlaced
    ? `Placed: ${formatDateTime(order.timePlaced)}`
    : "";
  document.getElementById("status-time-delivered").textContent =
    order.timeDelivered
      ? `Completed: ${formatDateTime(order.timeDelivered)}`
      : "";

  updateStatus(info.part);
}

function displayItems(items) {
  const container = document.getElementById("order-items");
  container.innerHTML = "";

  if (!items || items.length === 0) {
    container.innerHTML = "<p>No items found for this order.</p>";
    return;
  }

  for (let i = 0; i < items.length; i++) {
    const item = items[i];
    const row = document.createElement("div");
    row.className = "status-item-row";

    const name = item.item && item.item.name ? item.item.name : "Item";
    const quantity = item.quantity ? item.quantity : 0;
    const request = item.request ? ` - ${item.request}` : "";

    row.textContent = `${quantity} x ${name}${request}`;
    container.appendChild(row);
  }
}

async function callWaiterForHelp(order) {
  try {
    const tableId =
      sessionStorage.getItem("tableId") || order?.table?.id || order?.table;

    if (!tableId) {
      showToast("Could not determine your table.", "error");
      return;
    }

    const response = await fetch("http://localhost:8080/alerts/call-waiter", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        table: String(tableId),
      }),
    });

    if (!response.ok) {
      throw new Error("Failed to call waiter");
    }

    showToast("✓ Waiter has been alerted to your table.", "success");
  } catch (error) {
    console.error(error);
    showToast("Could not alert a waiter right now.", "error");
  }
}

async function refreshPage() {
  const orderId = getOrderId();

  if (!orderId) {
    showToast("No order ID found.", "error");
    window.location.href = "index.html";
    return;
  }

  try {
    const order = await loadOrder(orderId);
    const items = await loadOrderItems(orderId);

    displayOrder(order);
    displayItems(items);

    const helpButton = document.getElementById("help-button");
    if (helpButton) {
      helpButton.onclick = async function () {
        await callWaiterForHelp(order);
      };
    }
  } catch (error) {
    console.error(error);
    showToast("Could not load order status.", "error");
  }
}

document.addEventListener("DOMContentLoaded", function () {
  displayTableId();
  refreshPage();

  const backButton = document.getElementById("back-button");

  backButton.addEventListener("click", function () {
    window.location.href = "index.html";
  });

  setInterval(refreshPage, 5000);
});
