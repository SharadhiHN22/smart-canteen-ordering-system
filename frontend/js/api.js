// API & Shared Utilities
const API_HOST = window.location.hostname ? window.location.hostname : "localhost";
const API_BASE = window.location.protocol === "file:"
  ? "http://localhost:8080/api"
  : `http://${API_HOST}:8080/api`;

const Api = {
  getToken() {
    return localStorage.getItem("token");
  },

  getUser() {
    const raw = localStorage.getItem("user");
    try {
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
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
    const isFormData = options.body instanceof FormData;
    const headers = {
      ...(isFormData ? {} : { "Content-Type": "application/json" }),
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
          const path = window.location.pathname;
          if (path.endsWith("admin.html")) {
            window.location.href = "admin-login.html";
          } else if (!path.endsWith("menu.html") && !path.endsWith("student-login.html") && !path.endsWith("admin-login.html") && !path.endsWith("login.html")) {
            window.location.href = "student-login.html";
          }
        }
        let errorMsg = data.message || `Request failed with status ${response.status}`;
        if (data.data && typeof data.data === "object" && !Array.isArray(data.data)) {
          const fieldMsgs = Object.values(data.data).join(" ");
          if (fieldMsgs) errorMsg = fieldMsgs;
        }
        throw new Error(errorMsg);
      }

      return data;
    } catch (err) {
      console.error(`API Error on ${endpoint}:`, err);
      throw err;
    }
  },

  // Auth APIs
  register(name, email, password) {
    return this.request("/auth/register", {
      method: "POST",
      body: JSON.stringify({ name, email, password })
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
  },

  // Complaint APIs
  submitComplaint(formData) {
    return this.request("/complaints", {
      method: "POST",
      body: formData
    });
  },

  getMyComplaints() {
    return this.request("/complaints/my");
  },

  async getComplaintPhotoUrl(complaintId) {
    const token = this.getToken();
    const res = await fetch(`${API_BASE}/complaints/${complaintId}/photo`, {
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    });
    if (!res.ok) {
      throw new Error("Could not load uploaded complaint photo.");
    }
    const blob = await res.blob();
    return URL.createObjectURL(blob);
  },

  getAdminComplaints(status = null) {
    const q = status ? `?status=${status}` : "";
    return this.request(`/admin/complaints${q}`);
  },

  updateAdminComplaint(id, status, adminResponse) {
    return this.request(`/admin/complaints/${id}`, {
      method: "PUT",
      body: JSON.stringify({ status, adminResponse })
    });
  }
};

// Cart Management (isolated per student account in localStorage)
const Cart = {
  getStorageKey() {
    const user = Api.getUser();
    if (user && user.id) {
      return `canteen_cart_user_${user.id}`;
    }
    return "canteen_cart_guest";
  },

  normalizeItems(rawList) {
    if (!Array.isArray(rawList)) return [];
    return rawList
      .filter(i => i && (i.id != null || i.menuItemId != null))
      .map(i => ({
        id: Number(i.id != null ? i.id : i.menuItemId),
        name: String(i.name || "Food Item"),
        price: Number(i.price) || 0,
        category: String(i.category || "Snacks"),
        quantity: Math.max(1, Math.min(50, parseInt(i.quantity, 10) || 1))
      }));
  },

  get() {
    const key = this.getStorageKey();
    const user = Api.getUser();
    try {
      let items = this.normalizeItems(JSON.parse(localStorage.getItem(key) || "[]"));

      // If logged-in student has no items yet, migrate any guest/legacy items once
      if (user && user.id && user.role === "STUDENT") {
        const guestRaw = localStorage.getItem("canteen_cart_guest");
        const legacyRaw = localStorage.getItem("canteen_cart");
        const extra = [
          ...this.normalizeItems(guestRaw ? JSON.parse(guestRaw) : []),
          ...this.normalizeItems(legacyRaw ? JSON.parse(legacyRaw) : [])
        ];
        if (extra.length > 0) {
          extra.forEach(item => {
            const match = items.find(x => x.id === item.id);
            if (match) {
              match.quantity = Math.min(50, match.quantity + item.quantity);
            } else {
              items.push(item);
            }
          });
          localStorage.setItem(key, JSON.stringify(items));
        }
        if (guestRaw) localStorage.removeItem("canteen_cart_guest");
        if (legacyRaw) localStorage.removeItem("canteen_cart");
      }

      return items;
    } catch {
      return [];
    }
  },

  save(items) {
    localStorage.setItem(this.getStorageKey(), JSON.stringify(this.normalizeItems(items)));
    this.updateBadge();
  },

  add(menuItem, quantity = 1) {
    const items = this.get();
    const id = Number(menuItem.id != null ? menuItem.id : menuItem.menuItemId);
    const existing = items.find(i => i.id === id);
    if (existing) {
      existing.quantity = Math.min(50, existing.quantity + quantity);
    } else {
      items.push({
        id: id,
        name: String(menuItem.name || "Food Item"),
        price: Number(menuItem.price) || 0,
        category: String(menuItem.category || "Snacks"),
        quantity: Math.max(1, Math.min(50, parseInt(quantity, 10) || 1))
      });
    }
    this.save(items);
  },

  updateQuantity(menuItemId, quantity) {
    const id = Number(menuItemId);
    let items = this.get();
    if (quantity <= 0) {
      items = items.filter(i => i.id !== id);
    } else {
      const target = items.find(i => i.id === id);
      if (target) {
        target.quantity = Math.min(50, quantity);
      }
    }
    this.save(items);
  },

  remove(menuItemId) {
    const id = Number(menuItemId);
    const items = this.get().filter(i => i.id !== id);
    this.save(items);
  },

  clear() {
    localStorage.removeItem(this.getStorageKey());
    localStorage.removeItem("canteen_cart_guest");
    localStorage.removeItem("canteen_cart");
    this.updateBadge();
  },

  getTotal() {
    return this.get().reduce((sum, item) => sum + (Number(item.price) * Number(item.quantity)), 0);
  },

  getCount() {
    return this.get().reduce((sum, item) => sum + Number(item.quantity), 0);
  },

  updateBadge() {
    const badge = document.getElementById("cartCountBadge");
    if (badge) {
      badge.textContent = this.getCount();
    }
  }
};

// Shared UI Helpers
const UI = {
  escapeHtml(str) {
    if (!str && str !== 0) return "";
    return String(str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  },

  formatDateTime(iso) {
    if (!iso) return { date: "-", time: "-" };
    const d = new Date(iso);
    return {
      date: d.toLocaleDateString(undefined, { month: "short", day: "numeric", year: "numeric" }),
      time: d.toLocaleTimeString(undefined, { hour: "2-digit", minute: "2-digit" })
    };
  },

  getOrderStatusLabel(status) {
    const labels = {
      PLACED: "Order Placed",
      ACCEPTED: "Order Accepted",
      PREPARING: "Preparing",
      READY: "Ready for Collection",
      COMPLETED: "Completed / Collected",
      CANCELLED: "Cancelled"
    };
    return labels[status] || status;
  },

  getComplaintStatusLabel(status) {
    const labels = {
      PENDING: "Pending",
      IN_PROGRESS: "In Progress",
      RESOLVED: "Resolved"
    };
    return labels[status] || status;
  },

  getFoodAppearance(item) {
    const name = (item.name || "").toLowerCase();
    const cat = (item.category || "Snacks").toLowerCase();

    if (name.includes("dosa") || name.includes("idli")) {
      return { icon: "🥞", gradient: "linear-gradient(135deg, #fff3e0, #ffe0b2)" };
    }
    if (name.includes("burger") || name.includes("sandwich")) {
      return { icon: "🍔", gradient: "linear-gradient(135deg, #fef3c7, #fde68a)" };
    }
    if (name.includes("roll") || name.includes("wrap")) {
      return { icon: "🌯", gradient: "linear-gradient(135deg, #ecfccb, #d9f99d)" };
    }
    if (name.includes("biryani") || name.includes("rice") || cat.includes("meal")) {
      return { icon: "🍛", gradient: "linear-gradient(135deg, #ffedd5, #fed7aa)" };
    }
    if (name.includes("coffee") || name.includes("tea") || name.includes("juice") || cat.includes("beverage")) {
      return { icon: "☕", gradient: "linear-gradient(135deg, #e0f2fe, #bae6fd)" };
    }
    if (name.includes("samosa") || name.includes("puff")) {
      return { icon: "🥟", gradient: "linear-gradient(135deg, #fef9c3, #fef08a)" };
    }
    if (cat.includes("south")) {
      return { icon: "🥘", gradient: "linear-gradient(135deg, #fff3e0, #fed7aa)" };
    }
    return { icon: "🍽️", gradient: "linear-gradient(135deg, #f3f4f6, #e5e7eb)" };
  },

  toast(message, type = "success") {
    let container = document.getElementById("toastContainer");
    if (!container) {
      container = document.createElement("div");
      container.id = "toastContainer";
      container.className = "toast-container";
      document.body.appendChild(container);
    }
    const toast = document.createElement("div");
    toast.className = `toast toast-${type}`;
    const icon = type === "error" ? "✕" : type === "warning" ? "!" : "✓";
    toast.innerHTML = `<span class="toast-icon">${icon}</span><span>${this.escapeHtml(message)}</span>`;
    container.appendChild(toast);

    requestAnimationFrame(() => toast.classList.add("show"));
    setTimeout(() => {
      toast.classList.remove("show");
      setTimeout(() => toast.remove(), 250);
    }, 3200);
  }
};
