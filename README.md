# React E-Commerce Website

A full-stack e-commerce application with a **Spring Boot 3 REST API** backend, **React 19 + Vite** frontend, and **PostgreSQL 17** database.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3, Java 17, Spring JDBC |
| Frontend | React 19, Vite 7, React Router v7, Axios |
| Database | PostgreSQL 17 |
| Auth | Session-based (HttpSession + cookies) |

---

## Project Structure

```
├── src/                          # Spring Boot backend
│   └── main/java/com/ecommerce/
│       ├── config/               # CORS + auth interceptor
│       ├── control/api/          # 5 REST controllers
│       ├── dao/                  # JDBC DAOs
│       ├── entity/               # Data models
│       └── database/             # DB connection helper
├── frontend/                     # React 19 + Vite SPA
│   └── src/
│       ├── pages/                # 16 page components
│       ├── components/           # Header, Footer, ProductCard, ProtectedRoute
│       ├── context/              # AuthContext, CartContext
│       └── services/             # Axios API service layer
├── database/
│   ├── schema.sql                # PostgreSQL table definitions
│   ├── ecommerce-seed.sql        # Full data dump (products + images + orders)
│   └── setup-database.ps1        # One-command DB setup script
└── pom.xml
```

---

## Prerequisites

- **Java 17** — [Eclipse Temurin](https://adoptium.net/)
- **Maven 3.9+** — [Download](https://maven.apache.org/download.cgi)
- **Node.js 18+** — [Download](https://nodejs.org/)
- **PostgreSQL 17** — [Download](https://www.enterprisedb.com/downloads/postgres-postgresql-downloads)

---

## Setup

### 1. Database

Run once to create the database and load all seed data (products, users, orders, images):

```powershell
powershell -File database/setup-database.ps1
```

The script auto-detects `psql` and connects to `localhost:5432` with `postgres/postgres`.
To use different credentials:

```powershell
powershell -File database/setup-database.ps1 -User myuser -Password mypass
```

### 2. Backend

```powershell
mvn spring-boot:run
```

Starts at **http://localhost:8080**

> If Java/Maven are not on your PATH, set them first:
> ```powershell
> $env:JAVA_HOME = 'C:\path\to\jdk17'
> $env:PATH = "C:\path\to\maven\bin;$env:JAVA_HOME\bin;$env:PATH"
> ```

### 3. Frontend

```powershell
cd frontend
npm install      # first time only
npm run dev
```

Starts at **http://localhost:5173** — all `/api` calls are proxied to `:8080`.

---

## API Endpoints

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/login` | — | Login |
| `POST` | `/api/auth/logout` | — | Logout |
| `POST` | `/api/auth/register` | — | Register |
| `GET` | `/api/auth/me` | — | Current session |
| `GET` | `/api/products` | — | Paginated products (`?page=&keyword=&categoryId=`) |
| `GET` | `/api/products/{id}` | — | Single product |
| `GET` | `/api/products/seller` | ✓ | Seller's products |
| `POST` | `/api/products/seller` | ✓ | Add product |
| `PUT` | `/api/products/seller/{id}` | ✓ | Edit product |
| `DELETE` | `/api/products/seller/{id}` | ✓ | Delete product |
| `GET` | `/api/cart` | ✓ | View cart |
| `POST` | `/api/cart` | ✓ | Add to cart |
| `DELETE` | `/api/cart/{productId}` | ✓ | Remove from cart |
| `POST` | `/api/orders` | ✓ | Checkout |
| `GET` | `/api/orders` | ✓ | Order history |
| `GET` | `/api/orders/{id}` | ✓ | Order detail |
| `GET` | `/api/orders/seller` | ✓ | Seller order management |
| `GET` | `/api/profile` | ✓ | View profile |
| `PUT` | `/api/profile` | ✓ | Update profile |

---

## Default Accounts

| Username | Password | Role |
|---|---|---|
| `truonghoangthuan` | `12345` | Seller + Admin |
| `truonghoangthuan4` | `12345` | Seller |
| `truonghoangthuan3` | `12345` | Customer |

---

## Database Configuration

`src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
server.port=8080
```
