// API & Shared Utilities
const API_BASE = "http://localhost:8080/api";

const Api = {
  getToken() {
    return localStorage.getItem("token");
  },

  getUser() {
    const raw = localStorage.getItem("user");
    return raw ? JSON.parse(raw) : null;
  },

  setAuth(token, user) {
    localStorage.setItem("token", token);
    localStorage.setItem("user", JSON.stringify(user));
  },

  clearAuth() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
  },

  async request(endpoint, options = {}) {
    const url = `${API_BASE}${endpoint}`;
    const headers = {
      "Content-Type": "application/json",
      ...(options.headers || {})
    };

    const token = this.getToken();
    if (token) {
      headers["Authorization"] = `Bearer ${token}`;
    }

    try {
      const response = await fetch(url, { ...options, headers });
      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        if (response.status === 401 && !endpoint.includes("/auth/")) {
          this.clearAuth();
          if (!window.location.pathname.endsWith("menu.html") && !window.location.pathname.endsWith("login.html")) {
            window.location.href = "login.html";
          }
        }
        const errorMsg = data.message || `Request failed with status ${response.status}`;
        throw new Error(errorMsg);
      }

      return data;
    } catch (err) {
      console.error(`API Error on ${endpoint}:`, err);
      throw err;
    }
  },

  // Auth APIs
  register(name, email, password, role = "STUDENT") {
    return this.request("/auth/register", {
      method: "POST",
      body: JSON.stringify({ name, email, password, role })
    });
  },

  login(email, password) {
    return this.request("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password })
    });
  },

  // Menu APIs
  getMenu(all = false) {
    return this.request(`/menu?all=${all}`);
  },

  createMenuItem(item) {
    return this.request("/menu", {
      method: "POST",
      body: JSON.stringify(item)
    });
  },

  updateMenuItem(id, item) {
    return this.request(`/menu/${id}`, {
      method: "PUT",
      body: JSON.stringify(item)
    });
  },

  deleteMenuItem(id) {
    return this.request(`/menu/${id}`, {
      method: "DELETE"
    });
  },

  toggleAvailability(id, available) {
    return this.request(`/menu/${id}/availability?available=${available}`, {
      method: "PATCH"
    });
  },

  // Order APIs
  placeOrder(items) {
    return this.request("/orders", {
      method: "POST",
      body: JSON.stringify({ items })
    });
  },

  getMyOrders() {
    return this.request("/orders/my-orders");
  },

  getOrderById(id) {
    return this.request(`/orders/${id}`);
  },

  cancelOrder(id) {
    return this.request(`/orders/${id}/cancel`, {
      method: "PUT"
    });
  },

  // Admin Order APIs
  getAdminOrders(status = null) {
    const q = status ? `?status=${status}` : "";
    return this.request(`/admin/orders${q}`);
  },

  updateOrderStatus(id, status) {
    return this.request(`/admin/orders/${id}/status`, {
      method: "PUT",
      body: JSON.stringify({ status })
    });
  }
};

// Cart Management (stored locally in browser)
const Cart = {
  get() {
    return JSON.parse(localStorage.getItem("canteen_cart") || "[]");
  },

  save(items) {
    localStorage.setItem("canteen_cart", JSON.stringify(items));
    this.updateBadge();
  },

  add(menuItem, quantity = 1) {
    const items = this.get();
    const existing = items.find(i => i.id === menuItem.id);
    if (existing) {
      existing.quantity += quantity;
    } else {
      items.push({
        id: menuItem.id,
        name: menuItem.name,
        price: menuItem.price,
        quantity: quantity
      });
    }
    this.save(items);
  },

  updateQuantity(menuItemId, quantity) {
    let items = this.get();
    if (quantity <= 0) {
      items = items.filter(i => i.id !== menuItemId);
    } else {
      const target = items.find(i => i.id === menuItemId);
      if (target) {
        target.quantity = quantity;
      }
    }
    this.save(items);
  },

  remove(menuItemId) {
    const items = this.get().filter(i => i.id !== menuItemId);
    this.save(items);
  },

  clear() {
    localStorage.removeItem("canteen_cart");
    this.updateBadge();
  },

  getTotal() {
    return this.get().reduce((sum, item) => sum + (parseFloat(item.price) * item.quantity), 0);
  },

  getCount() {
    return this.get().reduce((sum, item) => sum + item.quantity, 0);
  },

  updateBadge() {
    const badge = document.getElementById("cartCountBadge");
    if (badge) {
      badge.textContent = this.getCount();
    }
  }
};
