const API_URL = "http://localhost:8080/api/users";

function showNotification(message, type) {
  const notification = document.getElementById("notification");
  if (!notification) return;
  notification.textContent = message;
  notification.className = `notification ${type}`;
  setTimeout(() => {
    notification.className = "notification hidden";
  }, 4000);
}

// REGISTER USER
function registerUser() {
  const email = document.getElementById("email").value.trim();
  const firstName = document.getElementById("firstName").value.trim();
  const lastName = document.getElementById("lastName").value.trim();
  const password = document.getElementById("password").value;
  const confirmPassword = document.getElementById("confirmPassword").value;

  if (!email || !firstName || !lastName || !password || !confirmPassword) {
    showNotification("Please fill in all fields before continuing.", "error");
    return;
  }

  const emailPattern = /^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$/;
  if (!emailPattern.test(email)) {
    showNotification("Please enter a valid email address.", "error");
    return;
  }

  if (password !== confirmPassword) {
    showNotification(
      "The passwords you entered do not match. Please try again.",
      "error",
    );
    return;
  }

  fetch(API_URL + "/register", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      email,
      firstName,
      lastName,
      password,
      staffCode: 111,
    }),
  })
    .then((response) => {
      if (!response.ok)
        return response.text().then((t) => {
          throw new Error(t);
        });
      return response.text();
    })
    .then((result) => {
      if (result === "PENDING") {
        // Store email for polling on buffer page
        sessionStorage.setItem("pendingEmail", email);
        window.location.href = "pending.html";
      } else {
        showNotification(
          "Account created successfully! Redirecting to login...",
          "success",
        );
        setTimeout(() => (window.location.href = "Login.html"), 2000);
      }
    })
    .catch((error) => {
      showNotification(
        error.message || "Registration failed. Please try again.",
        "error",
      );
    });
}

// LOGIN USER
function loginUser() {
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;

  if (!email || !password) {
    showNotification("Please fill in all fields before continuing.", "error");
    return;
  }

  fetch(API_URL + "/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password }),
  })
    .then((response) => {
      if (!response.ok)
        return response.text().then((t) => {
          throw new Error(t);
        });
      return response.text();
    })
    .then((role) => {
      showNotification("Login successful! Redirecting...", "success");
      sessionStorage.setItem("email", email);

      fetch(
        `http://localhost:8080/api/users/byEmail/${encodeURIComponent(email)}`,
      )
        .then((r) => r.json())
        .then((data) => {
          if (data.id) sessionStorage.setItem("userId", String(data.id));
          if (data.firstName)
            sessionStorage.setItem("firstName", data.firstName);
          if (data.lastName) sessionStorage.setItem("lastName", data.lastName);
        })
        .catch(() => {});

      setTimeout(() => {
        if (role === "WAITER") {
          window.location.href = "../Waiter/index/index.html";
        } else if (role === "KITCHEN") {
          window.location.href = "../Kitchen/kitchen.html";
        } else if (role === "MANAGER") {
          window.location.href = "../Admin/Admin.html";
        }
      }, 1500);
    })
    .catch(() => {
      showNotification("Invalid email or password. Please try again.", "error");
    });
}

// TOGGLE PASSWORD VISIBILITY
function togglePassword(inputId, btn) {
  const input = document.getElementById(inputId);
  const isHidden = input.type === "password";
  input.type = isHidden ? "text" : "password";
  btn.innerHTML = isHidden
    ? `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
         <line x1="1" y1="1" x2="23" y2="23"/>
         <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/>
         <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/>
         <path d="M14.12 14.12A3 3 0 1 1 9.88 9.88"/>
       </svg>`
    : `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
         <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
         <circle cx="12" cy="12" r="3"/>
       </svg>`;
}
