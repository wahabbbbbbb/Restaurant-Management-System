initialize();

async function initialize() {
  const queryString = window.location.search;
  const urlParams = new URLSearchParams(queryString);
  const sessionId = urlParams.get("session_id");
  const response = await fetch(
    `http://localhost:8080/api/checkout/session-status?session_id=${sessionId}`,
  );
  const session = await response.json();

  console.log("Full session object:", session); // Log the entire session
  console.log("Customer email:", session.customer_details?.email); // Log just the email

  if (session.status == "open") {
    window.location.replace("http://localhost:4242/checkout.html");
  } else if (session.status == "paid") {
    document.getElementById("success").classList.remove("hidden");
    document.getElementById("customer-email").textContent =
      session.customer_details.email;
    if (session.receipt_url) {
      document.getElementById("receipt-link").innerHTML =
        `<a href="${session.receipt_url}" target="_blank">View Receipt</a>`;
    }
  }
}
