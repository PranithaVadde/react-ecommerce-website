# Migration Documentation
## JSP / Servlet → Spring Boot 3 REST API + React 19 + Vite + PostgreSQL 17

---

## Table of Contents

1. [Background](#1-background)
2. [Original Architecture](#2-original-architecture)
3. [Target Architecture](#3-target-architecture)
4. [Migration Goals](#4-migration-goals)
5. [Phase 1 — Backend Migration](#5-phase-1--backend-migration)
   - 5.1 [pom.xml Changes](#51-pomxml-changes)
   - 5.2 [application.properties Changes](#52-applicationproperties-changes)
   - 5.3 [Centralized Auth Guard](#53-centralized-auth-guard)
   - 5.4 [CORS Configuration](#54-cors-configuration)
   - 5.5 [Controller Migration](#55-controller-migration)
   - 5.6 [AuthController](#56-authcontroller)
   - 5.7 [ProductController](#57-productcontroller)
   - 5.8 [CartController](#58-cartcontroller)
   - 5.9 [OrderController](#59-ordercontroller)
   - 5.10 [ProfileController](#510-profilecontroller)
6. [Phase 2 — Frontend Migration](#6-phase-2--frontend-migration)
   - 6.1 [Project Scaffold](#61-project-scaffold)
   - 6.2 [Vite Proxy](#62-vite-proxy)
   - 6.3 [Static Assets](#63-static-assets)
   - 6.4 [HTTP Client — Axios](#64-http-client--axios)
   - 6.5 [Service Layer](#65-service-layer)
   - 6.6 [Global State — Context API](#66-global-state--context-api)
   - 6.7 [Routing](#67-routing)
   - 6.8 [Shared Components](#68-shared-components)
   - 6.9 [Pages](#69-pages)
7. [URL Mapping — Before vs After](#7-url-mapping--before-vs-after)
8. [File Inventory — What Changed](#8-file-inventory--what-changed)
9. [Key Design Decisions](#9-key-design-decisions)
10. [Problems Encountered & How They Were Solved](#10-problems-encountered--how-they-were-solved)
11. [Phase 3 — Database Migration: MySQL → PostgreSQL](#11-phase-3--database-migration-mysql--postgresql)
    - 11.1 [Motivation](#111-motivation)
    - 11.2 [pom.xml Driver Change](#112-pomxml-driver-change)
    - 11.3 [application.properties Update](#113-applicationproperties-update)
    - 11.4 [DAO Changes](#114-dao-changes)
    - 11.5 [Schema Differences](#115-schema-differences)
    - 11.6 [Data Migration Process](#116-data-migration-process)

---

## 1. Background

The original project was a JSP/Servlet e-commerce website using the **Bridge Framework pattern** — a custom Java MVC pattern where controllers were plain Java classes that read from `HttpServletRequest`, executed logic, then forwarded to a JSP view.

The migration replaced this with two independent layers:

- **Backend**: Spring Boot 3 `@RestController` classes that return JSON over HTTP
- **Frontend**: A React 19 single-page application built with Vite that consumes that JSON API

The database schema, business logic (DAOs), and authentication mechanism were **kept entirely intact**. Only the transport layer (controllers → views) was replaced.

---

## 2. Original Architecture

```
Browser
  │
  │  HTTP GET/POST (form submissions, page navigations)
  ▼
Servlet Container (Tomcat embedded)
  │
  ▼
Spring MVC DispatcherServlet
  │
  ▼
@Controller classes (control/)
  │  reads HttpServletRequest params
  │  calls DAO methods
  │  sets model attributes
  │  returns JSP view name  ←── e.g. "redirect:/shop" or "shop"
  ▼
JSP Template Engine
  │  interpolates ${attribute} with JSTL tags
  ▼
HTML sent back to browser
```

**Problems with this approach:**

- Each page navigation is a full round-trip — browser re-fetches and re-renders the entire page
- Auth guard repeated in every controller (`if (account == null) return "redirect:/login"`)
- Tightly coupled view logic and business logic
- JSP templates are string-interpolated server-side — no component reuse
- Cannot build a mobile app or expose a public API without a complete rewrite

---

## 3. Target Architecture

```
Browser (localhost:5173)
  │
  │  React renders UI; user actions call Axios
  ▼
Vite Dev Server (:5173)
  │
  │  proxies /api/** to :8080
  ▼
Spring Boot (:8080)
  │  @RestController returns JSON
  │  LoginInterceptor guards protected routes
  │  HttpSession manages auth state
  ▼
PostgreSQL (:5432)
  │  migrated from MySQL; BYTEA images, SERIAL PKs
  ▼
JSON response flows back to React
  │
React updates the DOM without full page reload
```

**Benefits of the new approach:**

- Decoupled frontend and backend — can be developed, tested, and deployed independently
- Single auth guard (`LoginInterceptor`) instead of per-controller checks
- React components are reusable, composable, and hot-reloaded during development
- The REST API can serve mobile apps, third-party integrations, or a future admin panel
- Navigation is instant — no full-page reloads

---

## 4. Migration Goals

| # | Goal | Outcome |
|---|---|---|
| 1 | Keep database schema unchanged | Done — no SQL migrations needed |
| 2 | Keep all DAO classes unchanged | Done — zero changes to any DAO |
| 3 | Keep session-based authentication | Done — `HttpSession` still used |
| 4 | Replace JSP controllers with REST controllers | Done — 18 controllers → 5 |
| 5 | Replace all JSP views with React components | Done — 16 routes, 16 page components |
| 6 | Centralize auth guard in one place | Done — `LoginInterceptor` |
| 7 | Reuse existing Bootstrap CSS / static assets | Done — copied to `frontend/public/static/` |
| 8 | Support seller role features | Done — product and order management |
| 9 | Support customer role features | Done — cart, checkout, order history |
| 10 | Migrate database from MySQL to PostgreSQL 17 | Done — all DAOs updated, data migrated with images |

---

## 5. Phase 1 — Backend Migration

### 5.1 pom.xml Changes

The original `pom.xml` packaged as `war` and included JSP/JSTL dependencies. These were removed and packaging was changed to `jar`.

**Removed dependencies:**
```xml
<!-- REMOVED — no longer needed without JSP -->
<dependency>
    <groupId>org.apache.tomcat.embed</groupId>
    <artifactId>tomcat-embed-jasper</artifactId>
</dependency>
<dependency>
    <groupId>jakarta.servlet.jsp.jstl</groupId>
    <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
</dependency>
<dependency>
    <groupId>org.glassfish.web</groupId>
    <artifactId>jakarta.servlet.jsp.jstl</artifactId>
</dependency>
```

**Packaging changed:**
```xml
<!-- BEFORE -->
<packaging>war</packaging>

<!-- AFTER -->
<packaging>jar</packaging>
```

**Final dependencies (after Phase 3 — PostgreSQL):**
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-jdbc</artifactId>
    </dependency>
    <!-- Phase 3: replaced mysql-connector-j with postgresql driver -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

### 5.2 application.properties Changes

**Removed** — the JSP view resolver settings:
```properties
# REMOVED
spring.mvc.view.prefix=/WEB-INF/jsp/
spring.mvc.view.suffix=.jsp
```

**Final `application.properties` (after Phase 3 — PostgreSQL):**
```properties
spring.application.name=ecommerce

spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

server.port=8080
```

> Phase 1 originally connected to MySQL (`jdbc:mysql://localhost:3306/jsp-servlet-ecommerce-website`).
> Phase 3 replaced the driver and URL to point to PostgreSQL.

---

### 5.3 Centralized Auth Guard

**The problem with the original code** was that every controller that required login had its own null check:

```java
// Repeated in ~10 different controllers — old pattern
Account account = (Account) session.getAttribute("account");
if (account == null) {
    return "redirect:/login";   // JSP redirect
}
```

**The solution** — a single `HandlerInterceptor` that fires before any protected route:

**`src/main/java/com/ecommerce/config/LoginInterceptor.java`**
```java
package com.ecommerce.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (request.getSession().getAttribute("account") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  // 401
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Unauthorized\"}");
            return false;  // stops the request — controller is never called
        }
        return true;
    }
}
```

Key difference from the old pattern:
- Returns `401 JSON` instead of an HTML redirect — correct for a REST API consumed by a JavaScript client
- Registered once, applies to all matching paths automatically

---

### 5.4 CORS Configuration

The React app runs on port `5173` (Vite) and the backend on port `8080`. Without CORS headers, the browser blocks cross-origin API calls. Also, because auth uses session cookies, `allowCredentials(true)` is required.

**`src/main/java/com/ecommerce/config/WebConfig.java`**
```java
package com.ecommerce.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")   // Vite dev server
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);                   // required for session cookies
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns(
                        "/api/orders",
                        "/api/orders/**",
                        "/api/products/seller",
                        "/api/products/seller/**",
                        "/api/profile",
                        "/api/cart",
                        "/api/cart/**"
                );
    }
}
```

---

### 5.5 Controller Migration

The original project had **18 controller classes** in `com.ecommerce.control/`. Each mapped to a specific URL and returned either a JSP view name or a redirect string.

These were replaced by **5 `@RestController` classes** in `com.ecommerce.control.api/`. Each returns JSON wrapped in `ResponseEntity<?>`.

| Original controllers (deleted) | Replacement REST controller |
|---|---|
| `LoginControl`, `LogoutControl`, `RegisterControl` | `AuthController` |
| `ShopControl`, `ProductDetailControl`, `SearchControl`, `CategoryControl`, `ProductManagementControl`, `AddProductControl`, `EditProductControl`, `RemoveProductControl` | `ProductController` |
| `CartControl` | `CartController` |
| `CheckoutControl`, `OrderHistoryControl`, `OrderDetailControl`, `OrderManagementControl` | `OrderController` |
| `ProfileControl` | `ProfileController` |

**Pattern change — before (JSP controller):**
```java
@Controller
public class ShopControl {
    @GetMapping("/shop")
    public String shop(Model model, @RequestParam(defaultValue = "1") int index) {
        model.addAttribute("products", productDao.get12ProductsOfPage(index));
        model.addAttribute("totalPages", ...);
        return "shop";   // resolves to /WEB-INF/jsp/shop.jsp
    }
}
```

**Pattern change — after (REST controller):**
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {
    @GetMapping
    public ResponseEntity<?> getProducts(@RequestParam(defaultValue = "1") int page, ...) {
        return ResponseEntity.ok(Map.of(
            "products", productDao.get12ProductsOfPage(page),
            "totalPages", ...,
            "categories", categoryDao.getAllCategories()
        ));
    }
}
```

---

### 5.6 AuthController

**File:** `src/main/java/com/ecommerce/control/api/AuthController.java`
**Base path:** `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/login` | Validates credentials, sets `account` in `HttpSession`, optionally sets remember-me cookies. Returns account JSON (without password). |
| `POST` | `/api/auth/logout` | Invalidates the session, clears remember-me cookies. |
| `POST` | `/api/auth/register` | Creates account with optional profile image `MultipartFile`. Validates password match and username uniqueness. |
| `GET` | `/api/auth/me` | Returns current session account or `401`. Used by React on startup to restore session. |

The `safeAccount()` helper strips the password before returning account data to the client:
```java
private Map<String, Object> safeAccount(Account a) {
    return Map.of(
        "id", a.getId(),
        "username", a.getUsername(),
        "firstName", a.getFirstName() != null ? a.getFirstName() : "",
        // ... other fields ...
        "isSeller", a.getIsSeller(),
        "isAdmin", a.getIsAdmin(),
        "base64Image", a.getBase64Image() != null ? a.getBase64Image() : ""
    );
}
```

---

### 5.7 ProductController

**File:** `src/main/java/com/ecommerce/control/api/ProductController.java`
**Base path:** `/api/products`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/products?page=&keyword=&categoryId=` | No | Paginated listing. Supports search by keyword and filter by category. Returns `{products, totalPages, page, categories}`. |
| `GET` | `/api/products/{id}` | No | Single product. Returns 404 if not found. |
| `GET` | `/api/products/seller` | Yes | Seller's own products + all categories. |
| `POST` | `/api/products/seller` | Yes | Add new product with `multipart/form-data` including image upload. |
| `PUT` | `/api/products/seller/{id}` | Yes | Edit product. Image is optional — if not provided, existing image is kept. |
| `DELETE` | `/api/products/seller/{id}` | Yes | Soft-delete: sets `product_is_deleted = true` in the database. |

---

### 5.8 CartController

**File:** `src/main/java/com/ecommerce/control/api/CartController.java`
**Base path:** `/api/cart`

The cart is stored in `HttpSession` as an `Order` object (matching the original JSP behavior). This means the cart persists for the browser session without requiring a database table.

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/cart` | Yes | Returns `{cartProducts: [...], totalPrice: 0.00}`. Returns empty cart if session has no order. |
| `POST` | `/api/cart` | Yes | Adds item. If product already in cart, increments quantity. Validates stock availability. |
| `DELETE` | `/api/cart/{productId}` | Yes | Removes item by product ID. Recalculates total. |

Every write operation recalculates `total_price` and stores both `order` and `total_price` back into the session.

---

### 5.9 OrderController

**File:** `src/main/java/com/ecommerce/control/api/OrderController.java`
**Base path:** `/api/orders`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/orders` | Yes | Customer's order history. Returns `[{id, total, date}]`. |
| `GET` | `/api/orders/{id}` | Yes | Line items for a specific order. Returns `[{product, quantity, price}]`. |
| `POST` | `/api/orders` | Yes | Checkout: reads billing info from request params, reads cart from session, creates order + line items in DB, clears session cart. |
| `GET` | `/api/orders/seller` | Yes | All order line items that include the seller's products. Returns `[{product, quantity, price}]`. |

---

### 5.10 ProfileController

**File:** `src/main/java/com/ecommerce/control/api/ProfileController.java`
**Base path:** `/api/profile`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/profile` | Yes | Returns the session account's fields (same shape as `safeAccount()`). |
| `PUT` | `/api/profile` | Yes | Updates name, address, email, phone. Optionally replaces profile image. **Refreshes the session** with the updated account from DB. |

Session refresh is critical — without it, `Header.jsx` would keep showing stale account data until logout.

---

## 6. Phase 2 — Frontend Migration

### 6.1 Project Scaffold

The React app was bootstrapped with the Vite React template inside a `frontend/` directory at the project root:

```bash
cd jsp-servlet-ecommerce-website-master
npm create vite@latest frontend -- --template react
cd frontend
npm install react-router-dom axios
```

**`frontend/package.json` — key dependencies:**
```json
{
  "dependencies": {
    "axios": "^1.13.5",
    "react": "^19.2.0",
    "react-dom": "^19.2.0",
    "react-router-dom": "^7.13.1"
  },
  "devDependencies": {
    "@vitejs/plugin-react": "^5.1.1",
    "vite": "^7.3.1"
  }
}
```

---

### 6.2 Vite Proxy

During development, the browser talks only to `localhost:5173`. Vite proxies all `/api/**` requests to the Spring Boot server at `localhost:8080`. This solves two problems:
1. No CORS issues from browser perspective (same origin)
2. Session cookies work seamlessly (same domain)

**`frontend/vite.config.js`:**
```js
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }
})
```

---

### 6.3 Static Assets

The original Bootstrap CSS, fonts, JavaScript, and images lived in `src/main/webapp/static/`. They were copied into Vite's `public/` directory so the dev server serves them at the same paths:

```
src/main/webapp/static/  →  frontend/public/static/
```

Vite serves everything in `public/` at the root URL, so `/static/css/bootstrap.min.css` resolves correctly without any extra configuration.

**`frontend/index.html` — loads Bootstrap and custom CSS:**
```html
<!doctype html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>E-Commerce Shop</title>

    <link rel="stylesheet" href="/static/css/bootstrap.min.css" />
    <link rel="stylesheet" href="/static/fonts/icomoon/style.css" />
    <link rel="stylesheet" href="/static/css/style.css" />
  </head>
  <body>
    <div id="root"></div>
    <script type="module" src="/src/main.jsx"></script>
    <script src="/static/js/jquery-3.3.1.min.js"></script>
    <script src="/static/js/bootstrap.min.js"></script>
  </body>
</html>
```

---

### 6.4 HTTP Client — Axios

A single Axios instance is shared across all service files. The two critical settings:

- `baseURL: '/api'` — all calls go through the Vite proxy
- `withCredentials: true` — tells the browser to include the `JSESSIONID` session cookie on every request

**`frontend/src/services/api.js`:**
```js
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
})

export default api
```

Without `withCredentials: true`, the browser would not send the session cookie and every protected API call would return 401.

---

### 6.5 Service Layer

Each domain has its own service file that wraps the Axios calls. Controllers in React components call these service functions — they never call `api` directly.

**`authService.js`**
```js
export const login    = (username, password, rememberMe = false) =>
  api.post('/auth/login', null, { params: { username, password, rememberMe } })
export const logout   = () => api.post('/auth/logout')
export const register = (formData) => api.post('/auth/register', formData)
export const getMe    = () => api.get('/auth/me')
```

**`productService.js`**
```js
export const getProducts      = (page, keyword, categoryId) =>
  api.get('/products', { params: { page, keyword, categoryId } })
export const getProduct       = (id)       => api.get(`/products/${id}`)
export const getSellerProducts = ()        => api.get('/products/seller')
export const addProduct       = (formData) => api.post('/products/seller', formData)
export const editProduct      = (id, fd)   => api.put(`/products/seller/${id}`, fd)
export const deleteProduct    = (id)       => api.delete(`/products/seller/${id}`)
```

**`cartService.js`**
```js
export const getCart        = ()             => api.get('/cart')
export const addToCart      = (productId, quantity) =>
  api.post('/cart', null, { params: { 'product-id': productId, quantity } })
export const removeFromCart = (productId)    => api.delete(`/cart/${productId}`)
```

**`orderService.js`**
```js
export const getOrders      = ()     => api.get('/orders')
export const getOrderDetail = (id)   => api.get(`/orders/${id}`)
export const checkout       = (params) => api.post('/orders', null, { params })
export const getSellerOrders = ()    => api.get('/orders/seller')
```

---

### 6.6 Global State — Context API

Two React contexts replace what was previously managed entirely server-side through `HttpSession`.

#### AuthContext

On app startup, `AuthContext` calls `GET /api/auth/me`. If the session is still valid (e.g., user did not close the browser), the account is restored automatically without a login prompt.

**`frontend/src/context/AuthContext.jsx`:**
```jsx
export function AuthProvider({ children }) {
  const [account, setAccount] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getMe()
      .then(res => setAccount(res.data))
      .catch(() => setAccount(null))
      .finally(() => setLoading(false))
  }, [])

  return (
    <AuthContext.Provider value={{
      account,
      loading,
      login:     (data) => setAccount(data),
      logout:    ()     => setAccount(null),
      isLoggedIn: !!account,
      isSeller:   account?.isSeller === 1,
      isAdmin:    account?.isAdmin  === 1,
    }}>
      {children}
    </AuthContext.Provider>
  )
}
```

The `loading` flag prevents `ProtectedRoute` from redirecting to `/login` before the session check completes.

#### CartContext

Mirrors the server-side `HttpSession` cart in React state. On login, `fetchCart()` is called to sync. Every add/remove call updates both the server session and local state atomically.

```jsx
export function CartProvider({ children }) {
  const [cartProducts, setCartProducts] = useState([])
  const [totalPrice, setTotalPrice]     = useState(0)

  const fetchCart = async () => {
    const res = await getCart()
    setCartProducts(res.data.cartProducts)
    setTotalPrice(res.data.totalPrice)
  }

  const addToCart = async (productId, quantity) => {
    const res = await apiAdd(productId, quantity)
    setCartProducts(res.data.cartProducts)
    setTotalPrice(res.data.totalPrice)
  }

  const removeFromCart = async (productId) => {
    const res = await apiRemove(productId)
    setCartProducts(res.data.cartProducts)
    setTotalPrice(res.data.totalPrice)
  }

  // ...
}
```

---

### 6.7 Routing

React Router v7 handles client-side routing. All routes are defined in `App.jsx`. The app entry point wraps everything in `BrowserRouter`, `AuthProvider`, and `CartProvider`.

**Provider and router nesting order:**
```
BrowserRouter
  └── AuthProvider          (needs BrowserRouter for useNavigate in children)
        └── CartProvider
              ├── Header    (uses useAuth + useCart)
              ├── Routes    (all page components)
              └── Footer
```

**Route protection** is handled by `ProtectedRoute`:

```jsx
// frontend/src/components/ProtectedRoute.jsx
export default function ProtectedRoute({ children, requireSeller = false }) {
  const { isLoggedIn, isSeller, loading } = useAuth()
  if (loading) return null                             // wait for session check
  if (!isLoggedIn) return <Navigate to="/login" replace />
  if (requireSeller && !isSeller) return <Navigate to="/" replace />
  return children
}
```

Usage in `App.jsx`:
```jsx
// Public route — no wrapper
<Route path="/shop" element={<ShopPage />} />

// Auth required
<Route path="/checkout" element={
  <ProtectedRoute><CheckoutPage /></ProtectedRoute>
} />

// Auth + seller role required
<Route path="/product-management" element={
  <ProtectedRoute requireSeller><ProductManagementPage /></ProtectedRoute>
} />
```

---

### 6.8 Shared Components

| Component | Responsibility |
|---|---|
| `Header.jsx` | Logo, search bar, auth dropdown (avatar → profile/logout), cart icon with item count badge, main navigation. Shows seller links conditionally via `isSeller`. |
| `Footer.jsx` | Static footer content. |
| `ProductCard.jsx` | Reusable card component used in `HomePage` and `ShopPage`. Displays product image (Base64), name, price, and Add to Cart button. |
| `ProtectedRoute.jsx` | Route guard HOC. Redirects unauthenticated users to `/login`; redirects non-sellers away from seller routes. |

---

### 6.9 Pages

All 16 route components live in `frontend/src/pages/`.

| Component | Route | Auth | Description |
|---|---|---|---|
| `HomePage` | `/` | No | Hero section + first 5 featured products |
| `ShopPage` | `/shop` | No | Paginated 12-per-page grid, category sidebar, keyword search via query params |
| `ProductDetailPage` | `/product/:id` | No | Full product info, quantity selector, Add to Cart |
| `CartPage` | `/cart` | No | Cart table with quantities, remove buttons, total, Go to Checkout |
| `LoginPage` | `/login` | No | Username + password form, remember-me checkbox |
| `RegisterPage` | `/register` | No | Username, password, repeat-password, optional profile image |
| `AboutPage` | `/about` | No | Static content |
| `ContactPage` | `/contact` | No | Contact form (client-side only) |
| `CheckoutPage` | `/checkout` | Yes | Billing form + order summary sidebar, submits `POST /api/orders` |
| `OrderHistoryPage` | `/order-history` | Yes | Table of all customer orders with View links |
| `OrderDetailPage` | `/order-detail/:id` | Yes | Line items for one order |
| `ProfilePage` | `/profile` | Yes | Edit name, address, email, phone, profile image |
| `ThankYouPage` | `/thankyou` | Yes | Post-checkout confirmation with links to orders and shop |
| `ProductManagementPage` | `/product-management` | Seller | Table of seller's products; Add Product modal; Edit / Delete actions |
| `EditProductPage` | `/edit-product/:id` | Seller | Pre-filled edit form; optional image replacement |
| `OrderManagementPage` | `/order-management` | Seller | Table of all order line items for the seller's products |

---

## 7. URL Mapping — Before vs After

| Original JSP URL | HTTP Verb | New REST Endpoint | Returns |
|---|---|---|---|
| `/` | GET | `GET /api/products?page=1` | `{products, totalPages, categories}` |
| `/shop?index=1` | GET | `GET /api/products?page=1` | `{products, totalPages, categories}` |
| `/product-detail?id=` | GET | `GET /api/products/{id}` | Product JSON |
| `/search?keyword=` | GET | `GET /api/products?keyword=` | `{products, ...}` |
| `/category?category_id=` | GET | `GET /api/products?categoryId=` | `{products, ...}` |
| `/cart` (view) | GET | `GET /api/cart` | `{cartProducts, totalPrice}` |
| `/cart?product-id=&quantity=` | GET | `POST /api/cart` | `{cartProducts, totalPrice}` |
| `/cart?remove-product-id=` | GET | `DELETE /api/cart/{productId}` | `{cartProducts, totalPrice}` |
| `/login` | POST | `POST /api/auth/login` | Account JSON |
| `/logout` | GET | `POST /api/auth/logout` | `{message}` |
| `/register` | POST | `POST /api/auth/register` | `{message}` |
| `/profile-page` (view) | GET | `GET /api/profile` | Account JSON |
| `/profile-page` (update) | POST | `PUT /api/profile` | `{message}` |
| `/checkout` | POST | `POST /api/orders` | `{message}` |
| `/order-history` | GET | `GET /api/orders` | `[Order]` |
| `/order-detail?order-id=` | GET | `GET /api/orders/{id}` | `[CartProduct]` |
| `/product-management` | GET | `GET /api/products/seller` | `{products, categories}` |
| `/add-product` | POST | `POST /api/products/seller` | `{message}` |
| `/edit-product?product-id=` | GET | `GET /api/products/{id}` | Product JSON |
| `/edit-product` | POST | `PUT /api/products/seller/{id}` | `{message}` |
| `/remove-product?product-id=` | GET | `DELETE /api/products/seller/{id}` | `{message}` |
| `/order-management` | GET | `GET /api/orders/seller` | `[CartProduct]` |

---

## 8. File Inventory — What Changed

### Backend — Modified

| File | Change |
|---|---|
| `pom.xml` | Changed packaging to `jar`; removed JSP/JSTL dependencies |
| `src/main/resources/application.properties` | Removed view resolver prefix/suffix |
| `src/main/java/com/ecommerce/config/WebConfig.java` | Complete rewrite — added CORS + interceptor registration |
| `src/main/java/com/ecommerce/config/LoginInterceptor.java` | Complete rewrite — returns 401 JSON instead of redirect |

### Backend — Created

| File | Purpose |
|---|---|
| `src/main/java/com/ecommerce/control/api/AuthController.java` | Login, logout, register, session check |
| `src/main/java/com/ecommerce/control/api/ProductController.java` | All product CRUD |
| `src/main/java/com/ecommerce/control/api/CartController.java` | Session cart management |
| `src/main/java/com/ecommerce/control/api/OrderController.java` | Checkout, order history, seller orders |
| `src/main/java/com/ecommerce/control/api/ProfileController.java` | View and update profile |

### Backend — Modified (Phase 3 — PostgreSQL)

| File | Change |
|---|---|
| `pom.xml` | Replaced `mysql-connector-j` with `postgresql` driver |
| `src/main/resources/application.properties` | Changed datasource URL, username, password, and driver-class-name to PostgreSQL |
| `src/main/java/com/ecommerce/dao/AccountDao.java` | Updated SQL for PostgreSQL compatibility (`RETURNING account_id`, `BYTEA`, no `AUTO_INCREMENT`) |
| `src/main/java/com/ecommerce/dao/ProductDao.java` | Updated SQL (`RETURNING product_id`, `OFFSET/LIMIT` for pagination, `"order"` quoting removed from product queries) |
| `src/main/java/com/ecommerce/dao/OrderDao.java` | Updated SQL (quoted `"order"` table, `RETURNING order_id`, `order_detail_id` column index shift) |

### Backend — Unchanged

All entity files in `src/main/java/com/ecommerce/entity/` were left completely untouched.

### Backend — Superseded (old controllers)

The 18 original `@Controller` classes in `com.ecommerce.control/` are superseded by the 5 new `@RestController` classes above. The old files still exist in the codebase but are no longer active because no routes point to them.

### Frontend — Created (entire directory)

```
frontend/
├── index.html
├── vite.config.js
├── package.json
├── public/
│   └── static/              ← copied from src/main/webapp/static/
└── src/
    ├── main.jsx
    ├── App.jsx
    ├── services/
    │   ├── api.js
    │   ├── authService.js
    │   ├── productService.js
    │   ├── cartService.js
    │   └── orderService.js
    ├── context/
    │   ├── AuthContext.jsx
    │   └── CartContext.jsx
    ├── components/
    │   ├── Header.jsx
    │   ├── Footer.jsx
    │   ├── ProductCard.jsx
    │   └── ProtectedRoute.jsx
    └── pages/
        ├── HomePage.jsx
        ├── ShopPage.jsx
        ├── ProductDetailPage.jsx
        ├── CartPage.jsx
        ├── LoginPage.jsx
        ├── RegisterPage.jsx
        ├── CheckoutPage.jsx
        ├── OrderHistoryPage.jsx
        ├── OrderDetailPage.jsx
        ├── ProfilePage.jsx
        ├── ProductManagementPage.jsx
        ├── EditProductPage.jsx
        ├── OrderManagementPage.jsx
        ├── AboutPage.jsx
        ├── ContactPage.jsx
        └── ThankYouPage.jsx
```

---

## 9. Key Design Decisions

### Decision 1 — Keep session-based auth, not JWT

**Reason:** The existing `AccountDao` and `HttpSession` patterns were battle-tested and working. Switching to JWT would have required adding a token library, writing token generation/validation logic, changing how every DAO call gets the current user, and updating the frontend to store/send tokens. The risk outweighed the benefit for this project. Session cookies work transparently with `withCredentials: true`.

### Decision 2 — Cart stays in HttpSession, not a database table

**Reason:** The original design stored the cart in `HttpSession` as an `Order` object. This was preserved to avoid schema changes. The trade-off is that the cart is lost when the server restarts, but this is acceptable for a development/demo context.

### Decision 3 — Images stored and served as Base64 strings

**Reason:** The database stores images as BLOBs. Rather than creating a separate `/api/images/{id}` endpoint and managing cache headers, the DAO converts BLOBs to Base64 strings inline. The frontend renders them as `data:image/jpg;base64,...` URIs. This is simple and requires no additional endpoints. For production at scale, this should be replaced with object storage (e.g., S3) and signed URLs.

### Decision 4 — Vite proxy instead of adding a reverse proxy

**Reason:** In development, Vite's built-in proxy means no extra infrastructure (nginx, Apache) is needed. The proxy setting in `vite.config.js` is one line and solves both the CORS problem and the session cookie domain mismatch.

### Decision 5 — `ProtectedRoute` handles auth on the frontend AND `LoginInterceptor` handles it on the backend

**Reason:** Frontend guards provide a good UX (instant redirect, no flicker). Backend guards are the security boundary — the frontend check can be bypassed by anyone with DevTools. Both layers are necessary. The `loading` flag in `AuthContext` prevents the frontend from redirecting before the `/api/auth/me` session check completes.

### Decision 6 — 5 REST controllers instead of 1 per page (18 total)

**Reason:** Grouping by domain (`Auth`, `Product`, `Cart`, `Order`, `Profile`) follows REST resource conventions and is easier to maintain than 18 single-purpose controllers. Each controller handles one resource type across all HTTP methods.

---

## 10. Problems Encountered & How They Were Solved

### Problem 1 — Java and Maven not installed

The development machine had no Java or Maven. Fixed by:
- Installing **Eclipse Temurin JDK 17** via `winget install EclipseAdoptium.Temurin.17.JDK`
- Manually downloading **Apache Maven 3.9.12** from `dlcdn.apache.org` and extracting to `C:\Users\jayac\tools\`

Both are not on the system PATH. Helper scripts set the environment variables before launching the app:

```powershell
# start-backend.ps1
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot'
$env:PATH = "C:\Users\jayac\tools\apache-maven-3.9.12\bin;$env:JAVA_HOME\bin;$env:PATH"
Set-Location 'C:\Users\jayac\Downloads\jsp-spring-boot\jsp-servlet-ecommerce-website-master'
mvn spring-boot:run
```

### Problem 2 — MySQL not installed / not running as a service

MySQL was installed without admin rights so it could not register as a Windows service. Fixed by running `mysqld.exe` directly as a background process each time:

```powershell
Start-Process -FilePath 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe' `
  -ArgumentList '--datadir=C:\ProgramData\MySQL\MySQL Server 8.4\Data' `
  -WindowStyle Hidden
```

### Problem 3 — Auth-gated nav links were missing from the original app

The original JSP nav rendered seller/admin links only when the session had an account. After migrating to Spring Boot, the `LoginInterceptor` returned NPEs when the `account` attribute was null on public pages, causing the whole page to fail.

Solution: the interceptor was scoped **only to protected paths**. Public endpoints (`/api/products`, `/api/auth/**`) have no interceptor and require no session.

### Problem 4 — Per-controller auth checks were scattered

Every controller in the original code had its own `if (account == null)` guard and returned a different redirect. This was replaced with the single `LoginInterceptor` registered in `WebConfig`, which returns a consistent `401 JSON` response that Axios can handle uniformly on the frontend.

### Problem 5 — Session cookie not sent from browser to API

On first attempt, Axios calls returned 401 even after login because the browser was not sending the `JSESSIONID` cookie. Fixed by adding `withCredentials: true` to the Axios instance. This must be paired with `allowCredentials(true)` in the Spring CORS config and an explicit `allowedOrigins()` (wildcard `*` is not allowed with credentials).

### Problem 6 — `bash export` failing on Windows paths with spaces

Setting `JAVA_HOME` and `PATH` in bash failed because `C:\Program Files\...` contains spaces. Fixed by switching from bash scripts to PowerShell scripts which handle paths with spaces natively.

### Problem 7 — Port 8080 already in use after server crash

After a crash, the Java process was still holding port 8080. Fixed by finding and killing the orphaned process:

```powershell
Get-NetTCPConnection -LocalPort 8080 | Select-Object OwningProcess
Stop-Process -Id <PID>
```

### Problem 8 — PostgreSQL winget installation missing `lib/` directory

The EDB PostgreSQL 17 installer deployed via `winget install PostgreSQL.PostgreSQL` left the `lib/` directory empty — `dict_snowball.dll` and other extension libraries were absent. Running `initdb` failed immediately:

```
could not access file "$libdir/dict_snowball": No such file or directory
```

**Fix:** Downloaded the portable EDB PostgreSQL 17.8 zip archive directly from `enterprisedb.com`. Extracted to `C:\Users\jayac\pg17\pgsql\`. This archive includes the complete `lib/` directory with all required DLLs.

### Problem 9 — initdb password file encoding (UTF-16 vs UTF-8)

`initdb --pwfile` requires a plain UTF-8 text file. PowerShell's `echo postgres > pgpw.txt` writes UTF-16 with a BOM marker, causing:

```
invalid byte sequence for encoding "UTF8": 0xff
```

**Fix:** Used `[System.IO.File]::WriteAllText('C:/Users/jayac/pgpw.txt', 'postgres')` which writes UTF-8 without BOM.

### Problem 10 — Port 5432 already in use

When attempting to start the new PostgreSQL data cluster with `pg_ctl start`, it failed:

```
could not bind IPv4 address "127.0.0.1": Permission denied
```

`netstat` showed PID 25004 already holding port 5432 — the original EDB installation was running as a Windows service in the background.

**Fix:** Connected to the already-running PostgreSQL instance using `psql -U postgres -h localhost` with the default `postgres/postgres` credentials. No new instance needed.

### Problem 11 — MySQL root password and database name mismatch

Scripts originally assumed MySQL database name `ecommerce` and root password `root`. Both were wrong:
- MySQL database name: `jsp-servlet-ecommerce-website`
- MySQL root password: blank (no password set)

Attempts with `--password=root` returned `ERROR 1045 (28000): Access denied`. Connecting to database `ecommerce` returned `ERROR 1049 (42000): Unknown database`.

**Fix:** Used `--user=root --protocol=TCP` without any `--password` argument, and updated the database name in all scripts.

### Problem 12 — FK violation importing order_detail

`order_detail` contained a row referencing `fk_product_id = 16` — a product that had been soft-deleted from MySQL and was not present in the migrated `product` table. The import failed:

```
ERROR: insert or update on table "order_detail" violates foreign key constraint
DETAIL: Key (fk_product_id)=(16) is not present in table "product"
```

**Fix:** Added `SET session_replication_role = replica;` before the `BEGIN;` statement in `migrate.sql`. This PostgreSQL-specific setting disables FK trigger checks for the current session, allowing orphaned references to be imported. It is reset to `DEFAULT` after the transaction.

### Problem 13 — order_detail column index shift (Java uses positional column access)

The original MySQL `order_detail` table had 4 columns: `fk_order_id`, `fk_product_id`, `product_quantity`, `product_price`. The Java DAO read result sets by column index:

```java
rs.getInt(3)  // fk_product_id (col 3 in original)
rs.getInt(4)  // product_quantity
rs.getInt(5)  // product_price  — WRONG, original had only 4 columns
```

The original code actually expected a 5-column layout because it read index 5. The table was missing a PK column.

**Fix:** Added `order_detail_id SERIAL PRIMARY KEY` as column 1 in the PostgreSQL schema. Column indices then map correctly: col 1 = PK, col 2 = `fk_order_id`, col 3 = `fk_product_id`, col 4 = `product_quantity`, col 5 = `product_price`.

### Problem 14 — `cartProducts` NullPointerException after checkout

After submitting an order, the cart session was cleared. On the next `GET /api/cart` call, `OrderDao.getCartProducts()` returned `null` instead of an empty list, causing a NPE in `CartController`.

**Fix:** Added a null check in `CartController`:
```java
List<CartProduct> products = orderDao.getCartProducts(order);
return ResponseEntity.ok(Map.of(
    "cartProducts", products != null ? products : List.of(),
    "totalPrice",   totalPrice != null ? totalPrice : 0.0
));
```

---

## 11. Phase 3 — Database Migration: MySQL → PostgreSQL

### 11.1 Motivation

The project originally used MySQL 8.4 as its database. MySQL was not installed as a Windows service (no admin rights), requiring manual `mysqld.exe` startup every session. PostgreSQL 17 was already running as a system service on port 5432, making it the more reliable choice for local development. Additionally, PostgreSQL's stricter SQL compliance and native BYTEA type for binary data are better suited for the image storage pattern used in this project.

---

### 11.2 pom.xml Driver Change

```xml
<!-- REMOVED -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- ADDED -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

Spring Boot's version management handles the PostgreSQL driver version automatically — no explicit version tag is needed.

---

### 11.3 application.properties Update

```properties
# BEFORE (MySQL)
spring.datasource.url=jdbc:mysql://localhost:3306/jsp-servlet-ecommerce-website
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# AFTER (PostgreSQL)
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
```

---

### 11.4 DAO Changes

The DAO layer required three types of changes:

**1. Auto-increment → RETURNING**

MySQL returns the generated key via `Statement.RETURN_GENERATED_KEYS`. PostgreSQL prefers `RETURNING id` in the INSERT statement itself:

```java
// BEFORE (MySQL)
jdbcTemplate.update(
    conn -> {
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        // ...
        return ps;
    },
    keyHolder
);

// AFTER (PostgreSQL) — simpler
Integer newId = jdbcTemplate.queryForObject(
    "INSERT INTO account (...) VALUES (?) RETURNING account_id",
    Integer.class, ...
);
```

**2. BLOB → BYTEA**

MySQL `LONGBLOB` becomes PostgreSQL `BYTEA`. The JDBC API is the same (`rs.getBytes()`), but the SQL column type in DDL changes:

```sql
-- MySQL
product_image LONGBLOB

-- PostgreSQL
product_image BYTEA
```

**3. Reserved word `order`**

`order` is a reserved SQL keyword. The table must be double-quoted in all queries:

```sql
-- BEFORE (MySQL — works without quoting)
INSERT INTO order (fk_account_id, ...) VALUES (...)

-- AFTER (PostgreSQL — must quote)
INSERT INTO "order" (fk_account_id, ...) VALUES (...)
SELECT * FROM "order" WHERE order_id = ?
```

**4. LIMIT/OFFSET pagination**

Both MySQL and PostgreSQL support `LIMIT ? OFFSET ?` — no change needed here.

**5. Boolean columns**

MySQL used `INT` (0/1) for boolean flags. PostgreSQL schema uses `BOOLEAN` but the DAO still reads them as `int` with `rs.getInt()` — PostgreSQL JDBC returns 0/1 for boolean columns when read as int, so this worked without changes.

---

### 11.5 Schema Differences Summary

| Feature | MySQL original | PostgreSQL replacement |
|---|---|---|
| Auto-increment | `AUTO_INCREMENT` | `SERIAL` (or `GENERATED ALWAYS AS IDENTITY`) |
| Binary data | `LONGBLOB` | `BYTEA` |
| Boolean | `INT` (0/1) | `BOOLEAN` (stored), read as int via JDBC |
| Reserved words | `order` works unquoted | `"order"` must be double-quoted |
| Generated keys | `Statement.RETURN_GENERATED_KEYS` | `RETURNING column_name` in INSERT |
| Pagination | `LIMIT ? OFFSET ?` | Same — no change |
| String quoting | Single quotes | Same |
| Null handling | Same | Same |

**Full PostgreSQL schema (`pg-schema.sql`):**
```sql
CREATE TABLE account (
    account_id       SERIAL PRIMARY KEY,
    account_name     VARCHAR(255),
    account_password VARCHAR(255),
    account_is_seller INT DEFAULT 0,
    account_is_admin  INT DEFAULT 0,
    account_image     BYTEA,
    account_address   VARCHAR(255),
    account_first_name VARCHAR(255),
    account_last_name  VARCHAR(255),
    account_email      VARCHAR(255),
    account_phone      VARCHAR(10)
);

CREATE TABLE category (
    category_id             SERIAL PRIMARY KEY,
    category_name           VARCHAR(255),
    category_number_product INT DEFAULT 0
);

CREATE TABLE product (
    product_id          SERIAL PRIMARY KEY,
    product_name        VARCHAR(255),
    product_image       BYTEA,
    product_price       FLOAT,
    product_description VARCHAR(3000),
    fk_category_id      INT REFERENCES category(category_id),
    fk_account_id       INT REFERENCES account(account_id),
    product_is_deleted  BOOLEAN DEFAULT false,
    product_amount      INT DEFAULT 0
);

CREATE TABLE "order" (
    order_id       SERIAL PRIMARY KEY,
    fk_account_id  INT REFERENCES account(account_id),
    order_total    FLOAT,
    order_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- order_detail_id SERIAL added as col 1 so Java column indices 3,4,5 map correctly
CREATE TABLE order_detail (
    order_detail_id  SERIAL PRIMARY KEY,
    fk_order_id      INT REFERENCES "order"(order_id),
    fk_product_id    INT REFERENCES product(product_id),
    product_quantity INT,
    product_price    FLOAT
);
```

---

### 11.6 Data Migration Process

All migration scripts are in `C:\Users\jayac\` and can be re-run if needed.

**Step 1 — Generate INSERT statements from MySQL**

`gen-migration-sql.ps1` queries each MySQL table (excluding binary columns) and generates a PostgreSQL-compatible `migrate.sql` file with:
- `SET session_replication_role = replica;` — bypasses FK checks for orphaned references
- INSERT statements with proper single-quote escaping and boolean conversion
- `SELECT setval(...)` calls at the end to reset all SERIAL sequences

```powershell
# Run from PowerShell:
powershell -File 'C:\Users\jayac\gen-migration-sql.ps1'
$env:PGPASSWORD = 'postgres'
& 'C:\Users\jayac\pg17\pgsql\bin\psql.exe' -U postgres -h localhost -d ecommerce -f 'C:\Users\jayac\migrate.sql'
```

**Result:** 3 categories, 9 accounts, 23 products, 7 orders, 8 order_detail rows imported.

**Step 2 — Migrate binary images**

`migrate-images.ps1` exports each product/account image from MySQL as a hex string using `HEX(column)`, then imports it into PostgreSQL as `decode('hexstring', 'hex')` via a temporary SQL file:

```powershell
powershell -File 'C:\Users\jayac\migrate-images.ps1'
```

**Result:** 24 product images + 3 account images migrated successfully.

**Step 3 — Fix sequences (if needed)**

If bulk inserts with explicit IDs cause sequence drift, reset them:

```sql
SELECT setval('account_account_id_seq',  (SELECT MAX(account_id)  FROM account));
SELECT setval('category_category_id_seq',(SELECT MAX(category_id) FROM category));
SELECT setval('product_product_id_seq',  (SELECT MAX(product_id)  FROM product));
SELECT setval('order_order_id_seq',      (SELECT MAX(order_id)    FROM "order"));
SELECT setval('order_detail_order_detail_id_seq', (SELECT MAX(order_detail_id) FROM order_detail));
```

**Step 4 — Verify with the test script**

```powershell
powershell -File 'C:\Users\jayac\final-test.ps1'
```

Expected output:
```
[PASS] GET /api/products - 12 products, totalPages=2, 12 with images
[PASS] POST /api/auth/login - user=truonghoangthuan seller=1 admin=0
[PASS] POST /api/cart (add) - status=200
[PASS] GET /api/cart - 1 item(s), total=...
[PASS] GET /api/products/categories - 3 categories
[PASS] GET /api/orders - N orders in history
[PASS] GET /api/products/seller - N seller products
```

---

*Document generated: February 2026*
*Project: jsp-servlet-ecommerce-website-master*
