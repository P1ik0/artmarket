# 🎨 ArtMarket

> A freelance marketplace connecting clients with digital artists — commission artwork, track work-in-progress stages, and collaborate in real time.

## 🔗 https://artmarket-production.up.railway.app

[![Live Demo](https://img.shields.io/badge/Live%20Demo-artmarket--production.up.railway.app-blueviolet?logo=railway&logoColor=white&style=for-the-badge)](https://artmarket-production.up.railway.app)

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Liquibase](https://img.shields.io/badge/Liquibase-migrations-red)](https://www.liquibase.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## ✨ Features

- 🔐 **JWT Authentication** — stateless register/login with role-based access (CLIENT / ARTIST)
- 🎨 **Artist Profiles** — portfolio gallery, service catalogue, pricing tiers, availability slots, and terms of service
- 📋 **Order Management** — full commission lifecycle powered by the **Strategy pattern** for safe status transitions
- 🖼️ **WIP Stages** — artists upload work-in-progress checkpoints; clients review and approve before final delivery
- ⚡ **Quick Orders** — lightweight one-click commission requests for simple jobs
- 💬 **Chat** — per-order messaging with image attachment support
- 🔔 **Notifications** — in-app alert feed for all order events, built on the **Observer pattern**
- ⭐ **Reviews & Ratings** — clients rate artists after completed commissions
- 🧩 **Service Extras** — optional add-on items that clients can attach to an order
- ❤️ **Favorites** — clients bookmark artists for quick access
- 📁 **File Uploads** — secure upload / download for reference images and result files (up to 100 MB)
- 📊 **Swagger UI** — interactive API explorer, always in sync with the code
- 🗄️ **Liquibase Migrations** — 31 versioned changelogs with realistic seeded data

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.4.1 |
| Security | Spring Security 6 + JWT (jjwt 0.12.3) |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL 15 |
| Migrations | Liquibase |
| API Docs | SpringDoc OpenAPI 2.7.0 (Swagger UI) |
| Frontend | Vanilla JS + Bootstrap 5 (CDN) |
| Build | Maven (Maven Wrapper included) |
| Containerisation | Docker + Docker Compose |
| Dev DB | H2 in-memory (PostgreSQL compatibility mode) |

### Design Patterns

| Pattern | Location | Purpose |
|---|---|---|
| **Strategy** | `com.artmarket.strategy` | One strategy class per `OrderStatus` defines which transitions are allowed; `OrderStatusContext` resolves the right one at runtime — Open/Closed Principle |
| **Observer** | `com.artmarket.observer` | `OrderEventPublisher` fans out status-change events to all `OrderStatusObserver` beans (e.g. `StatusChangeLogger`); new listeners require zero changes to existing code |
| **DTO / Mapper** | `dto/`, `mapper/` | All API boundaries use request/response DTOs — JPA entities are never serialised directly |

---

## 🌐 Live Demo

| URL | Description |
|---|---|
| https://artmarket-production.up.railway.app | App |
| https://artmarket-production.up.railway.app/swagger-ui.html | Swagger UI |

Demo accounts — see [Demo Accounts](#-demo-accounts) section below.

---

## 🚀 How to Run

### Option 1 — Docker Compose (zero setup)

```bash
git clone https://github.com/YOUR_USERNAME/artmarket.git
cd artmarket
docker-compose up --build
```

| URL | Description |
|---|---|
| http://localhost:8080 | App |
| http://localhost:8080/swagger-ui.html | Swagger UI |

### Option 2 — Local dev with H2 (no Docker needed)

**Requirements:** Java 21

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

| URL | Description |
|---|---|
| http://localhost:8080 | App |
| http://localhost:8080/h2-console | H2 console (`jdbc:h2:mem:artmarket`) |

### Option 3 — Local dev with PostgreSQL

```bash
# 1. Start only the database container
docker-compose up db -d

# 2. Configure environment
cp .env.example .env   # then edit .env with your values

# 3. Run
./mvnw spring-boot:run
```

---

## 📖 API Documentation

Swagger UI (interactive): **http://localhost:8080/swagger-ui.html**  
Raw OpenAPI JSON: **http://localhost:8080/api-docs**

### Endpoint Overview

| Group | Method | Path |
|---|---|---|
| Auth | POST | `/api/auth/register`, `/api/auth/login`, `GET /api/auth/me` |
| Artist Catalog | GET | `/api/artists`, `/api/artists/{id}`, `/api/artists/{id}/portfolio` |
| Artist Management | PUT/POST/DELETE | `/api/artist/profile`, `/api/artist/services`, `/api/artist/portfolio` |
| Orders | GET/POST/PATCH | `/api/orders`, `/api/orders/{id}`, `/api/orders/{id}/status` |
| WIP Stages | GET/POST/PATCH | `/api/orders/{id}/wip` |
| Chat | GET/POST | `/api/orders/{id}/messages` |
| Quick Orders | GET/POST/PATCH | `/api/quick-orders` |
| Notifications | GET/PATCH | `/api/notifications` |
| Reviews | POST | `/api/orders/{id}/review` |
| Favorites | GET/POST/DELETE | `/api/favorites` |
| File Upload | POST | `/api/files/upload` |

---

## 📁 Project Structure

```
artmarket/
├── src/
│   ├── main/
│   │   ├── java/com/artmarket/
│   │   │   ├── config/          # SecurityConfig, OpenApiConfig, WebConfig
│   │   │   ├── controller/      # 10 REST controllers
│   │   │   ├── dto/
│   │   │   │   ├── request/     # @Valid-annotated input DTOs
│   │   │   │   └── response/    # Output DTOs (no entity exposure)
│   │   │   ├── entity/          # JPA entities + enums
│   │   │   ├── exception/       # Custom exceptions + GlobalExceptionHandler
│   │   │   ├── mapper/          # Entity ↔ DTO mappers
│   │   │   ├── observer/        # Observer pattern (order status events)
│   │   │   ├── repository/      # Spring Data JPA repositories
│   │   │   ├── security/        # JWT filter, JwtUtils, UserDetailsImpl
│   │   │   ├── service/         # Service interfaces (one per domain)
│   │   │   │   └── impl/        # Service implementations
│   │   │   └── strategy/        # Strategy pattern (order status transitions)
│   │   └── resources/
│   │       ├── db/changelog/    # 31 Liquibase changelogs + seed data
│   │       ├── static/          # Frontend HTML / CSS / JS
│   │       ├── application.yaml
│   │       └── application-dev.yaml
│   └── test/
├── uploads/                     # Uploaded files (git-ignored, folder kept)
├── Dockerfile
├── docker-compose.yml
├── .env.example
└── pom.xml
```

---

## 🗄️ Database Schema (key tables)

| Table | Description |
|---|---|
| `users` | Accounts with role (CLIENT / ARTIST) |
| `artist_profiles` | Extended profiles, slots, TOS, payment methods |
| `services` | Commission services with pricing |
| `service_extras` | Optional add-ons per service |
| `orders` | Commission orders with full status machine |
| `order_wip_stages` | Work-in-progress milestones |
| `chat_messages` | Per-order messaging thread |
| `reviews` | Post-completion ratings |
| `notifications` | In-app alert feed |
| `favorites` | Bookmarked artists |
| `quick_order_requests` | Lightweight commission requests |
| `service_templates` | Reusable service presets |

---

## 👤 Demo Accounts

Seeded automatically when running with Liquibase (Docker or PostgreSQL mode):

| Role | Email | Password |
|---|---|---|
| Client | `demo.client@artmarket.test` | `password123` |
| Artist | `luna@artmarket.test` | `password123` |
| Artist | `viktor@artmarket.test` | `password123` |

---

## 🤝 Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for branch conventions, commit format, and PR checklist.

---

## 📄 License

[MIT](LICENSE) © 2026 Stella Demchenko
