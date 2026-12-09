// Shared API helper for the food-delivery frontend.
// All requests go through the Spring Cloud Gateway.
const API_BASE = "http://localhost:8080";

const Auth = {
  getToken() {
    return localStorage.getItem("jwt");
  },
  setToken(token) {
    localStorage.setItem("jwt", token);
  },
  clear() {
    localStorage.removeItem("jwt");
    localStorage.removeItem("userId");
    localStorage.removeItem("role");
    localStorage.removeItem("email");
  },
  setSession({ token, userId, role, email }) {
    if (token) this.setToken(token);
    if (userId) localStorage.setItem("userId", userId);
    if (role) localStorage.setItem("role", role);
    if (email) localStorage.setItem("email", email);
  },
  getUserId() {
    return localStorage.getItem("userId");
  },
  getRole() {
    return localStorage.getItem("role");
  },
  getEmail() {
    return localStorage.getItem("email");
  },
  isLoggedIn() {
    return !!this.getToken();
  },
  isAdmin() {
    return this.getRole() === "ADMIN";
  },
  logout() {
    this.clear();
    window.location.href = "index.html";
  },
};

// Decode a JWT payload without any verification (display-only; the
// gateway/services are the real enforcement point).
function decodeJwtPayload(token) {
  try {
    const payload = token.split(".")[1];
    const json = atob(payload.replace(/-/g, "+").replace(/_/g, "/"));
    return JSON.parse(decodeURIComponent(escape(json)));
  } catch (e) {
    return null;
  }
}

async function apiFetch(path, options = {}) {
  const headers = Object.assign(
    { "Content-Type": "application/json" },
    options.headers || {}
  );
  const token = Auth.getToken();
  if (token) headers["Authorization"] = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
    });
  } catch (networkErr) {
    throw new Error(
      "Could not reach the server. Is the gateway running on localhost:8080?"
    );
  }

  if (response.status === 204) return null;

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch (e) {
      data = text;
    }
  }

  if (!response.ok) {
    const message =
      (data && (data.message || data.error)) ||
      `Request failed (${response.status})`;
    const err = new Error(message);
    err.status = response.status;
    err.body = data;
    throw err;
  }

  return data;
}

function showError(el, err) {
  if (!el) return;
  el.textContent = err && err.message ? err.message : String(err);
  el.classList.remove("hidden");
}

function clearError(el) {
  if (!el) return;
  el.textContent = "";
  el.classList.add("hidden");
}

function formatPrice(cents) {
  return (cents / 100).toFixed(2) + " TND";
}

function requireLogin() {
  if (!Auth.isLoggedIn()) {
    window.location.href = "index.html";
  }
}

// There's no "list my orders" endpoint in the contract, so we keep a
// local history of order ids this browser has placed, as a convenience.
function saveOrderToHistory(orderId) {
  const key = "orderHistory";
  const list = JSON.parse(localStorage.getItem(key) || "[]");
  if (!list.includes(orderId)) {
    list.unshift(orderId);
    localStorage.setItem(key, JSON.stringify(list.slice(0, 50)));
  }
}
function getOrderHistory() {
  return JSON.parse(localStorage.getItem("orderHistory") || "[]");
}

function requireAdmin() {
  requireLogin();
  if (!Auth.isAdmin()) {
    window.location.href = "restaurants.html";
  }
}

function renderNav(activePage) {
  const nav = document.getElementById("nav");
  if (!nav) return;
  const loggedIn = Auth.isLoggedIn();
  const isAdmin = Auth.isAdmin();

  const links = [];
  if (loggedIn) {
    links.push(`<a href="restaurants.html" class="${activePage === "restaurants" ? "active" : ""}">Restaurants</a>`);
    links.push(`<a href="orders.html" class="${activePage === "orders" ? "active" : ""}">My Orders</a>`);
    if (isAdmin) {
      links.push(`<a href="admin.html" class="${activePage === "admin" ? "active" : ""}">Admin</a>`);
    }
  }

  nav.innerHTML = `
    <div class="nav-inner">
      <a href="${loggedIn ? "restaurants.html" : "index.html"}" class="brand">🍔 FoodDelivery</a>
      <div class="nav-links">${links.join("")}</div>
      <div class="nav-user">
        ${
          loggedIn
            ? `<span class="nav-email">${Auth.getEmail() || ""}</span>
               <button id="logoutBtn" class="btn-ghost">Log out</button>`
            : ""
        }
      </div>
    </div>
  `;

  const logoutBtn = document.getElementById("logoutBtn");
  if (logoutBtn) logoutBtn.addEventListener("click", () => Auth.logout());
}
