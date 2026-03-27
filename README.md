# 🍕 SyrveDelivery Platform

> A production-grade, cloud-native food delivery system built on top of the **Syrve POS API**.  
> Microservices architecture · Spring Boot 3 · Kubernetes · AI-powered analytics · React frontend

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?logo=spring)](https://spring.io/projects/spring-boot)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-K8s-blue?logo=kubernetes)](https://kubernetes.io/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)](https://www.postgresql.org/)
[![React](https://img.shields.io/badge/React-18-61DAFB?logo=react)](https://react.dev/)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Architecture](#-architecture)
- [Services](#-services)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [API Documentation](#-api-documentation)
- [Roadmap](#-roadmap)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🌟 Overview

**SyrveDelivery** is a full-stack, portfolio-grade delivery management platform that integrates with the [Syrve POS API](https://api-eu.syrve.live/docs). It is designed as a learning project for junior-to-mid Java developers who want to master enterprise technologies including microservices, Kubernetes, AI integration, and event-driven architecture.

### Key Capabilities

| Capability | Description |
|---|---|
| 🛒 **Order Management** | Full order lifecycle via Syrve API integration |
| 🚴 **Delivery Tracking** | Real-time courier tracking with WebSocket updates |
| 🤖 **AI Analytics** | Natural language insights powered by OpenAI / Ollama |
| 📊 **Admin Dashboard** | Statistics, heatmaps, revenue charts via React |
| 👤 **Customer App** | React web app for browsing menus and placing orders |
| 🔐 **Auth & RBAC** | JWT-based auth with roles: CUSTOMER, COURIER, MANAGER, ADMIN |

---

## 🏗️ Architecture

```
                          ┌────────────────────────────────┐
                          │        React Frontend           │
                          │  (Customer App + Admin Panel)   │
                          └───────────────┬────────────────┘
                                          │ HTTPS
                          ┌───────────────▼────────────────┐
                          │     API Gateway                 │
                          │  (Spring Cloud Gateway)         │
                          │  Rate limiting · Auth filter    │
                          └──┬──────┬──────┬──────┬────────┘
                             │      │      │      │
              ┌──────────────▼─┐ ┌──▼───┐ │  ┌───▼───────────┐
              │  Auth Service  │ │ User │ │  │ Notification  │
              │  JWT + Spring  │ │ Svc  │ │  │   Service     │
              │  Security      │ │      │ │  │ (Email/Push)  │
              └────────────────┘ └──────┘ │  └───────────────┘
                                          │
              ┌───────────────────────────▼───────────────────┐
              │                Core Services                   │
              │                                               │
              │  ┌─────────────┐  ┌─────────────┐            │
              │  │   Order     │  │  Delivery   │            │
              │  │   Service   │  │   Service   │            │
              │  │             │  │  (WebSocket)│            │
              │  └──────┬──────┘  └──────┬──────┘            │
              │         │                │                    │
              │  ┌──────▼──────┐  ┌──────▼──────┐            │
              │  │   Menu      │  │  Analytics  │            │
              │  │   Service   │  │  + AI Svc   │            │
              │  │  (Syrve)    │  │ (OpenAI/    │            │
              │  └─────────────┘  │  Ollama)    │            │
              │                   └─────────────┘            │
              └───────────────────────────────────────────────┘
                                    │
              ┌─────────────────────▼──────────────────────┐
              │           Infrastructure Layer              │
              │                                            │
              │  ┌──────────┐  ┌───────┐  ┌────────────┐  │
              │  │  Kafka   │  │ Redis │  │PostgreSQL  │  │
              │  │ (Events) │  │(Cache)│  │(per-svc DB)│  │
              │  └──────────┘  └───────┘  └────────────┘  │
              └────────────────────────────────────────────┘
                                    │
              ┌─────────────────────▼──────────────────────┐
              │         Kubernetes Cluster (K8s)            │
              │  Deployments · Services · Ingress           │
              │  ConfigMaps · Secrets · HPA                 │
              └────────────────────────────────────────────┘
```

### Design Principles

- **Database per Service** — each microservice owns its PostgreSQL schema
- **Event-Driven** — services communicate via Kafka topics (no direct service-to-service HTTP for mutations)
- **API-First** — every service exposes OpenAPI 3.0 documentation
- **12-Factor App** — config via environment variables, stateless services
- **Fail Fast** — circuit breakers (Resilience4j) on all external calls including Syrve API

---

## 🧩 Services

### 1. `api-gateway`
Spring Cloud Gateway acting as the single entry point. Handles routing, JWT validation, rate limiting (Redis), and request logging.

### 2. `auth-service`
Manages registration, login, token refresh, and logout. Issues JWT access tokens + refresh tokens. Roles: `CUSTOMER`, `COURIER`, `MANAGER`, `ADMIN`.

### 3. `user-service`
CRUD for user profiles, address book, preferences, and courier profiles (vehicle type, availability).

### 4. `menu-service`
Pulls and caches the menu from Syrve API. Handles categories, items, modifiers, prices, and allergen info. Scheduled sync with Syrve.

### 5. `order-service` ⭐
The heart of the system. Creates orders in Syrve, tracks status transitions, handles payment events, and publishes order events to Kafka.

**Order lifecycle:**
```
DRAFT → CONFIRMED → PREPARING → READY → PICKED_UP → DELIVERED
                                                  ↘ CANCELLED
```

### 6. `delivery-service`
Assigns couriers to orders, tracks real-time GPS via WebSocket, estimates ETAs. Consumes order events from Kafka.

### 7. `notification-service`
Listens to Kafka events and sends email (Spring Mail), push notifications (FCM), and in-app alerts.

### 8. `analytics-service` 🤖
Aggregates business data — revenue, order volumes, popular items, peak hours. Exposes REST endpoints for dashboards and a `/chat` endpoint powered by Spring AI (OpenAI in prod, Ollama in dev).

---

## 🛠️ Tech Stack

### Backend

| Technology | Version | Purpose |
|---|---|---|
| **Java** | 21 (LTS) | Language — virtual threads, records, sealed classes |
| **Spring Boot** | 3.3.x | Application framework |
| **Spring Cloud Gateway** | 2023.x | API Gateway, routing, filters |
| **Spring Security** | 6.x | Authentication & authorization |
| **Spring Data JPA** | 3.x | ORM with Hibernate |
| **Spring AI** | 1.x | OpenAI & Ollama integration |
| **Spring WebFlux** | 3.x | Reactive streams for WebSocket |
| **MapStruct** | 1.5.x | Compile-time DTO ↔ Entity mapping |
| **Flyway** | 10.x | Database schema migrations |
| **Kafka** | 3.7.x | Async event streaming between services |
| **Redis** | 7.x | Caching, rate limiting, session storage |
| **PostgreSQL** | 16 | Primary relational database |
| **Resilience4j** | 2.x | Circuit breaker, retry, rate limiter |
| **Springdoc OpenAPI** | 2.x | Swagger UI / OpenAPI 3.0 docs |
| **Lombok** | 1.18.x | Boilerplate reduction |
| **JUnit 5** | 5.x | Unit testing |
| **Mockito** | 5.x | Mocking in tests |
| **Testcontainers** | 1.19.x | Integration tests with real Docker containers |

### Frontend

| Technology | Purpose |
|---|---|
| **React 18** | Customer app + Admin dashboard (single repo, two apps) |
| **TypeScript** | Type safety |
| **TanStack Query** | Server state management, caching |
| **Zustand** | Client state management |
| **React Router v6** | Routing |
| **Axios** | HTTP client |
| **Recharts** | Analytics charts |
| **Tailwind CSS** | Styling |
| **shadcn/ui** | Component library |
| **WebSocket (native)** | Real-time delivery tracking |

### Infrastructure & DevOps

| Technology | Purpose |
|---|---|
| **Docker** | Containerization of each service |
| **Docker Compose** | Local development orchestration |
| **Kubernetes (K8s)** | Production orchestration |
| **Helm** | K8s package manager — charts per service |
| **Ingress-NGINX** | K8s ingress controller |
| **Cert-Manager** | TLS certificates (Let's Encrypt) |
| **Prometheus + Grafana** | Metrics & monitoring |
| **ELK Stack** | Centralized logging (Elasticsearch, Logstash, Kibana) |
| **GitHub Actions** | CI/CD pipelines |
| **Maven** | Build tool & dependency management |

---

## 📁 Project Structure

```
syrve-delivery/
│
├── infrastructure/                  # K8s manifests & Helm charts
│   ├── k8s/
│   │   ├── namespaces/
│   │   ├── configmaps/
│   │   ├── secrets/                 # (gitignored, use Sealed Secrets)
│   │   └── deployments/
│   ├── helm/
│   │   ├── api-gateway/
│   │   ├── order-service/
│   │   └── ...
│   └── docker-compose.yml           # Local dev environment
│
├── services/
│   ├── api-gateway/
│   │   ├── src/main/java/com/syrvedelivery/gateway/
│   │   │   ├── config/              # Route config, security filter
│   │   │   ├── filter/              # JWT validation filter
│   │   │   └── GatewayApplication.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── auth-service/
│   │   ├── src/main/java/com/syrvedelivery/auth/
│   │   │   ├── controller/          # AuthController (login, register, refresh)
│   │   │   ├── service/             # AuthService, JwtService
│   │   │   ├── domain/
│   │   │   │   ├── entity/          # User, RefreshToken
│   │   │   │   └── dto/             # LoginRequest, TokenResponse ...
│   │   │   ├── mapper/              # MapStruct mappers
│   │   │   ├── repository/
│   │   │   ├── security/            # SecurityConfig, UserDetailsServiceImpl
│   │   │   └── AuthServiceApplication.java
│   │   ├── src/main/resources/
│   │   │   ├── application.yml
│   │   │   └── db/migration/        # Flyway SQL scripts
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── user-service/
│   ├── menu-service/
│   ├── order-service/
│   ├── delivery-service/
│   ├── notification-service/
│   └── analytics-service/
│
├── frontend/
│   ├── customer-app/                # React app for end users
│   │   ├── src/
│   │   │   ├── components/
│   │   │   ├── pages/
│   │   │   ├── hooks/
│   │   │   ├── store/               # Zustand stores
│   │   │   └── api/                 # Axios clients per service
│   │   └── package.json
│   │
│   └── admin-panel/                 # React app for managers/admins
│       ├── src/
│       │   ├── components/
│       │   │   ├── charts/          # Recharts wrappers
│       │   │   └── tables/
│       │   ├── pages/
│       │   │   ├── Dashboard.tsx
│       │   │   ├── Orders.tsx
│       │   │   ├── Analytics.tsx
│       │   │   └── AIChat.tsx       # Natural language analytics
│       │   └── api/
│       └── package.json
│
├── shared/                          # Shared library (Maven module)
│   ├── src/main/java/com/syrvedelivery/shared/
│   │   ├── event/                   # Kafka event DTOs
│   │   │   ├── OrderCreatedEvent.java
│   │   │   ├── OrderStatusChangedEvent.java
│   │   │   └── DeliveryAssignedEvent.java
│   │   ├── exception/               # Common exceptions
│   │   └── dto/                     # Shared DTOs
│   └── pom.xml
│
├── .github/
│   └── workflows/
│       ├── ci.yml                   # Build + test on PR
│       └── cd.yml                   # Deploy to K8s on merge to main
│
├── docs/
│   ├── architecture/
│   ├── api/
│   └── adr/                         # Architecture Decision Records
│
├── pom.xml                          # Parent POM (multi-module Maven)
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version | Install |
|---|---|---|
| Java JDK | 21 | [sdkman.io](https://sdkman.io/) |
| Maven | 3.9+ | [maven.apache.org](https://maven.apache.org/) |
| Docker | 24+ | [docker.com](https://www.docker.com/) |
| Docker Compose | 2.x | Bundled with Docker Desktop |
| Node.js | 20 LTS | [nodejs.org](https://nodejs.org/) |
| kubectl | 1.29+ | [kubernetes.io](https://kubernetes.io/docs/tasks/tools/) |
| Helm | 3.x | [helm.sh](https://helm.sh/) |

### 1. Clone the repository

```bash
git clone https://github.com/your-username/syrve-delivery.git
cd syrve-delivery
```

### 2. Configure environment variables

```bash
cp .env.example .env
# Edit .env and add your Syrve API key and OpenAI key
```

```env
SYRVE_API_URL=https://api-eu.syrve.live
SYRVE_API_KEY=your_syrve_api_key_here
OPENAI_API_KEY=your_openai_api_key_here
JWT_SECRET=your_jwt_secret_256_bit
```

### 3. Start local infrastructure

```bash
# Starts PostgreSQL (per-service), Kafka, Zookeeper, Redis, Mailhog
docker compose up -d
```

### 4. Build all services

```bash
mvn clean install -DskipTests
```

### 5. Run a specific service (e.g., auth-service)

```bash
cd services/auth-service
mvn spring-boot:run
```

### 6. Start the frontend

```bash
cd frontend/customer-app
npm install && npm run dev
# → http://localhost:5173

cd frontend/admin-panel
npm install && npm run dev
# → http://localhost:5174
```

### 7. Access Swagger UI

| Service | URL |
|---|---|
| Auth Service | http://localhost:8081/swagger-ui.html |
| Order Service | http://localhost:8082/swagger-ui.html |
| Analytics Service | http://localhost:8085/swagger-ui.html |

---

## 📖 API Documentation

All services expose OpenAPI 3.0 docs via Springdoc. The API Gateway aggregates them at:

```
http://localhost:8080/swagger-ui.html
```

### Key Endpoints

```
POST   /api/v1/auth/register          Register new user
POST   /api/v1/auth/login             Login, get JWT
POST   /api/v1/auth/refresh           Refresh access token

GET    /api/v1/menu/categories        List menu categories
GET    /api/v1/menu/items             List menu items (filterable)

POST   /api/v1/orders                 Create order (syncs with Syrve)
GET    /api/v1/orders/{id}            Get order details
GET    /api/v1/orders/my              Get current user's orders
PATCH  /api/v1/orders/{id}/cancel     Cancel order

GET    /api/v1/delivery/{orderId}     Get delivery status
WS     /ws/delivery/{orderId}         Real-time delivery tracking

GET    /api/v1/analytics/dashboard    Admin dashboard stats
GET    /api/v1/analytics/revenue      Revenue over time
POST   /api/v1/analytics/chat         AI natural language query
```

---

## 📊 Roadmap

### ✅ Phase 0 — Foundation (Week 1–2)
- [ ] Initialize multi-module Maven project structure
- [ ] Set up Docker Compose with PostgreSQL, Kafka, Redis
- [ ] Create `shared` library with Kafka event DTOs
- [ ] Configure GitHub repository, branching strategy (GitFlow)
- [ ] Set up GitHub Actions CI (build + lint)

### 🔨 Phase 1 — Auth & Users (Week 3–4)
- [ ] `auth-service`: Register, login, JWT issue/refresh/revoke
- [ ] `user-service`: Profile CRUD, address book
- [ ] Role-based access control (CUSTOMER, COURIER, MANAGER, ADMIN)
- [ ] MapStruct mappers for User DTOs
- [ ] Flyway migrations for auth and user schemas
- [ ] Unit tests (JUnit 5 + Mockito) for auth logic
- [ ] Swagger UI configured

### 🍽️ Phase 2 — Menu & Syrve Integration (Week 5–6)
- [ ] `menu-service`: Connect to Syrve API, fetch organizations
- [ ] Pull and cache menu (categories, items, modifiers)
- [ ] Scheduled sync job (Spring `@Scheduled`)
- [ ] Redis caching layer for menu data
- [ ] Integration tests with Testcontainers (PostgreSQL + Redis)

### 🛒 Phase 3 — Orders (Week 7–9)
- [ ] `order-service`: Full order creation flow via Syrve API
- [ ] Order status state machine
- [ ] Kafka producer: publish `OrderCreatedEvent`, `OrderStatusChangedEvent`
- [ ] Resilience4j circuit breaker on Syrve API calls
- [ ] REST endpoints for order management
- [ ] Full integration test suite

### 🚴 Phase 4 — Delivery Tracking (Week 10–11)
- [ ] `delivery-service`: Courier assignment logic
- [ ] WebSocket endpoint for real-time GPS updates
- [ ] Kafka consumer for order events
- [ ] ETA calculation
- [ ] `notification-service`: Email + in-app notifications via Kafka

### 📊 Phase 5 — Analytics & AI (Week 12–15)
- [ ] `analytics-service`: Aggregate metrics from order/delivery data
- [ ] Revenue, order volume, popular items, peak hours APIs
- [ ] Spring AI integration with OpenAI (prod profile)
- [ ] Ollama integration (dev profile via `@Profile("dev")`)
- [ ] `/chat` endpoint: natural language → SQL via AI → JSON response
- [ ] Admin dashboard charts (React + Recharts)

### 🌐 Phase 6 — Frontend (Week 14–17, parallel)
- [ ] Customer app: menu browse, cart, checkout, order tracking
- [ ] Admin panel: dashboard, order management, analytics, AI chat
- [ ] WebSocket integration for real-time tracking map
- [ ] Auth flows (login/register/refresh)
- [ ] Responsive design with Tailwind + shadcn/ui

### ☸️ Phase 7 — Kubernetes & Production (Week 18–22)
- [ ] `api-gateway` service setup
- [ ] Dockerfiles for all services (multi-stage builds)
- [ ] Helm charts per service
- [ ] K8s Deployments, Services, ConfigMaps, Ingress
- [ ] Horizontal Pod Autoscaler (HPA) configuration
- [ ] Cert-Manager + TLS
- [ ] GitHub Actions CD pipeline → K8s cluster
- [ ] Prometheus + Grafana monitoring stack
- [ ] ELK stack for centralized logging

### 🏁 Phase 8 — Polish & Portfolio (Week 23–26)
- [ ] Architecture Decision Records (ADRs) in `/docs/adr`
- [ ] Load testing (k6 or Gatling)
- [ ] Security audit (OWASP checklist)
- [ ] Performance tuning (DB indexes, query optimization)
- [ ] Video demo recording
- [ ] Portfolio write-up / blog post

---

## 🧪 Testing Strategy

```
Unit Tests        → JUnit 5 + Mockito        (service layer, mappers, validators)
Integration Tests → Testcontainers           (DB, Kafka, Redis — real containers)
API Tests         → MockMvc / WebTestClient  (controller layer)
Contract Tests    → Spring Cloud Contract    (between microservices)
E2E Tests         → Playwright               (frontend critical paths)
Load Tests        → k6                       (order creation endpoint)
```

**Coverage target:** minimum 70% line coverage per service, enforced in CI via JaCoCo.

---

## 🔐 Security

- JWT access tokens (15 min expiry) + refresh tokens (7 days)
- All tokens stored in HttpOnly cookies on the frontend
- Refresh tokens hashed in DB (BCrypt)
- API Gateway validates JWT signature on every request
- Syrve API key stored as K8s Secret (never in code or `.env` committed)
- HTTPS enforced via Cert-Manager in K8s
- Rate limiting at gateway layer (Redis token bucket)
- SQL injection prevention via JPA parameterized queries

---

## 🤝 Contributing

This is a portfolio/learning project. Contributions and suggestions are welcome!

1. Fork the repository
2. Create your feature branch: `git checkout -b feature/add-courier-ratings`
3. Commit following [Conventional Commits](https://www.conventionalcommits.org/): `feat: add courier rating endpoint`
4. Push and open a Pull Request

---

## 📚 Learning Resources

As you build each phase, these resources will help:

| Topic | Resource |
|---|---|
| Spring Boot 3 | [spring.io/guides](https://spring.io/guides) |
| Microservices patterns | _"Microservices Patterns"_ — Chris Richardson |
| Kafka fundamentals | [kafka.apache.org/documentation](https://kafka.apache.org/documentation/) |
| Kubernetes basics | [kubernetes.io/docs/tutorials](https://kubernetes.io/docs/tutorials/) |
| Spring AI | [docs.spring.io/spring-ai](https://docs.spring.io/spring-ai/reference/) |
| MapStruct | [mapstruct.org/documentation](https://mapstruct.org/documentation/stable/reference/html/) |
| Testcontainers | [testcontainers.com/guides](https://testcontainers.com/guides/) |
| System design | [github.com/donnemartin/system-design-primer](https://github.com/donnemartin/system-design-primer) |

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

---

<p align="center">Built with ❤️ as a Java portfolio project · Powered by Syrve API</p>
