# ABL 2 Documentation: Agile Project Management & Jira Implementation

**Project:** Smart Canteen Ordering System  
**Course:** Semester V – Software Engineering & Project Management (ABL 2)  
**Repository:** [https://github.com/SharadhiHN22/smart-canteen-ordering-system](https://github.com/SharadhiHN22/smart-canteen-ordering-system)  
**Jira Workspace:** [https://sharadhihn.atlassian.net](https://sharadhihn.atlassian.net) (Project Key: `SCRUM`)  

---

## 1. System & Technical Overview

The **Smart Canteen Ordering System** is a college counter-pickup canteen web application built to digitize menu browsing, cart management, order placement, pickup token tracking, admin fulfillment, and student complaint handling.

### Technology Stack

| Layer / Area | Technology Used |
| :--- | :--- |
| **Frontend** | HTML, CSS, JavaScript (`fetch()` REST API integration) |
| **Backend** | Java 17, Spring Boot 3.2.5 (`Controller → Service → Repository → Database`) |
| **Database** | PostgreSQL (Spring Data JPA / Hibernate) |
| **Authentication & Security** | JWT (`jjwt 0.12.5`), Spring Security, BCrypt password hashing |
| **Build Tool** | Maven |
| **Testing** | JUnit 5, Mockito, Spring Boot Test |
| **Version Control** | Git & GitHub |
| **CI/CD** | Jenkins (`Jenkinsfile`) |
| **Containerization & Orchestration** | Docker (`Dockerfile`, Docker Compose) & Kubernetes (`k8s/postgres/`) |

### Backend Layered Architecture

```text
Frontend (HTML / CSS / JS fetch)
        ↓  REST JSON + JWT Bearer Token
Controller Layer (AuthController, MenuItemController, OrderController,
                  AdminOrderController, ComplaintController, AdminComplaintController, HealthController)
        ↓
Service Layer (Business logic, server-side totals, token generation, state transitions, validation)
        ↓
Repository Layer (Spring Data JPA interfaces)
        ↓
PostgreSQL Database (users, menu_items, orders, order_items, complaints)
```

### Implemented Application Features

- Student registration (`student-register.html`) and student login (`student-login.html`)
- Separate Admin login (`admin-login.html`) and admin dashboard (`admin.html`)
- Menu browsing and searching (`menu.html`) + admin menu CRUD and availability management
- Shopping cart (`cart.html`) with per-student isolation, quantity updates, and live totals
- Server-validated online order placement and persistent order history (`orders.html`)
- Counter-pickup order tracking (`PLACED → ACCEPTED → PREPARING → READY → COMPLETED`)
- Unique pickup token generation linked to each order in PostgreSQL
- Admin order status workflow management
- Student complaint submission (`complaints.html`) with 7 categories and optional photo upload, plus admin complaint review and response

---

## 2. Section A – JIRA-Based Project Management

Jira (`https://sharadhihn.atlassian.net`, Project Key: `SCRUM`) is configured as a **Team-managed Scrum project** to plan and organize development across modular Epics, User Stories, Technical Tasks, Subtasks, and Sprints.

### Current Jira Structure Summary

| Artifact Type | Current Items in Jira (`SCRUM`) | Notes |
| :--- | :--- | :--- |
| **Project / Space** | `Smart Canteen Ordering System.` (`SCRUM`) | Team-managed Scrum template with Story Point Estimation enabled |
| **Epics (6)** | `SCRUM-5`, `SCRUM-6`, `SCRUM-7`, `SCRUM-8`, `SCRUM-9`, `SCRUM-10` | Cover all 6 functional/infrastructure work packages |
| **User Stories (3)** | `SCRUM-13`, `SCRUM-14`, `SCRUM-17` | `SCRUM-13` and `SCRUM-14` linked to `SCRUM-6` (Sprint 1); `SCRUM-17` linked to `SCRUM-7` (Backlog) |
| **Tasks (2) & Subtasks (2)** | Tasks: `SCRUM-11`, `SCRUM-12`; Subtasks: `SCRUM-15`, `SCRUM-16` | Linked to `SCRUM-5` / `SCRUM-11` for PostgreSQL & `/api/health` setup |
| **Sprints (3)** | `Sprint 1 – DB, Auth & Menu` (Active), `Sprint 2 – Menu, Cart & Orders` (Future), `Sprint 3 – Tokens, Tracking & Complaints` *(shown in Jira as `Sprint 3 - Tokens, Tracking &`)* (Future) | All tracked work items currently remain in `To Do` and `Unassigned`; no historical sprint velocity is fabricated |

### Jira Hierarchy & Workflow Statuses

- **Work Item Hierarchy:** `Epic (Level 1)` → `Story / Task (Level 0)` → `Subtask (Child)`
- **Backlog Organization:** Epics group module-level scope, while the Backlog holds unscheduled work (`SCRUM-11`, `SCRUM-17`) and planned Sprints organize incremental delivery.
- **Scrum Board Columns / Workflow Statuses:**

```text
To Do  →  In Progress  →  In Review  →  Done
```

> **Transparency Note:** Existing Jira work items remain in `To Do` and `Unassigned`. No completed sprint activity or artificial velocity charts were fabricated.

---

## 3. Section B – Work Breakdown Structure (WBS)

The Work Breakdown Structure decomposes the Smart Canteen Ordering System into six primary deliverables aligned 1-to-1 with the six Jira Epics (`SCRUM-5` through `SCRUM-10`).

```text
1.0 Smart Canteen Ordering System
├── 1.1 Database and Backend Foundation        [Jira Epic: SCRUM-5]
│   ├── SCRUM-11 (Task): Configure PostgreSQL DB & externalized env settings
│   │   ├── SCRUM-15 (Subtask): PostgreSQL JDBC driver & DataSource env properties
│   │   └── SCRUM-16 (Subtask): Verify /api/health & PostgreSQL connectivity
│   └── SCRUM-12 (Task): Design JPA entities, relationships & PostgreSQL schema
├── 1.2 Authentication                         [Jira Epic: SCRUM-6]
│   ├── SCRUM-13 (Story): Student Account Registration
│   └── SCRUM-14 (Story): Separate Student & Admin JWT Login
├── 1.3 Menu Management                        [Jira Epic: SCRUM-7]
│   └── SCRUM-17 (Story): Student Menu Browsing & Search
├── 1.4 Cart and Order Placement               [Jira Epic: SCRUM-8]
├── 1.5 Order Tracking and Pickup Tokens       [Jira Epic: SCRUM-9]
└── 1.6 Complaint Management                   [Jira Epic: SCRUM-10]
```

### WBS Work Package Descriptions

| WBS Code | Work Package | Jira Epic | Description of Scope |
| :--- | :--- | :--- | :--- |
| **1.1** | Database and Backend Foundation | `SCRUM-5` | Spring Boot 3.2.5 layered setup, PostgreSQL relational tables (`users`, `menu_items`, `orders`, `order_items`, `complaints`), externalized environment configuration, JPA entities, and `/api/health`. |
| **1.2** | Authentication | `SCRUM-6` | Student registration with BCrypt hashing, separate Student/Admin login pages, JWT token issuance/filtering (`JwtUtil`, `JwtAuthenticationFilter`), and role-based endpoint guards (`STUDENT`, `ADMIN`). |
| **1.3** | Menu Management | `SCRUM-7` | Student menu browsing, food descriptions, pricing, availability badges, live search filtering, and admin menu creation, editing, deletion, and availability toggling. |
| **1.4** | Cart and Order Placement | `SCRUM-8` | Per-student shopping cart state (`add`, `+`/`-` quantity, remove, subtotal/grand total) and transactional backend order creation with server-side price recalculation and `order_items` persistence. |
| **1.5** | Order Tracking and Pickup Tokens | `SCRUM-9` | Unique pickup token generation stored in PostgreSQL, 5-stage counter-pickup workflow (`PLACED → ACCEPTED → PREPARING → READY → COMPLETED`), pre-`PREPARING` student cancellation, and admin order fulfillment dashboard. |
| **1.6** | Complaint Management | `SCRUM-10` | Student complaint form across 7 canteen categories with optional validated photo upload, student complaint history, and admin complaint status updates (`PENDING → IN_PROGRESS → RESOLVED`) with written responses. |

---

## 4. Section C – User Stories (Existing Jira Stories)

At present, **three User Stories** exist in Jira (`SCRUM-13`, `SCRUM-14`, `SCRUM-17`). No additional Jira User Stories have been created beyond these three. Each story below documents the standard user story format and acceptance criteria matching the implemented system.

### 1. `SCRUM-13` — Student Account Registration
- **Parent Epic:** `SCRUM-6` (Authentication)
- **Sprint:** `Sprint 1 – DB, Auth & Menu`
- **Status:** `To Do`
- **Story Point Estimate (Proposed):** `3`

> **As a** student,  
> **I want** to register an account using my name, email, and password,  
> **so that** I can securely log in and order food from the canteen.

**Acceptance Criteria:**
1. Registration form (`student-register.html`) validates required inputs (`name`, valid `email`, `password`).
2. `POST /api/auth/register` rejects duplicate emails with a clear error response.
3. Passwords are hashed with BCrypt before saving to the PostgreSQL `users` table and are never returned in API responses.
4. Newly registered accounts default strictly to the `STUDENT` role (`ADMIN` self-registration is blocked).

---

### 2. `SCRUM-14` — Separate Student & Admin JWT Login
- **Parent Epic:** `SCRUM-6` (Authentication)
- **Sprint:** `Sprint 1 – DB, Auth & Menu`
- **Status:** `To Do`
- **Story Point Estimate (Proposed):** `5`

> **As a** student or canteen admin,  
> **I want** dedicated login pages authenticated via JWT,  
> **so that** I am routed to my role-specific dashboard and protected endpoints enforce authorization.

**Acceptance Criteria:**
1. `POST /api/auth/login` verifies credentials against BCrypt hashes and returns a signed JWT containing the user's role (`STUDENT` or `ADMIN`).
2. Separate login entry points (`student-login.html` and `admin-login.html`) validate the returned role before redirecting to `dashboard.html` or `admin.html`.
3. Invalid login credentials return HTTP `401 Unauthorized` with an understandable error message.
4. Admin endpoints (`/api/admin/**`, menu mutation endpoints) reject student tokens with HTTP `403 Forbidden`.

---

### 3. `SCRUM-17` — Student Menu Browsing & Search
- **Parent Epic:** `SCRUM-7` (Menu Management)
- **Sprint / Backlog:** Backlog
- **Status:** `To Do`
- **Story Point Estimate (Proposed):** `3`

> **As a** student,  
> **I want** to browse and search available canteen food items with descriptions and prices,  
> **so that** I can quickly decide what to order.

**Acceptance Criteria:**
1. `GET /api/menu` returns menu items including `name`, `description`, `price`, and `available` status from PostgreSQL.
2. `menu.html` displays responsive food cards and allows students to search/filter menu items dynamically.
3. Items marked unavailable (`available = false`) are clearly indicated and blocked from being added to the cart.

---

## 5. Section D – Story Mapping

Story Mapping arranges the end-to-end user journey horizontally across **6 core user activities**, with corresponding implemented features and current Jira backlog coverage vertically underneath.

```text
User Journey ──►  1. Register/Login  ──►  2. Browse Menu  ──►  3. Manage Cart  ──►  4. Place Order  ──►  5. Track Order & Token  ──►  6. Submit Complaint
Jira Epics:          SCRUM-6               SCRUM-7               SCRUM-8             SCRUM-8               SCRUM-9                    SCRUM-10
Jira Stories:        SCRUM-13              SCRUM-17              [Gap - Not in Jira] [Gap - Not in Jira]   [Gap - Not in Jira]        [Gap - Not in Jira]
                     SCRUM-14              (Admin CRUD: Gap)
```

### Detailed Story Map & Jira Coverage Matrix

| Activity | User Goal | Implemented System Features & Files | Related Jira Epic | Jira User Story Status |
| :--- | :--- | :--- | :--- | :--- |
| **1. Register / Login** | Authenticate securely as Student or Admin | `student-register.html`, `student-login.html`, `admin-login.html`, `AuthController.java`, JWT + BCrypt | `SCRUM-6` | **Covered:** `SCRUM-13`, `SCRUM-14` |
| **2. Browse Menu** | View & search available food items *(and Admin menu management)* | `menu.html`, `admin.html`, `MenuItemController.java` (`GET/POST/PUT/DELETE /api/menu`) | `SCRUM-7` | **Partial:** `SCRUM-17` exists (linked to `SCRUM-7`). **Gap:** No Jira story yet for Admin Menu Management |
| **3. Manage Cart** | Add items, update `+`/`-` quantity, remove items, view live total | `cart.html`, `js/` cart logic with per-user `localStorage` isolation | `SCRUM-8` | **Gap (Implemented Only):** Feature implemented in frontend, **no Jira story created yet** |
| **4. Place Order** | Validate cart server-side, compute total, persist order | `cart.html` checkout, `OrderController.java` (`POST /api/orders`), `orders` & `order_items` tables | `SCRUM-8` | **Gap (Implemented Only):** Feature implemented in backend/frontend, **no Jira story created yet** |
| **5. Track Order & Pickup Token** | View unique token, track 5 pickup stages, cancel before `PREPARING`, admin status updates | `orders.html`, `admin.html`, `OrderController.java`, `AdminOrderController.java` | `SCRUM-9` | **Gap (Implemented Only):** Token generation, tracking, cancellation, and admin updates implemented, **no Jira stories created yet** |
| **6. Submit Complaint** | Submit categorized complaint + optional photo, view status & admin response | `complaints.html`, `admin.html`, `ComplaintController.java`, `AdminComplaintController.java` | `SCRUM-10` | **Gap (Implemented Only):** Student submission & admin resolution (`PENDING → IN_PROGRESS → RESOLVED`) implemented, **no Jira story created yet** |

---

## 6. Section E – Planning Poker (Proposed Fibonacci Estimates)

The table below provides **proposed initial estimates** using the modified Fibonacci sequence (**`1, 2, 3, 5, 8, 13`**) for existing Jira items and major WBS work packages.

> **Important Disclaimer:** These values are **proposed team estimates only — NOT a completed four-member Planning Poker voting session**. No formal team voting session has been conducted yet. In Jira, `SCRUM-12` (`5`), `SCRUM-13` (`3`), `SCRUM-14` (`5`), and `SCRUM-17` (`3`) currently hold these proposed values, while `SCRUM-11` (proposed `2`) remains blank (`-`) in Jira for manual entry/team confirmation. All **four team members** should review and agree on the final estimates together.

| Item / WBS ID | Title / Scope | Jira Key | Proposed Team Estimate (Fibonacci) | Why This Estimate Was Assigned |
| :--- | :--- | :--- | :---: | :--- |
| **WBS 1.1** | Configure PostgreSQL DB & externalized env settings | `SCRUM-11` *(Task — currently blank `-` in Jira)* | **2** | Low complexity configuration work: setting up the PostgreSQL JDBC driver, externalizing `DB_HOST`/`DB_PORT`/`DB_NAME`/`DB_USERNAME`/`DB_PASSWORD` via environment variables, and verifying `/api/health`. |
| **WBS 1.2** | Design JPA entities & PostgreSQL schema | `SCRUM-12` *(Task)* | **5** | Medium-high relational design effort: defining five connected JPA entities (`users`, `menu_items`, `orders`, `order_items`, `complaints`), foreign-key relationships, repositories, and PostgreSQL schema compatibility. |
| **WBS 2.1** | Student Account Registration | `SCRUM-13` *(Story)* | **3** | Moderate scope: implementing input validation, duplicate-email rejection, BCrypt password hashing, default `STUDENT` role assignment, and `student-register.html` integration. |
| **WBS 2.2** | Separate Student & Admin JWT Login | `SCRUM-14` *(Story)* | **5** | Higher security complexity: building JWT issuance/validation (`JwtUtil`, `JwtAuthenticationFilter`), Spring Security role-based route protection (`STUDENT` vs `ADMIN`), and separate `student-login.html` / `admin-login.html` flows. |
| **WBS 3.1** | Student Menu Browsing & Search | `SCRUM-17` *(Story)* | **3** | Moderate full-stack feature: exposing `GET /api/menu`, rendering responsive menu cards (`menu.html`), enforcing unavailable-item restrictions, and adding live search filtering. |
| **WBS 3.2** | Admin Menu Management *(planned story)* | Under `SCRUM-7` | **5** | Admin-only CRUD endpoints plus availability toggle UI and input validation. |
| **WBS 4.0** | Shopping Cart & Server-Validated Order Placement *(planned stories)* | Under `SCRUM-8` | **8** | Cart state isolation, quantity sync, server-side price recalculation, and transactional order persistence. |
| **WBS 5.0** | Pickup Tokens, 5-Stage Tracking, Cancellation & Admin Status *(planned stories)* | Under `SCRUM-9` | **8** | Concurrency-safe unique token generation, state-machine validation, cancellation guard before `PREPARING`, and admin dashboard. |
| **WBS 6.0** | Student & Admin Complaint Management *(planned story)* | Under `SCRUM-10` | **5** | 7-category form, validated optional photo upload, student ownership filtering, and admin response workflow. |

### How the Four Team Members Should Agree on Final Estimates

1. **Read Each Story Together:** One team member reads the user story and its acceptance criteria aloud so all four members share the same understanding of backend, frontend, database, and testing effort.
2. **Private Fibonacci Selection:** Each of the four team members independently picks a Fibonacci number (`1, 2, 3, 5, 8, 13`) representing relative effort and complexity—without seeing each other's pick first—and reveals all four numbers simultaneously.
3. **Discuss Outliers:** If estimates differ (for example, one member votes `3` and another votes `8`), the highest and lowest voters briefly explain why (e.g., JWT security edge cases, validation, or UI testing effort).
4. **Re-Vote to Reach Consensus:** Repeat voting once or twice until all four members agree on a single Fibonacci value, then enter that agreed value into the **`Story point estimate`** field in Jira.

---

## 7. Section F – Software Development Life Cycle (SDLC)

The Smart Canteen Ordering System follows an iterative Agile SDLC aligned with standard Software Engineering phases:

### 1. Requirement Analysis
- Identified functional needs for two user roles (**Student** and **Admin**): student registration/login, menu browsing and search, cart management, online order placement, counter-pickup order tracking with unique pickup tokens, pre-`PREPARING` cancellation, and complaint submission/resolution.
- Defined non-functional requirements: BCrypt password hashing, JWT role-based access control, externalized database credentials, and cloud/container readiness.

### 2. System Design
- Designed a clean monolithic **Layered Architecture** in Spring Boot (`Controller → Service → Repository → Database`) with separated static frontend assets (`HTML/CSS/JS`) and a **PostgreSQL** relational database (`users`, `menu_items`, `orders`, `order_items`, `complaints`).
- Designed strict order workflow transitions (`PLACED → ACCEPTED → PREPARING → READY → COMPLETED`) and complaint status transitions (`PENDING → IN_PROGRESS → RESOLVED`).

### 3. Implementation
- **Backend:** Implemented in **Java 17** and **Spring Boot 3.2.5** using Maven (`pom.xml`), Spring Security + JWT (`jjwt 0.12.5`), BCrypt, and Spring Data JPA across 7 REST controllers (`AuthController`, `MenuItemController`, `OrderController`, `AdminOrderController`, `ComplaintController`, `AdminComplaintController`, `HealthController`).
- **Frontend:** Built responsive pages (`index.html`, `student-login.html`, `student-register.html`, `admin-login.html`, `dashboard.html`, `menu.html`, `cart.html`, `orders.html`, `complaints.html`, `admin.html`) communicating with the backend via JavaScript `fetch()`.

### 4. Testing
- Built automated unit and integration tests using **JUnit 5**, **Mockito**, and **Spring Boot Test** (`backend/src/test/java/com/canteen/`):
  - `ApiIntegrationTest` (1 test)
  - `AuthServiceTest` (6 tests)
  - `ComplaintServiceTest` (7 tests)
  - `MenuItemServiceTest` (5 tests)
  - `OrderServiceTest` (9 tests)
- Saved Maven Surefire test reports (`backend/target/surefire-reports/*.xml`) record **28 tests passed, 0 failures, 0 errors, 0 skipped**.

### 5. Deployment
- **Version Control:** Tracked on GitHub (`main` and `develop` branches).
- **CI/CD:** Configured a Declarative `Jenkinsfile` running Maven tests, JUnit XML reporting, packaging, and Docker image builds.
- **Containerization & Orchestration:** Packaged the backend with `backend/Dockerfile` + PostgreSQL via `docker-compose.yml`, and deployed to Docker Desktop Kubernetes using manifests in `k8s/postgres/` (`ConfigMap`, `Secret`, `PersistentVolumeClaim`, `Deployment`, `ClusterIP` & `NodePort` services).

### 6. Maintenance
- Ongoing bug fixes (e.g., resolving JPA lazy-loading on order items via DTO mapping, separating student/admin login flows, fixing cart state synchronization, and UI polish).
- Planned future improvements: completing the remaining Jira user stories under `SCRUM-7` through `SCRUM-10`, conducting the team Planning Poker session, assigning tasks across the four team members, and completing remaining sprint tracking.

---

## 8. Jira Screenshots Evidence & Remaining Team Actions

Five verified screenshots from the live Jira workspace (`https://sharadhihn.atlassian.net/jira/software/projects/SCRUM/boards/1`) have been saved in **`ABL2_Screenshots/`**:

| # | Saved File (`ABL2_Screenshots/`) | Jira View | What Is Visible |
| :-: | :--- | :--- | :--- |
| 1 | `01_jira_dashboard.png` | `Summary` | Project overview (`13 Total` work items, `13 created`, `0 completed`) |
| 2 | `02_backlog_epics_stories.png` | `Backlog` (`?epics=visible`) | **Epic panel** expanded with `Sprint 1` (`SCRUM-12`, `SCRUM-13`, `SCRUM-14` + Story Points `5`, `3`, `5`) and `Sprint 2` (also serves as Story Map view) |
| 3 | `03_wbs_epic_hierarchy.png` | `Timeline` | All six Epics (`SCRUM-5`–`SCRUM-10`) aligned with `Sprint 1` |
| 4 | `04_sprint_board.png` | `Board` | Active `Sprint 1 – DB, Auth & Menu` with workflow columns (`To Do 3`, `In Progress 0`, `In Review 0`, `Done 0`) |
| 5 | `06_scrum17_story_details.png` | `SCRUM-17` Issue View | `SCRUM-17` linked to Parent `SCRUM-7`, Acceptance Criteria, `To Do`, and proposed Story Point estimate `3` |

### Remaining Manual Actions for the Four-Member Team

1. **Enter `SCRUM-11` Estimate & Conduct Team Planning Poker:** Manually set `SCRUM-11`'s `Story point estimate` to `2` in Jira (if keeping proposed defaults), then hold a short Planning Poker voting session with all four team members to review and finalize the proposed estimates on `SCRUM-11` (`2`), `SCRUM-12` (`5`), `SCRUM-13` (`3`), `SCRUM-14` (`5`), and `SCRUM-17` (`3`).
2. **Add Team Members & Assign Owners:** Invite the other three team members under Jira **Space Settings → Access** and assign work items after team agreement.
3. *(Optional for fuller backlog & screenshot coverage)* Add user stories under `SCRUM-7` (Admin Menu), `SCRUM-8` (Cart & Order Placement), `SCRUM-9` (Tracking/Tokens & Admin Orders), and `SCRUM-10` (Complaints), and capture an extra screenshot if you want a separate Planning Poker / Backlog view showing `SCRUM-17` and `SCRUM-11` estimates after team consensus.
