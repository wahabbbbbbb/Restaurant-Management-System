const stripe = Stripe(CONFIG.STRIPE_PUBLIC_KEY);

initialize();

// Creates a Checkout Session
async function initialize() {
  const fetchClientSecret = async () => {
    // const orderId = new URLSearchParams(window.location.search).get('orderId');
    const orderId = sessionStorage.getItem("orderId");
    if (!orderId) {
      alert("Order ID not found; ask your waiter for confirmation");
    }
    window.location.origin;
    const response = await fetch(
      "http://localhost:8080/api/checkout/create-session",
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          orderId: orderId.toString(),
          origin: window.location.origin.toString(),
        }),
      },
    );

    if (!response.ok) {
      const text = await response.text().catch(() => "");
      throw new Error(`fetchClientSecret failed: ${response.status} ${text}`);
    }

    const { clientSecret } = await response.json();
    return clientSecret;
  };

  const checkout = await stripe.initEmbeddedCheckout({
    fetchClientSecret,
  });

  // Mounts Checkout
  checkout.mount("#checkout");
}
