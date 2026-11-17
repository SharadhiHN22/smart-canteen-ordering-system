# Smart Canteen Architecture Documentation

## 1. Overview
The **Smart Canteen Ordering System** is a full-stack, modular web application designed for campus dining. It enables students to browse food menus, maintain a shopping cart, place orders, and track preparation statuses in real time. Canteen staff/administrators manage menu availability and fulfill orders through a defined lifecycle.

---

## 2. Layered Architecture

```
Client (HTML5/CSS3/Vanilla JS fetch)
   │
   ▼ HTTP REST (JSON)
Spring Boot Controllers
   │
   ▼
Spring Boot Services (Business & Validation logic)
   │
   ▼
Spring Data JPA Repositories
   │
   ▼
MySQL Database (Relational persistence)
```

### Backend Package Layout
- `com.canteen.controller`: REST endpoints for Auth, Menu, Orders, and Admin operations.
- `com.canteen.service`: Business logic, order total calculation, and status progression validation.
- `com.canteen.repository`: Spring Data JPA interfaces for entity queries.
- `com.canteen.entity`: Relational entities (`User`, `MenuItem`, `Order`, `OrderItem`).
- `com.canteen.dto`: Request/Response data transfer objects ensuring no password exposure.
- `com.canteen.exception`: Global exception handlers delivering structured error JSON.
- `com.canteen.config`: Spring Security, JWT filters, BCrypt hashing, and initial data seeding.

---

## 3. Order Lifecycle Flow

The order status follows this exact state machine:

```
[PLACED] ──> [ACCEPTED] ──> [PREPARING] ──> [READY] ──> [COMPLETED]
   │             │
   └───[CANCEL]──┘ (Allowed only before PREPARING)
```

1. **PLACED**: Order has been created and verified by backend.
2. **ACCEPTED**: Canteen staff acknowledged the order.
3. **PREPARING**: Food is being prepared in the kitchen. Cancellation is locked.
4. **READY**: Food is ready for pickup at the canteen counter.
5. **COMPLETED**: Order has been picked up by the student.

---

## 4. Database Schema

### `users`
- `id` (BIGINT, Primary Key)
- `name` (VARCHAR)
- `email` (VARCHAR, Unique)
- `password` (VARCHAR, BCrypt hashed)
- `role` (ENUM: `STUDENT`, `ADMIN`)
- `created_at` (TIMESTAMP)

### `menu_items`
- `id` (BIGINT, Primary Key)
- `name` (VARCHAR)
- `description` (TEXT)
- `price` (DECIMAL(10,2))
- `available` (BOOLEAN)
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)

### `orders`
- `id` (BIGINT, Primary Key)
- `user_id` (BIGINT, Foreign Key -> `users.id`)
- `total_amount` (DECIMAL(10,2))
- `status` (ENUM: `PLACED`, `ACCEPTED`, `PREPARING`, `READY`, `COMPLETED`, `CANCELLED`)
- `created_at` (TIMESTAMP)

### `order_items`
- `id` (BIGINT, Primary Key)
- `order_id` (BIGINT, Foreign Key -> `orders.id`)
- `menu_item_id` (BIGINT, Foreign Key -> `menu_items.id`)
- `quantity` (INT)
- `price` (DECIMAL(10,2), Snapshot at time of order)

---

## 5. Docker, Jenkins, & Kubernetes Readiness

- **Externalized Database Config**: Uses `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`.
- **Stateless Authentication**: Uses signed JWT tokens; multiple backend replicas can run seamlessly in Kubernetes.
- **Standalone Builds**: Built using standard Maven with an offline-capable profile.
