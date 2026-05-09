document.addEventListener("DOMContentLoaded", async function () {
  applyTableId();
  const param = new URLSearchParams(window.location.search);
  const id = param.get("id");

  if (!id) {
    document.body.innerHTML = "<p>Item not found.</p>";
    return;
  }

  let item = null;

  try {
    const response = await fetch(`${"http://localhost:8080"}/menu/${id}`);
    if (!response.ok) {
      throw new Error("Failed to fetch item details.");
    }

    item = await response.json();
    item.tags = Array.isArray(item.tags) ? item.tags : [];
    item.price = Number(item.price);
  } catch (error) {
    console.error(error);
    document.body.innerHTML = "<p> item not found </p>";
    return;
  }

  document.getElementById("item-name").textContent = item.name;
  document.getElementById("item-image").src = item.image;
  document.getElementById("item-price").textContent =
    `£${item.price.toFixed(2)}`;
  document.getElementById("item-calorie").textContent = `${item.calories} kcal`;

  const tagList = document.getElementById("tag-list");
  tagList.innerHTML = "";

  if (item.tags.length == 0) {
    const tag = document.createElement("li");
    tag.textContent = "None";
    tagList.appendChild(tag);
  } else {
    for (let i = 0; i < item.tags.length; i++) {
      const tag = document.createElement("li");
      tag.textContent = item.tags[i];
      tagList.appendChild(tag);
    }
  }

  const addRequestButton = document.getElementById("request-button");
  const requestBox = document.getElementById("request");

  function updateCart() {
    const cartCounter = document.getElementById("cart-counter");
    if (!cartCounter) return;

    let cart = [];
    const currCart = localStorage.getItem("cart");

    if (currCart) {
      cart = JSON.parse(currCart);
    }

    cartCounter.textContent = cart.length;
  }

  addRequestButton.addEventListener("click", function () {
    let cart = [];
    const currCart = localStorage.getItem("cart");

    if (currCart) {
      cart = JSON.parse(currCart);
    }

    const newItem = {
      id: item.id,
      name: item.name,
      price: item.price,
      image: item.image,
      request: requestBox.value.trim(),
    };

    cart.push(newItem);
    localStorage.setItem("cart", JSON.stringify(cart));

    updateCart();
  });

  const checkoutButton = document.getElementById("checkout-button");
  const cartButton = document.getElementById("cart-button");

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

  updateCart();
});

function applyTableId() {
  const label = document.getElementById("table-id");
  const stored = sessionStorage.getItem("tableId");
  if (label && stored) {
    label.textContent = `TABLE ID ${String(stored).padStart(2, "0")}`;
  }
}
