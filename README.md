# Smart Canteen Ordering System 🍽️

A complete, modular, and container-ready web application for campus dining built with **Spring Boot, MySQL, and Vanilla HTML/CSS/JavaScript**.

Designed from the ground up to be easily containerized with **Docker**, built/tested via **Jenkins CI/CD**, and orchestrated on **Kubernetes (Minikube)**.

---

## 🛠️ Technology Stack

- **Frontend**: HTML5, CSS3, Vanilla JavaScript (`fetch` API)
- **Backend**: Java 17 + Spring Boot 3.2.5
- **Database**: MySQL 8.0 (with in-memory H2 test profile for automated CI testing)
- **Security**: Spring Security + BCrypt password hashing + JWT authentication
- **Build Tool**: Apache Maven
- **Containerization**: Docker (multi-stage build ready)
- **Orchestration**: Kubernetes manifests ready

---

## 📂 Project Structure

```text
smart-canteen/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/canteen/
│   │   │   │   ├── config/          # Security, JWT, CORS, Data seeding
│   │   │   │   ├── controller/      # REST API Controllers
│   │   │   │   ├── dto/             # Request & Response DTOs
│   │   │   │   ├── entity/          # JPA Entities (User, MenuItem, Order, OrderItem)
│   │   │   │   ├── exception/       # Global exception handling
│   │   │   │   ├── repository/      # Spring Data JPA repositories
│   │   │   │   └── service/         # Business logic & Order validation
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   │       ├── java/com/canteen/    # Unit & Integration tests
│   │       └── resources/
│   │           └── application-test.properties
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── index.html                   # Student Dashboard & Live Order Tracker
│   ├── login.html                   # Student / Admin Login & Registration
│   ├── menu.html                    # Food Menu with search & Add-to-Cart
│   ├── cart.html                    # Cart overview, quantity controls, Place Order
│   ├── orders.html                  # Student Order History & Cancel flow
│   ├── admin.html                   # Admin Portal: Manage Menu & Order Progression
│   ├── css/
│   │   └── style.css
│   └── js/
│       ├── api.js                   # REST API client & Cart state management
│       └── auth.js                  # Authentication & Role guard
│
├── k8s/                             # Kubernetes manifests readiness
├── docs/                            # Architecture and schema documentation
├── postman/                         # Ready-to-import Postman collection
├── .gitignore
└── README.md
```

---

## 🚀 How to Run Locally

### 1. Database Setup (MySQL)
Create the MySQL database:
```sql
CREATE DATABASE smart_canteen;
```
Configure environment variables if using custom credentials (or pass them when launching Spring Boot):
- `DB_HOST`: Hostname (default: `localhost`)
- `DB_PORT`: Port (default: `3306`)
- `DB_NAME`: Database name (default: `smart_canteen`)
- `DB_USERNAME`: Username (default: `root`)
- `DB_PASSWORD`: Password (default: `root`)

*(Note: Spring Boot will automatically create and update the database tables on startup via Hibernate DDL auto).*

### 2. Run the Backend
From the `backend` folder:
```bash
mvn spring-boot:run
```
Or with custom database environment variables:
```bash
DB_HOST=localhost DB_PORT=3306 DB_NAME=smart_canteen DB_USERNAME=root DB_PASSWORD=your_password mvn spring-boot:run
```
The server will start on `http://localhost:8080`.

**Default Seeded Users:**
- **Admin**: `admin@canteen.com` | Password: `admin123`
- **Student**: `student@canteen.com` | Password: `student123`

### 3. Run the Frontend
Simply open `frontend/index.html` or `frontend/login.html` in any web browser, or serve it using any local static server:
```bash
# Using Python
cd frontend
python -m http.server 3000

# Or using Node http-server
npx http-server frontend -p 3000
```
Open `http://localhost:3000` in your browser.

---

## 🧪 Automated Testing (JUnit & Maven)

To execute all automated unit and business logic tests:
```bash
cd backend
mvn test
```
All 18 automated tests verify:
- Student Registration & duplicate email prevention
- Login authentication & BCrypt password verification
- Menu item retrieval (available vs admin all)
- Menu item creation and availability toggles
- Cart validation (empty cart check, item availability check)
- Backend order total calculation and price snapshotting
- Order cancellation rules (allowed before `PREPARING`, blocked during `PREPARING` and beyond)
- Valid order status transitions (`PLACED → ACCEPTED → PREPARING → READY → COMPLETED`)

---

## 📡 REST API Reference

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new user (`STUDENT` or `ADMIN`) |
| `POST` | `/api/auth/login` | Public | Login and receive JWT Bearer token |
| `GET` | `/api/menu` | Public | Get all available food items (or all with `?all=true`) |
| `GET` | `/api/menu/{id}` | Public | Get food item details |
| `POST` | `/api/menu` | Admin | Create a new food item |
| `PUT` | `/api/menu/{id}` | Admin | Update food item details |
| `DELETE` | `/api/menu/{id}` | Admin | Delete a food item |
| `PATCH` | `/api/menu/{id}/availability` | Admin | Toggle food item availability |
| `POST` | `/api/orders` | Student | Place an order (validates items and calculates total) |
| `GET` | `/api/orders/my-orders` | Student | Get order history of authenticated student |
| `GET` | `/api/orders/{id}` | Authenticated | Get specific order details |
| `PUT` | `/api/orders/{id}/cancel` | Student | Cancel an order (only before `PREPARING`) |
| `GET` | `/api/admin/orders` | Admin | View all incoming orders (optional `?status=...`) |
| `PUT` | `/api/admin/orders/{id}/status` | Admin | Advance order status along valid lifecycle |
| `GET` | `/api/health` | Public | Healthcheck probe for Docker / Kubernetes |

---

## 🔄 CI/CD Pipeline (Jenkins + Docker)

Automated CI/CD is configured via [Jenkinsfile](Jenkinsfile) and [docker-compose.jenkins.yml](docker-compose.jenkins.yml) (`http://localhost:8081`), running Maven tests (`mvn clean test`), publishing JUnit reports, packaging the Spring Boot JAR, and building the backend Docker image (`smart-canteen-backend:jenkins`).
