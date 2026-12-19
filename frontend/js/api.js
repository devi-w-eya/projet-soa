// ===== Configuration =====
const API_BASE = "http://localhost:8088"; // gateway

// ===== Utilitaires DOM =====
const $ = (sel, root = document) => root.querySelector(sel);
const $$ = (sel, root = document) => [...root.querySelectorAll(sel)];

// Échappe le HTML (évite l'injection dans les templates)
const h = s => String(s ?? "").replace(/[&<>"']/g, c =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

// ===== Stockage local (JSON) =====
const store = {
  get(k, fallback = null) {
    try {
      const raw = localStorage.getItem(k);
      return raw === null ? fallback : JSON.parse(raw);
    } catch {
      return fallback;
    }
  },
  set(k, v) { localStorage.setItem(k, JSON.stringify(v)); },
  del(k) { localStorage.removeItem(k); }
};

// ===== Session courante (null si non connecté) =====
const session = store.get("session");

function logout() {
  store.del("session");
  location.replace("index.html");
}

// Décode le payload d'un JWT (affichage seulement, pas de vérification)
function claims(token) {
  try {
    const p = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    const bin = atob(p);
    return JSON.parse(new TextDecoder().decode(Uint8Array.from(bin, c => c.charCodeAt(0))));
  } catch {
    return {};
  }
}

// ===== Messages à l'écran =====
function toast(msg) {
  const t = document.createElement("div");
  t.textContent = msg;
  t.style.cssText =
      "position:fixed;bottom:20px;left:50%;transform:translateX(-50%);" +
      "background:#222;color:#fff;padding:10px 16px;border-radius:8px;" +
      "z-index:9999;max-width:90%;text-align:center";
  document.body.appendChild(t);
  setTimeout(() => t.remove(), 3500);
}

// ===== Formatage =====
const money = cents => (Number(cents || 0) / 100).toFixed(2) + " TND";
const formatPrice = money;
const price = money;


// ===== Appels API via le gateway =====
async function api(path, method = "GET", body) {
  const headers = { "Content-Type": "application/json" };
  if (session && session.token) headers.Authorization = "Bearer " + session.token;

  let res;
  try {
    res = await fetch(API_BASE + path, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined
    });
  } catch {
    toast("Could not reach the server (gateway on localhost:8088).");
    throw new Error("network");
  }

  if (res.status === 204) return null;

  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }

  if (!res.ok) {
    if (res.status === 401 && session) return logout();
    const msg = (data && (data.message || data.error)) || `Request failed (${res.status})`;
    toast(msg);
    throw Object.assign(new Error(msg), { status: res.status, body: data });
  }
  return data;
}

// ===== Navigation par rôle =====
const home = role => ({ RESTAURANT: "restaurant.html", ADMIN: "admin.html" }[role] || "restaurants.html");

function page(active, required) {
  if (!session) return logout();
  const role = session.role;
  const wrong = (required === true && role !== "ADMIN")
      || (required === "RESTAURANT" && role !== "RESTAURANT")
      || (!required && role === "RESTAURANT");
  if (wrong) return location.replace(home(role));

  const link = (id, label) =>
      `<a href="${id}.html" class="${active === id ? "active" : ""}">${label}</a>`;
  const nav = role === "RESTAURANT"
      ? link("restaurant", "Dashboard")
      : link("restaurants", "Restaurants") + link("orders", "My orders") +
      (role === "ADMIN" ? link("admin", "Admin") : "");

  document.body.insertAdjacentHTML("afterbegin",
      `<header><a class="brand" href="${home(role)}">🍔 FoodDelivery</a>
    <nav>${nav}</nav><span class="muted">${h(session.email)}</span>
    <button class="alt" onclick="logout()">Log out</button></header>`);
}