# Task Log
## E-Commerce Project: JSP → Spring Boot 3 REST API + React 19 + PostgreSQL 17

This file records every major task performed across all sessions, with descriptions, estimated durations, and estimated API token usage.

> **Note on token estimates:** Token counts are approximate. Input tokens include the full conversation context (compresses over time); output tokens are the generated content. Counts reflect the work in each task block, not cumulative session totals.

---

## Session 1 — JSP to REST API + React Migration

### Task 1.1 — Project Analysis & Migration Planning

**Description:** Read and analyzed the original JSP/Servlet project structure. Identified all 18 controllers, 5 DAO classes, 5 entity classes, and 16 JSP views. Designed the target architecture: Spring Boot REST API + React 19 + Vite. Documented the migration plan including URL mapping table, phase breakdown, and file inventory.

**Duration:** ~30 min
**Input tokens:** ~8,000
**Output tokens:** ~3,500
**Outcome:** Migration plan approved; plan file saved at `.claude/plans/shiny-floating-deer.md`

---

### Task 1.2 — Environment Setup (Java 17 + Maven)

**Description:** Java and Maven were not installed. Installed Eclipse Temurin JDK 17 via `winget`. Manually downloaded Apache Maven 3.9.12 from `dlcdn.apache.org` and extracted to `C:\Users\jayac\tools\`. Created `start-backend.ps1` helper script that sets `JAVA_HOME` and `PATH` before running `mvn spring-boot:run`.

**Duration:** ~20 min
**Input tokens:** ~5,000
**Output tokens:** ~800
**Outcome:** Java 17 + Maven available; Spring Boot can be launched via script

---

### Task 1.3 — pom.xml Refactor (WAR → JAR, Remove JSP)

**Description:** Changed `<packaging>` from `war` to `jar`. Removed `tomcat-embed-jasper`, `jakarta.servlet.jsp.jstl-api`, and `jakarta.servlet.jsp.jstl` dependencies. Verified the project still compiles after removal.

**Duration:** ~10 min
**Input tokens:** ~4,000
**Output tokens:** ~400
**Outcome:** Project builds as executable JAR with no JSP engine

---

### Task 1.4 — Backend: LoginInterceptor + WebConfig (CORS)

**Description:** Rewrote `LoginInterceptor.java` to return HTTP 401 + JSON `{"error":"Unauthorized"}` instead of `redirect:/login`. Rewrote `WebConfig.java` to register CORS (allowing `http://localhost:5173` with credentials) and register the interceptor on protected paths only (`/api/orders/**`, `/api/products/seller/**`, `/api/profile`, `/api/cart/**`). Removed JSP view resolver from `application.properties`.

**Duration:** ~20 min
**Input tokens:** ~6,000
**Output tokens:** ~1,200
**Outcome:** Single centralized auth guard; CORS headers present on all `/api/**` responses

---

### Task 1.5 — AuthController (login, logout, register, /me)

**Description:** Created `src/main/java/com/ecommerce/control/api/AuthController.java`. Implemented 4 endpoints: `POST /api/auth/login` (validates credentials, sets session, returns account JSON without password), `POST /api/auth/logout` (invalidates session, clears remember-me cookies), `POST /api/auth/register` (creates account with optional profile image), `GET /api/auth/me` (returns current session or 401). Added `safeAccount()` helper to strip password before returning.

**Duration:** ~25 min
**Input tokens:** ~7,000
**Output tokens:** ~1,800
**Outcome:** All auth endpoints functional; session cookies working

---

### Task 1.6 — ProductController (listing, detail, search, CRUD)

**Description:** Created `src/main/java/com/ecommerce/control/api/ProductController.java`. Implemented 6 endpoints: paginated listing with optional keyword/category filter, single product detail, seller's product list, add product (multipart), edit product, soft-delete product.

**Duration:** ~30 min
**Input tokens:** ~8,000
**Output tokens:** ~2,200
**Outcome:** All product endpoints functional including image upload

---

### Task 1.7 — CartController (session-based cart)

**Description:** Created `src/main/java/com/ecommerce/control/api/CartController.java`. Implemented 3 endpoints: `GET /api/cart`, `POST /api/cart` (add item, increment if exists), `DELETE /api/cart/{productId}`. Cart is stored as an `Order` in `HttpSession` matching the original design. Each write recalculates total and stores back to session.

**Duration:** ~20 min
**Input tokens:** ~6,500
**Output tokens:** ~1,400
**Outcome:** Cart persists in session; add/remove/view all work

---

### Task 1.8 — OrderController (checkout, history, seller view)

**Description:** Created `src/main/java/com/ecommerce/control/api/OrderController.java`. Implemented 4 endpoints: `POST /api/orders` (checkout — reads billing params, creates order + line items, clears session cart), `GET /api/orders` (customer order history), `GET /api/orders/{id}` (order line items), `GET /api/orders/seller` (all line items for seller's products).

**Duration:** ~25 min
**Input tokens:** ~7,000
**Output tokens:** ~1,600
**Outcome:** Full order lifecycle working end-to-end

---

### Task 1.9 — ProfileController (view + update)

**Description:** Created `src/main/java/com/ecommerce/control/api/ProfileController.java`. Implemented `GET /api/profile` and `PUT /api/profile`. The PUT handler refreshes the session with the updated account object from DB so that `Header.jsx` shows current data without requiring logout.

**Duration:** ~15 min
**Input tokens:** ~5,500
**Output tokens:** ~800
**Outcome:** Profile view and edit working; session refresh implemented

---

### Task 1.10 — React 19 + Vite Frontend Scaffold

**Description:** Created the `frontend/` directory with Vite React template. Installed `react-router-dom` and `axios`. Set up `vite.config.js` proxy (`/api` → `http://localhost:8080`). Copied static assets from `src/main/webapp/static/` to `frontend/public/static/`. Created the Axios instance (`services/api.js`) with `withCredentials: true` and `baseURL: '/api'`.

**Duration:** ~20 min
**Input tokens:** ~5,000
**Output tokens:** ~900
**Outcome:** Vite dev server running on :5173 proxying to :8080

---

### Task 1.11 — AuthContext + CartContext

**Description:** Created `frontend/src/context/AuthContext.jsx` — calls `GET /api/auth/me` on startup to restore session, exposes `account`, `login()`, `logout()`, `isLoggedIn`, `isSeller`, `isAdmin`. Created `frontend/src/context/CartContext.jsx` — mirrors server session cart in React state, exposes `fetchCart()`, `addToCart()`, `removeFromCart()`, `cartProducts`, `totalPrice`. The `loading` flag in AuthContext prevents `ProtectedRoute` from redirecting before session check completes.

**Duration:** ~30 min
**Input tokens:** ~6,000
**Output tokens:** ~1,600
**Outcome:** Global auth and cart state accessible across all components

---

### Task 1.12 — Shared Components (Header, Footer, ProductCard, ProtectedRoute)

**Description:** Created 4 shared components. `Header.jsx`: logo, search bar, cart icon with badge, auth dropdown (avatar, profile link, logout), conditional seller nav links. `Footer.jsx`: static footer. `ProductCard.jsx`: reusable card with Base64 image, name, price, Add to Cart button. `ProtectedRoute.jsx`: redirects unauthenticated users to `/login`; redirects non-sellers away from seller routes; waits for session check before deciding.

**Duration:** ~35 min
**Input tokens:** ~7,500
**Output tokens:** ~2,400
**Outcome:** Reusable components working; auth-gated navigation visible only when logged in

---

### Task 1.13 — 16 Page Components

**Description:** Created all 16 route components in `frontend/src/pages/`. Each page calls its service layer, handles loading/error states, and renders the appropriate UI. Key pages: `ShopPage` (paginated grid + category sidebar + search), `ProductDetailPage` (quantity selector + add to cart), `CartPage` (editable cart table), `CheckoutPage` (billing form + cart summary), `ProductManagementPage` (seller CRUD with add modal), `OrderManagementPage` (seller order line items view).

**Duration:** ~90 min
**Input tokens:** ~18,000
**Output tokens:** ~12,000
**Outcome:** All 16 routes working end-to-end with full CRUD

---

### Task 1.14 — App.jsx Routing Setup

**Description:** Configured React Router v7 routes in `App.jsx`. Nested all routes inside `BrowserRouter → AuthProvider → CartProvider`. Applied `ProtectedRoute` to auth-required routes and `ProtectedRoute requireSeller` to seller routes.

**Duration:** ~15 min
**Input tokens:** ~5,000
**Output tokens:** ~600
**Outcome:** Client-side routing working; all 16 routes accessible

---

### Task 1.15 — Initial End-to-End Testing (MySQL)

**Description:** Started MySQL (via `mysqld.exe`), started Spring Boot, started Vite dev server. Tested all key flows: browse shop, product detail, login, add to cart, checkout, order history, profile edit, seller product management. Fixed several bugs discovered during testing (NPE on empty cart, `cartProducts` null check, missing session refresh after profile update).

**Duration:** ~25 min
**Input tokens:** ~9,000
**Output tokens:** ~1,200
**Outcome:** Full application working on MySQL; all flows verified

---

## Session 2 — PostgreSQL Migration

### Task 2.1 — PostgreSQL Setup (Portable Binaries)

**Description:** EDB winget installation of PostgreSQL 17 was incomplete — `lib/` directory missing, `dict_snowball.dll` absent, `initdb` failed. Downloaded portable EDB PostgreSQL 17.8 zip archive (~334 MB) from enterprisedb.com. Extracted to `C:\Users\jayac\pg17\pgsql\`. Discovered PostgreSQL was already running on port 5432 (PID 25004) as a system service — connected using `postgres/postgres` credentials.

**Duration:** ~40 min
**Input tokens:** ~12,000
**Output tokens:** ~2,000
**Outcome:** PostgreSQL 17 accessible at `localhost:5432`; `ecommerce` database created

---

### Task 2.2 — PostgreSQL Schema Design

**Description:** Designed and created `C:\Users\jayac\pg-schema.sql` with all 5 tables. Key decisions: `SERIAL PRIMARY KEY` for all tables, `BYTEA` for image columns, `BOOLEAN DEFAULT false` for soft-delete, `"order"` double-quoted as it is a reserved word. Added `order_detail_id SERIAL PRIMARY KEY` to `order_detail` (original MySQL table lacked a PK) so Java column indices 3/4/5 map correctly to `fk_product_id`/`product_quantity`/`product_price`.

**Duration:** ~20 min
**Input tokens:** ~8,000
**Output tokens:** ~1,000
**Outcome:** Schema created; all 5 tables present in `ecommerce` database

---

### Task 2.3 — Data Migration Script (gen-migration-sql.ps1)

**Description:** Created `C:\Users\jayac\gen-migration-sql.ps1` which queries MySQL `jsp-servlet-ecommerce-website` database (tables: category, account, product, order, order_detail; excludes binary columns) and generates `migrate.sql` with PostgreSQL-compatible INSERT statements. Script handles: single-quote escaping, boolean conversion (0/1 → false/true), `"order"` quoting, `SET session_replication_role = replica` for FK bypass, and `setval()` calls to reset all SERIAL sequences.

**Duration:** ~35 min
**Input tokens:** ~10,000
**Output tokens:** ~2,800
**Outcome:** `migrate.sql` generated; 3 categories, 9 accounts, 23 products, 7 orders, 8 order_detail rows imported

---

### Task 2.4 — Image Migration (migrate-images.ps1)

**Description:** Created `C:\Users\jayac\migrate-images.ps1` which exports product and account images from MySQL using `HEX(column_name)` and imports them into PostgreSQL as `decode('hexstring', 'hex')` BYTEA via per-row temp SQL files. This approach avoids pipe size limits and escaping issues with large binary data.

**Duration:** ~25 min
**Input tokens:** ~7,000
**Output tokens:** ~1,200
**Outcome:** 24 product images + 3 account images migrated; all Base64 images visible in React frontend

---

### Task 2.5 — DAO Changes for PostgreSQL Compatibility

**Description:** Updated 3 DAO files to work with PostgreSQL:
- `AccountDao.java`: Changed INSERT to use `RETURNING account_id` instead of `RETURN_GENERATED_KEYS`; updated BLOB handling to `BYTEA`
- `ProductDao.java`: Updated INSERT to use `RETURNING product_id`; adjusted pagination query
- `OrderDao.java`: Double-quoted `"order"` table in all queries; changed INSERT to `RETURNING order_id`; verified column index mapping for `order_detail`

**Duration:** ~30 min
**Input tokens:** ~9,000
**Output tokens:** ~1,800
**Outcome:** All DAOs functional against PostgreSQL; no data loss

---

### Task 2.6 — pom.xml + application.properties Switch

**Description:** Replaced `com.mysql:mysql-connector-j` with `org.postgresql:postgresql` in `pom.xml`. Updated `application.properties` datasource URL to `jdbc:postgresql://localhost:5432/ecommerce`, username to `postgres`, password to `postgres`, driver class to `org.postgresql.Driver`.

**Duration:** ~10 min
**Input tokens:** ~5,000
**Output tokens:** ~400
**Outcome:** Spring Boot connects to PostgreSQL on startup

---

### Task 2.7 — PostgreSQL End-to-End Testing

**Description:** Killed old Java/Vite processes. Restarted Spring Boot (Maven) and Vite dev server. Ran `final-test.ps1` against all API endpoints. Fixed `cartProducts` NPE (null check added to `CartController`). Fixed SERIAL sequence drift using `fix-seq.sql`. Verified all flows: products with images, login, add to cart, cart view, order history, seller products.

**Duration:** ~30 min
**Input tokens:** ~11,000
**Output tokens:** ~1,500
**Outcome:** All 7 API test cases passing; application fully functional on PostgreSQL

---

## Session 3 — Documentation Update

### Task 3.1 — PROJECT.md Full Rewrite

**Description:** Completely rewrote `PROJECT.md` to reflect the final state of the project. Updated tech stack (PostgreSQL 17, React 19.2.0, Vite 7.3.1, React Router 7.13.1, Axios 1.13.5). Replaced all MySQL references with PostgreSQL. Updated architecture diagram, project structure tree, database schema section (BYTEA, SERIAL, BOOLEAN, "order" quoting), startup instructions, API endpoint table, and troubleshooting section. Added PostgreSQL connection details and psql commands.

**Duration:** ~25 min
**Input tokens:** ~10,000
**Output tokens:** ~4,500
**Outcome:** PROJECT.md accurate and up to date

---

### Task 3.2 — MIGRATION.md Phase 3 Addition

**Description:** Updated `MIGRATION.md` with Phase 3 content: updated title to include PostgreSQL 17, added Phase 3 ToC entries, added goal row 10 to goals table, updated architecture diagram (MySQL → PostgreSQL), updated pom.xml section with PostgreSQL driver, updated `application.properties` section with PostgreSQL config, updated File Inventory section with Phase 3 DAO changes, added Problems 8–14 covering all PostgreSQL migration issues, wrote full Phase 3 section (11.1–11.6) covering motivation, driver change, application.properties update, DAO changes, schema differences table, and complete data migration process.

**Duration:** ~30 min
**Input tokens:** ~12,000
**Output tokens:** ~5,000
**Outcome:** MIGRATION.md fully documents the entire 3-phase migration

---

### Task 3.3 — TASK_LOG.md Creation

**Description:** Created this file. Organized all tasks chronologically across 3 sessions with descriptions, duration estimates, and API token estimates.

**Duration:** ~15 min
**Input tokens:** ~8,000
**Output tokens:** ~3,000
**Outcome:** Complete task history documented

---

## Summary

| Session | Tasks | Est. Total Duration |
|---|---|---|
| Session 1 — JSP → REST + React | 15 tasks | ~430 min (~7 hrs) |
| Session 2 — PostgreSQL Migration | 7 tasks | ~190 min (~3 hrs) |
| Session 3 — Documentation | 3 tasks | ~70 min (~1 hr) |
| **Total** | **25 tasks** | **~690 min (~11.5 hrs)** |

| Metric | Estimate |
|---|---|
| Total input tokens (all sessions) | ~200,000 |
| Total output tokens (all sessions) | ~55,000 |
| Files created | 40+ (5 REST controllers, 16 React pages, 4 components, 5 services/contexts, config files, migration scripts, docs) |
| Files modified | 8 (pom.xml, application.properties, 3 DAO files, WebConfig.java, LoginInterceptor.java, PROJECT.md, MIGRATION.md) |

---

*Log created: February 2026*
*Project: jsp-servlet-ecommerce-website-master*
