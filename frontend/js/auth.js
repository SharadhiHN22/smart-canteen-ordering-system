// Authentication & Authorization Guard
const Auth = {
  initNavbar(activePage = "") {
    const user = Api.getUser();
    const navbar = document.querySelector(".navbar");
    const navLinks = document.getElementById("navLinks");
    if (!navLinks) return;

    // Add mobile hamburger button once
    if (navbar && !document.getElementById("navToggleBtn")) {
      const toggleBtn = document.createElement("button");
      toggleBtn.id = "navToggleBtn";
      toggleBtn.type = "button";
      toggleBtn.className = "nav-toggle";
      toggleBtn.setAttribute("aria-label", "Toggle navigation menu");
      toggleBtn.innerHTML = "&#9776;";
      toggleBtn.onclick = () => navLinks.classList.toggle("open");
      navbar.insertBefore(toggleBtn, navLinks);
    }

    if (user && Api.getToken()) {
      const isAdmin = user.role === "ADMIN";
      const firstName = UI.escapeHtml((user.name || "User").split(" ")[0]);
      const roleLabel = UI.escapeHtml(user.role || "STUDENT");

      if (isAdmin) {
        navLinks.innerHTML = `
          <li><a href="admin.html" class="${activePage === 'admin' ? 'active' : ''}">Admin Dashboard</a></li>
          <li><a href="admin.html#orders" id="navAdminOrders" onclick="if(window.switchAdminTab){switchAdminTab('orders');}">Manage Orders</a></li>
          <li><a href="admin.html#menu" id="navAdminMenu" onclick="if(window.switchAdminTab){switchAdminTab('menu');}">Manage Menu</a></li>
          <li><a href="admin.html#complaints" id="navAdminComplaints" onclick="if(window.switchAdminTab){switchAdminTab('complaints');}">Manage Complaints</a></li>
          <li class="nav-user-pill">Hi, <strong>${firstName}</strong> <span class="role-tag role-admin">${roleLabel}</span></li>
          <li><button type="button" onclick="Auth.logout()" class="btn btn-secondary btn-sm">Logout</button></li>
        `;
      } else {
        navLinks.innerHTML = `
          <li><a href="index.html" class="${activePage === 'home' ? 'active' : ''}">Dashboard</a></li>
          <li><a href="menu.html" class="${activePage === 'menu' ? 'active' : ''}">Menu</a></li>
          <li>
            <a href="cart.html" class="${activePage === 'cart' ? 'active' : ''}">
              Cart <span id="cartCountBadge" class="cart-badge">${Cart.getCount()}</span>
            </a>
          </li>
          <li><a href="orders.html" class="${activePage === 'orders' ? 'active' : ''}">My Orders</a></li>
          <li><a href="complaints.html" class="${activePage === 'complaints' ? 'active' : ''}">Complaints</a></li>
          <li class="nav-user-pill">Hi, <strong>${firstName}</strong> <span class="role-tag">${roleLabel}</span></li>
          <li><button type="button" onclick="Auth.logout()" class="btn btn-secondary btn-sm">Logout</button></li>
        `;
      }
    } else {
      navLinks.innerHTML = `
        <li><a href="menu.html" class="${activePage === 'menu' ? 'active' : ''}">Menu</a></li>
        <li><a href="student-login.html" class="${activePage === 'student-login' ? 'active' : ''}">Student Login</a></li>
        <li><a href="student-register.html" class="${activePage === 'student-register' ? 'active' : ''}">Register</a></li>
        <li><a href="admin-login.html" class="${activePage === 'admin-login' ? 'active' : ''}">Admin Login</a></li>
      `;
    }
  },

  requireAuth(loginPage = "student-login.html") {
    const user = Api.getUser();
    const token = Api.getToken();
    if (!user || !token) {
      window.location.href = loginPage;
      return false;
    }
    return true;
  },

  requireStudent() {
    if (!this.requireAuth("student-login.html")) return false;
    const user = Api.getUser();
    if (user.role === "ADMIN") {
      window.location.href = "admin.html";
      return false;
    }
    return true;
  },

  guardStudentPage() {
    const user = Api.getUser();
    if (user && Api.getToken() && user.role === "ADMIN") {
      window.location.href = "admin.html";
      return false;
    }
    return true;
  },

  requireAdmin() {
    if (!this.requireAuth("admin-login.html")) return false;
    const user = Api.getUser();
    if (user.role !== "ADMIN") {
      alert("Access Denied: Admin privileges required.");
      window.location.href = "index.html";
      return false;
    }
    return true;
  },

  logout() {
    const user = Api.getUser();
    const wasAdmin = user && user.role === "ADMIN";
    Api.clearAuth();
    localStorage.removeItem("canteen_cart_guest");
    localStorage.removeItem("canteen_cart");
    window.location.href = wasAdmin ? "admin-login.html" : "student-login.html";
  }
};
