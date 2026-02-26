# E-Commerce Website — Project Documentation

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Goals](#2-goals)
3. [Tech Stack](#3-tech-stack)
4. [Project Structure](#4-project-structure)
5. [Prerequisites](#5-prerequisites)
6. [Environment Setup](#6-environment-setup)
7. [Running the Application](#7-running-the-application)
8. [Architecture](#8-architecture)
9. [Backend — REST API Reference](#9-backend--rest-api-reference)
10. [Frontend — Pages & Routes](#10-frontend--pages--routes)
11. [Authentication & Authorization](#11-authentication--authorization)
12. [Database](#12-database)
13. [Migration Summary](#13-migration-summary)
14. [Known Issues & Troubleshooting](#14-known-issues--troubleshooting)

---

## 1. Project Overview

A full-stack e-commerce web application migrated in two phases:

- **Phase 1** — JSP/Servlet bridge-pattern controllers replaced with Spring Boot 3 REST API (`@RestController` + JSON)
- **Phase 2** — All JSP views replaced with a React 19 + Vite single-page application
- **Phase 3** — Database migrated from MySQL 8.4 to PostgreSQL 17, all DAOs updated for JDBC differences

Users can browse products, add them to a cart, place orders, and manage their profile. Sellers can list and manage products and view incoming orders.

---

## 2. Goals

| Goal | Status |
|---|---|
| Migrate backend from JSP controllers to Spring Boot 3 REST API | Done |
| Replace all JSP views with React 19 + Vite frontend | Done |
| Preserve existing session-based authentication | Done |
| Centralize auth guard with a Spring `HandlerInterceptor` | Done |
| Reuse existing Bootstrap CSS and static assets | Done |
| Support seller role: product management, order management | Done |
| Support customer role: cart, checkout, order history | Done |
| Migrate database from MySQL to PostgreSQL 17 | Done |

---

## 3. Tech Stack

### Backend
| Technology | Version | Purpose |
|---|---|---|
| Java | 17 (Eclipse Temurin) | Language |
| Spring Boot | 3.2.0 | Framework |
| Spring MVC | (included) | REST controllers |
| PostgreSQL JDBC Driver | 42.x | JDBC driver |
| Maven | 3.9.12 | Build tool |

### Frontend
| Technology | Version | Purpose |
|---|---|---|
| React | 19.2.0 | UI library |
| Vite | 7.3.1 | Dev server & bundler |
| React Router | v7.13.1 | Client-side routing |
| Axios | 1.13.5 | HTTP client |
| Bootstrap | 4 | CSS framework |

### Database
| Technology | Version | Notes |
|---|---|---|
| PostgreSQL | 17.8 | Primary database |
| MySQL | 8.4 (legacy) | Original database — data migrated out |

---

## 4. Project Structure

```
react-vite-spring-boot/
└── jsp-servlet-ecommerce-website-master/
    ├── src/
    │   └── main/
    │       ├── java/com/ecommerce/
    │       │   ├── config/
    │       │   │   ├── WebConfig.java          # CORS + interceptor registration
    │       │   │   └── LoginInterceptor.java   # Centralized auth guard (returns 401)
    │       │   ├── control/api/                # REST controllers
    │       │   │   ├── AuthController.java     # /api/auth/**
    │       │   │   ├── ProductController.java  # /api/products/**
    │       │   │   ├── CartController.java     # /api/cart/**
    │       │   │   ├── OrderController.java    # /api/orders/**
    │       │   │   └── ProfileController.java  # /api/profile
    │       │   ├── dao/                        # JDBC data access (updated for PostgreSQL)
    │       │   │   ├── AccountDao.java
    │       │   │   ├── ProductDao.java
    │       │   │   ├── OrderDao.java
    │       │   │   └── CategoryDao.java
    │       │   ├── entity/                     # POJOs: Account, Product, Order, CartProduct
    │       │   └── EcommerceApplication.java
    │       └── resources/
    │           └── application.properties
    │
    ├── frontend/
    │   ├── public/
    │   │   └── static/                         # Bootstrap CSS, JS, fonts, images
    │   ├── src/
    │   │   ├── components/
    │   │   │   ├── Header.jsx
    │   │   │   ├── Footer.jsx
    │   │   │   ├── ProductCard.jsx
    │   │   │   └── ProtectedRoute.jsx
    │   │   ├── context/
    │   │   │   ├── AuthContext.jsx             # Global auth state
    │   │   │   └── CartContext.jsx             # Global cart state
    │   │   ├── pages/                          # One component per route
    │   │   ├── services/                       # Axios API calls
    │   │   │   ├── api.js
    │   │   │   ├── authService.js
    │   │   │   ├── productService.js
    │   │   │   ├── cartService.js
    │   │   │   └── orderService.js
    │   │   ├── App.jsx                         # Router + providers
    │   │   └── main.jsx                        # Entry point
    │   ├── index.html
    │   ├── vite.config.js                      # Proxy /api → :8080
    │   └── package.json
    │
    ├── Dump20210903.sql                        # Original MySQL dump (archived)
    ├── PROJECT.md                              # This file
    ├── MIGRATION.md                            # Full migration documentation
    └── TASK_LOG.md                             # Task history with token estimates
```

---

## 5. Prerequisites

| Requirement | Version | Location |
|---|---|---|
| Java (Eclipse Temurin) | 17.0.18 | `C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot` |
| Apache Maven | 3.9.12 | `C:\Users\jayac\tools\apache-maven-3.9.12` |
| Node.js | 18+ | System PATH |
| PostgreSQL | 17.8 | Running on `localhost:5432` (EDB installation) |

> **Note:** Java and Maven are NOT on the system PATH. The helper scripts set them automatically.

---

## 6. Environment Setup

### 6.1 PostgreSQL

PostgreSQL 17 was installed via `winget install PostgreSQL.PostgreSQL.17` and is configured to start with Windows. No manual startup needed.

Connection details:
```
Host:     localhost
Port:     5432
Database: ecommerce
Username: postgres
Password: postgres
```

If PostgreSQL is not running:
```powershell
# Check if it's running
Get-Process postgres

# Start manually using portable binaries (if service not available)
& 'C:\Users\jayac\pg17\pgsql\bin\pg_ctl.exe' -D 'C:\Users\jayac\pgdata' -l 'C:\Users\jayac\pgdata\postgresql.log' start
```

### 6.2 application.properties

Current configuration:
```properties
spring.application.name=ecommerce

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# File upload
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# Server
server.port=8080
```

### 6.3 CORS Configuration

Configured in `WebConfig.java`. The allowed origin is `http://localhost:5173` (Vite dev server). If Vite starts on a different port, update this:

```java
registry.addMapping("/api/**")
    .allowedOrigins("http://localhost:5173")
    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
    .allowedHeaders("*")
    .allowCredentials(true);
```

---

## 7. Running the Application

### Step 1 — Start Spring Boot Backend

```powershell
# Using helper script (recommended)
powershell -ExecutionPolicy Bypass -File C:\Users\jayac\start-backend.ps1

# Or manually
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot'
$env:PATH = "C:\Users\jayac\tools\apache-maven-3.9.12\bin;$env:JAVA_HOME\bin;$env:PATH"
cd 'C:\Users\jayac\Downloads\react-vite-spring-boot\jsp-servlet-ecommerce-website-master'
mvn spring-boot:run
```

Backend runs at: **http://localhost:8080**

### Step 2 — Start React Frontend

```powershell
# Using helper script (recommended)
powershell -ExecutionPolicy Bypass -File C:\Users\jayac\start-frontend.ps1

# Or manually
cd 'C:\Users\jayac\Downloads\react-vite-spring-boot\jsp-servlet-ecommerce-website-master\frontend'
npm run dev
```

Frontend runs at: **http://localhost:5173**

### Step 3 — Open in Browser

```
http://localhost:5173
```

> All `/api/...` requests from the browser are proxied by Vite to `http://localhost:8080` automatically. No CORS configuration needed in the browser.

---

## 8. Architecture

### Request Flow (Dev Mode)

```
Browser (localhost:5173)
        │
        │  /api/products   (proxied by Vite)
        ▼
Vite Dev Server (:5173)
        │
        │  forwards /api/** to :8080
        ▼
Spring Boot (:8080)
        │
        │  JDBC (PostgreSQL driver)
        ▼
PostgreSQL (:5432)
```

### Auth Flow

```
POST /api/auth/login
        │
        ▼
AuthController validates credentials (AccountDao → DB)
        │
        ▼
Sets HttpSession attribute "account"
        │
Session cookie (JSESSIONID) sent to browser
        │
All subsequent /api calls include cookie (withCredentials: true)
        │
LoginInterceptor checks session on protected routes
        │  ├─ account present → continue
        │  └─ account absent  → HTTP 401 + {"error":"Unauthorized"}
```

### State Management (Frontend)

```
AuthContext   ─── account, isLoggedIn, isSeller, isAdmin, login(), logout()
CartContext   ─── cartProducts, totalPrice, addToCart(), removeFromCart(), fetchCart()
```

Both contexts initialize at app start by calling `/api/auth/me` and `/api/cart`.

---

## 9. Backend — REST API Reference

All endpoints are prefixed with `/api`.

### Auth — `/api/auth`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/auth/login` | No | Login with `username`, `password`. Sets session. |
| POST | `/auth/logout` | No | Invalidates session. |
| POST | `/auth/register` | No | Register with `username`, `password`, `repeat-password`, optional `profile-image`. |
| GET | `/auth/me` | No | Returns current session account or 401. |

### Products — `/api/products`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/products?page=&keyword=&categoryId=` | No | Paginated product listing with optional filters. Returns `{products, totalPages, categories}`. |
| GET | `/products/{id}` | No | Single product details. |
| GET | `/products/seller` | Yes | Seller's own products + categories. |
| POST | `/products/seller` | Yes (seller) | Add new product (`multipart/form-data`). |
| PUT | `/products/seller/{id}` | Yes (seller) | Edit product. |
| DELETE | `/products/seller/{id}` | Yes (seller) | Soft-delete product (`product_is_deleted = true`). |

### Cart — `/api/cart`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/cart` | Yes | Returns `{cartProducts, totalPrice}` from session. |
| POST | `/cart` | Yes | Add item: `product-id`, `quantity` as request params. |
| DELETE | `/cart/{productId}` | Yes | Remove item from session cart. |

### Orders — `/api/orders`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/orders` | Yes | Customer's order history. Returns `[{orderId, orderTotal, orderDate}]`. |
| GET | `/orders/{id}` | Yes | Line items for one order. Returns `[{product, quantity, price}]`. |
| POST | `/orders` | Yes | Checkout. Creates order, decrements inventory, clears cart. |
| GET | `/orders/seller` | Yes (seller) | All order line items for seller's products. |

### Profile — `/api/profile`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/profile` | Yes | Returns session account data. |
| PUT | `/profile` | Yes | Update profile fields + optional new `profile-image`. |

---

## 10. Frontend — Pages & Routes

| Route | Component | Auth Required |
|---|---|---|
| `/` | `HomePage` | No |
| `/shop` | `ShopPage` | No |
| `/product/:id` | `ProductDetailPage` | No |
| `/cart` | `CartPage` | No |
| `/login` | `LoginPage` | No |
| `/register` | `RegisterPage` | No |
| `/about` | `AboutPage` | No |
| `/contact` | `ContactPage` | No |
| `/checkout` | `CheckoutPage` | Yes |
| `/order-history` | `OrderHistoryPage` | Yes |
| `/order-detail/:id` | `OrderDetailPage` | Yes |
| `/profile` | `ProfilePage` | Yes |
| `/thankyou` | `ThankYouPage` | Yes |
| `/product-management` | `ProductManagementPage` | Yes (seller) |
| `/edit-product/:id` | `EditProductPage` | Yes (seller) |
| `/order-management` | `OrderManagementPage` | Yes (seller) |

### ProtectedRoute

```jsx
// Auth required
<Route path="/checkout" element={
  <ProtectedRoute><CheckoutPage /></ProtectedRoute>
} />

// Seller required
<Route path="/product-management" element={
  <ProtectedRoute requireSeller><ProductManagementPage /></ProtectedRoute>
} />
```

- Unauthenticated → redirect to `/login`
- Non-seller accessing seller route → redirect to `/`

---

## 11. Authentication & Authorization

### Session-Based Auth

Spring Boot stores the logged-in account in `HttpSession`. The session ID is sent as a `JSESSIONID` cookie. Axios is configured with `withCredentials: true` so the cookie is included in every request.

```js
// frontend/src/services/api.js
const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
})
```

### LoginInterceptor

Protects backend routes without repeating checks in every controller.

Registered paths (in `WebConfig.java`):
- `/api/orders`, `/api/orders/**`
- `/api/products/seller`, `/api/products/seller/**`
- `/api/profile`
- `/api/cart`, `/api/cart/**`

Returns `HTTP 401 + {"error":"Unauthorized"}` when no session exists.

### User Roles

Stored as integers on the `account` table:

| Column | Value | Meaning |
|---|---|---|
| `account_is_seller` | `1` | Can add/edit/delete products and view seller orders |
| `account_is_admin` | `1` | Admin privileges (reserved) |
| Both | `0` | Regular customer |

---

## 12. Database

### Connection

```
Engine:   PostgreSQL 17.8
Host:     localhost:5432
Database: ecommerce
User:     postgres
Password: postgres
```

### Schema

```sql
account (
    account_id        SERIAL PRIMARY KEY,
    account_name      VARCHAR(255),
    account_password  VARCHAR(255),
    account_is_seller INT DEFAULT 0,
    account_is_admin  INT DEFAULT 0,
    account_image     BYTEA,              -- profile photo
    account_address   VARCHAR(255),
    account_first_name VARCHAR(255),
    account_last_name  VARCHAR(255),
    account_email      VARCHAR(255),
    account_phone      VARCHAR(10)
)

category (
    category_id              SERIAL PRIMARY KEY,
    category_name            VARCHAR(255),
    category_number_product  INT DEFAULT 0
)

product (
    product_id          SERIAL PRIMARY KEY,
    product_name        VARCHAR(255),
    product_image       BYTEA,           -- product photo
    product_price       FLOAT,
    product_description VARCHAR(3000),
    fk_category_id      INT REFERENCES category(category_id),
    fk_account_id       INT REFERENCES account(account_id),
    product_is_deleted  BOOLEAN DEFAULT false,
    product_amount      INT DEFAULT 0
)

"order" (                                -- quoted: reserved word
    order_id       SERIAL PRIMARY KEY,
    fk_account_id  INT REFERENCES account(account_id),
    order_total    FLOAT,
    order_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)

order_detail (
    order_detail_id  SERIAL PRIMARY KEY, -- added for correct JDBC column indexing
    fk_order_id      INT REFERENCES "order"(order_id),
    fk_product_id    INT REFERENCES product(product_id),
    product_quantity INT,
    product_price    FLOAT
)
```

### Images

Product and profile images are stored as `BYTEA` in PostgreSQL and returned as Base64 strings in API responses:

```java
// DAO
byte[] imageBytes = rs.getBytes(3);  // PostgreSQL BYTEA → byte[]
String base64 = Base64.getEncoder().encodeToString(imageBytes);

// Frontend
<img src={`data:image/jpg;base64,${product.base64Image}`} />
```

### Useful psql Commands

```powershell
# Connect to database
$env:PGPASSWORD = 'postgres'
& 'C:\Users\jayac\pg17\pgsql\bin\psql.exe' -U postgres -h localhost -d ecommerce

# Inside psql:
\dt            -- list tables
\d account     -- describe table
SELECT COUNT(*) FROM product;
```

---

## 13. Migration Summary

### Phase 1 — JSP Controllers → Spring Boot REST

| Area | Before | After |
|---|---|---|
| Controllers | `@Controller` returning JSP view names | `@RestController` returning JSON |
| Auth guard | Per-controller `if (account == null) redirect` | Single `LoginInterceptor` |
| Packaging | WAR with embedded Jasper | JAR (standalone) |

### Phase 2 — JSP Views → React 19 + Vite

| Area | Before | After |
|---|---|---|
| Frontend rendering | Server-side JSP templates | Client-side React 19 components |
| Routing | Spring MVC URL mappings | React Router v7 |
| State management | JSP session attributes in templates | React Context API |
| HTTP calls | Form submissions / page navigations | Axios with `withCredentials: true` |
| Build tool | Maven only | Maven (backend) + Vite 7 (frontend) |

### Phase 3 — MySQL → PostgreSQL

| Area | Before | After |
|---|---|---|
| Database | MySQL 8.4 (`jsp-servlet-ecommerce-website`) | PostgreSQL 17 (`ecommerce`) |
| JDBC driver | `mysql-connector-j` | `postgresql` |
| Image storage | `LONGBLOB` → `rs.getBlob()` | `BYTEA` → `rs.getBytes()` |
| Pagination | `LIMIT ?, 12` (offset first) | `LIMIT 12 OFFSET ?` |
| Reserved word | `` `order` `` (backtick) | `"order"` (double-quote) |
| Order insert | Two queries + race condition | Single `INSERT ... RETURNING order_id` |
| Edit image | Always overwrote (data loss bug) | Conditional: only update if new image provided |

---

## 14. Known Issues & Troubleshooting

### PostgreSQL not running

```powershell
# Check
Get-Process postgres

# If not found, start manually
& 'C:\Users\jayac\pg17\pgsql\bin\pg_ctl.exe' -D 'C:\Users\jayac\pgdata' -l 'C:\Users\jayac\pgdata\postgresql.log' start
```

### Port 8080 already in use

```powershell
netstat -ano | findstr :8080
Stop-Process -Id <PID>
```

### Port 5173 already in use (old Vite process)

```powershell
netstat -ano | findstr :5173
Stop-Process -Id <PID>
# Then re-run npm run dev
```

### `mvn` not found

Java and Maven are not on the system PATH. Use the helper script or set manually:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot'
$env:PATH = "C:\Users\jayac\tools\apache-maven-3.9.12\bin;$env:JAVA_HOME\bin;$env:PATH"
```

### CORS errors in browser

Always access via **http://localhost:5173** (through Vite proxy). Calling port 8080 directly from the browser bypasses the proxy and triggers CORS.

### 401 on all requests after server restart

Session is stored in memory. After Spring Boot restarts, all sessions are cleared — log in again.

### Cart not updating in UI

Cart is stored in `HttpSession` on the backend and mirrored in `CartContext`. If stale, call `fetchCart()` from `CartContext` to re-sync.

### Products show as broken images

Images are stored as `BYTEA` in PostgreSQL. If a product was added without an image, `base64Image` will be `null`. The `ProductCard` component should handle `null` gracefully with a placeholder.

---

*Last updated: February 2026*
*Project: react-vite-spring-boot / jsp-servlet-ecommerce-website-master*
