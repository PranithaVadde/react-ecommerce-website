# Deployment Guide

## Local Development (Windows)

### Prerequisites

| Tool | Version | Download |
|---|---|---|
| Java | 17 | [Eclipse Temurin](https://adoptium.net/) |
| Maven | 3.9+ | [maven.apache.org](https://maven.apache.org/download.cgi) |
| Node.js | 18+ | [nodejs.org](https://nodejs.org/) |
| PostgreSQL | 17 | [enterprisedb.com](https://www.enterprisedb.com/downloads/postgres-postgresql-downloads) |

---

### Step 1 — Clone

```powershell
git clone https://github.com/PranithaVadde/react-ecommerce-website.git
cd react-ecommerce-website
```

---

### Step 2 — Database Setup

Run once to create the database and load all products, users, orders, and images:

```powershell
powershell -File database/setup-database.ps1
```

Connects to `localhost:5432` with `postgres/postgres` by default.
Custom credentials:

```powershell
powershell -File database/setup-database.ps1 -User myuser -Password mypass -Port 5433
```

If `psql` is not detected automatically:

```powershell
powershell -File database/setup-database.ps1 -PsqlPath "C:\Program Files\PostgreSQL\17\bin\psql.exe"
```

---

### Step 3 — Configure Database Connection

Edit `src/main/resources/application.properties` if your PostgreSQL credentials differ:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
server.port=8080
```

---

### Step 4 — Start Backend

```powershell
mvn spring-boot:run
```

If Java/Maven are not on PATH:

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-17'
$env:PATH = "C:\path\to\maven\bin;$env:JAVA_HOME\bin;$env:PATH"
mvn spring-boot:run
```

Wait for: `Started EcommerceApplication on port 8080`

---

### Step 5 — Start Frontend

Open a second terminal:

```powershell
cd frontend
npm install        # first time only
npm run dev
```

Wait for: `Local: http://localhost:5173`

---

### Step 6 — Open Browser

```
http://localhost:5173
```

#### Default Accounts

| Username | Password | Role |
|---|---|---|
| `truonghoangthuan` | `12345` | Seller + Admin |
| `truonghoangthuan4` | `12345` | Seller |
| `truonghoangthuan3` | `12345` | Customer |

---

### Troubleshooting

| Problem | Fix |
|---|---|
| `psql not found` | Pass `-PsqlPath` to setup script |
| Port 8080 in use | `netstat -ano \| findstr :8080` → `taskkill /PID <n> /F` |
| Port 5173 in use | `netstat -ano \| findstr :5173` → `taskkill /PID <n> /F` |
| `mvn: command not found` | Add Maven `bin/` to PATH |
| 401 on all API calls | Ensure backend is running on `:8080` before opening frontend |
| Database already exists | Setup script skips creation — safe to re-run |

---

## Docker Deployment

### docker-compose.yml

Create this file at the project root:

```yaml
version: '3.8'

services:
  db:
    image: postgres:17
    container_name: ecommerce-db
    environment:
      POSTGRES_DB: ecommerce
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - ./database/schema.sql:/docker-entrypoint-initdb.d/01-schema.sql
      - ./database/ecommerce-seed.sql:/docker-entrypoint-initdb.d/02-seed.sql
      - pgdata:/var/lib/postgresql/data

  backend:
    build:
      context: .
      dockerfile: Dockerfile.backend
    container_name: ecommerce-backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/ecommerce
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
    depends_on:
      - db

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile.frontend
    container_name: ecommerce-frontend
    ports:
      - "5173:80"
    depends_on:
      - backend

volumes:
  pgdata:
```

### Dockerfile.backend

Create at project root:

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && mvn package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Dockerfile.frontend

Create inside `frontend/`:

```dockerfile
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

### nginx.conf

Create inside `frontend/`:

```nginx
server {
    listen 80;

    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://backend:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### Run with Docker

```bash
docker compose up --build
```

Open: `http://localhost:5173`

---

## Running Tests

```powershell
mvn test
```

Test results are saved to `target/surefire-reports/`.

To run a specific test class:

```powershell
mvn test -Dtest=AuthControllerTest
mvn test -Dtest=CartControllerTest
mvn test -Dtest=ProductControllerTest
mvn test -Dtest=OrderControllerTest
```

---

## Production Build

### Backend JAR

```powershell
mvn package -DskipTests
java -jar target/ecommerce-1.0-SNAPSHOT.jar
```

### Frontend Static Build

```powershell
cd frontend
npm run build
```

Output goes to `frontend/dist/` — serve with any static file server or Nginx.

> For production, update `frontend/vite.config.js` proxy target to point to your actual backend URL instead of `localhost:8080`.
