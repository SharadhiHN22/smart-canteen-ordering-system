// Authentication & Authorization Guard
const Auth = {
  initNavbar(activePage = "") {
    const user = Api.getUser();
    const navLinks = document.getElementById("navLinks");
    if (!navLinks) return;

    if (user) {
      const isAdmin = user.role === "ADMIN";
      navLinks.innerHTML = `
        <li><a href="index.html" class="${activePage === 'home' ? 'active' : ''}">Dashboard</a></li>
        <li><a href="menu.html" class="${activePage === 'menu' ? 'active' : ''}">Menu</a></li>
        <li>
          <a href="cart.html" class="${activePage === 'cart' ? 'active' : ''}">
            Cart <span id="cartCountBadge" class="cart-badge">${Cart.getCount()}</span>
          </a>
        </li>
        <li><a href="orders.html" class="${activePage === 'orders' ? 'active' : ''}">My Orders</a></li>
        ${isAdmin ? `<li><a href="admin.html" class="${activePage === 'admin' ? 'active' : ''}" style="color:var(--primary); font-weight:bold;">Admin Portal</a></li>` : ''}
        <li><span style="font-size:0.85rem; color:var(--text-muted);">Hi, <strong>${user.name.split(' ')[0]}</strong> (${user.role})</span></li>
        <li><button onclick="Auth.logout()" class="btn btn-secondary btn-sm">Logout</button></li>
      `;
    } else {
      navLinks.innerHTML = `
        <li><a href="login.html" class="${activePage === 'login' ? 'active' : ''}">Login / Register</a></li>
        <li><a href="menu.html" class="${activePage === 'menu' ? 'active' : ''}">View Menu</a></li>
      `;
    }
  },

  requireAuth() {
    const user = Api.getUser();
    const token = Api.getToken();
    if (!user || !token) {
      window.location.href = "login.html";
      return false;
    }
    return true;
  },

  requireAdmin() {
    if (!this.requireAuth()) return false;
    const user = Api.getUser();
    if (user.role !== "ADMIN") {
      alert("Access Denied: Admin privileges required.");
      window.location.href = "index.html";
      return false;
    }
    return true;
  },

  logout() {
    Api.clearAuth();
    Cart.clear();
    window.location.href = "login.html";
  }
};
