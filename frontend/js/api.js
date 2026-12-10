const home = role => ({ RESTAURANT: "restaurant.html", ADMIN: "admin.html" }[role] || "restaurants.html");

function page(active, required) {
  if (!session) return logout();
  const role = session.role;
  const wrong = (required === true && role !== "ADMIN")
      || (required === "RESTAURANT" && role !== "RESTAURANT")
      || (!required && role === "RESTAURANT");
  if (wrong) return location.replace(home(role));
  const link = (id, label) => `<a href="${id}.html" class="${active === id ? "active" : ""}">${label}</a>`;
  const nav = role === "RESTAURANT" ? link("restaurant", "Dashboard")
      : link("restaurants", "Restaurants") + link("orders", "My orders") + (role === "ADMIN" ? link("admin", "Admin") : "");
  document.body.insertAdjacentHTML("afterbegin", `<header><a class="brand" href="${home(role)}">🍔 FoodDelivery</a>
    <nav>${nav}</nav><span class="muted">${h(session.email)}</span><button class="alt" onclick="logout()">Log out</button></header>`);
}