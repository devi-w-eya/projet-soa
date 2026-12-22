# projet-soa — Food Delivery Microservices Platform

A food-delivery backend built as a **Service-Oriented Architecture / microservices** system for a university SOA project. It deliberately mixes three different service-to-service communication styles — **REST**, **SOAP**, and **gRPC** — across eight Spring Boot services, fronted by a gateway and a plain HTML/JS frontend.

`Java 17` · `Spring Boot 3.3.5` · `Spring Cloud Gateway` · `Spring-WS` · `gRPC` · `PostgreSQL` · `Docker Compose`

## Table of contents

- [Architecture](#architecture)
- [Services](#services)
- [How an order actually flows](#how-an-order-actually-flows)
- [Contracts](#contracts)
- [Authentication](#authentication)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Running it locally](#running-it-locally)
- [API quick reference](#api-quick-reference)
- [Known gaps](#known-gaps)

## Architecture

```
                         ┌───────────────┐
      Browser (frontend) │   Gateway     │  :8088 → :8080 inside
      :5500 (static)     │ (Spring Cloud │  Routes by path, checks JWT,
            │            │   Gateway)    │  injects X-User-Id / X-User-Role
            ▼            └───────┬───────┘
      ┌─────────────────────────┼─────────────────────────┐
      ▼            ▼             ▼              ▼          ▼
  Auth Service  Catalogue    Order Service   Payment    (Order also talks
   :8081         :8082          :8083        :8084       directly to:)
  (JWT issuer)  (menus,      (orchestrates   (charges &      │
                restaurants)  the whole       refunds)        ├──► SOAP Service :8090
                               order flow)                    │    (POS / inventory,
                                   │                           │     REST adapter + raw SOAP)
                                   ├──────────────────────────►│
                                   │                           └──► Notification Service :8085
                                   └──► Matching Service :9090 (gRPC) / :8086
                                        (driver matching, ETA, live location stream)

                         All services with a database → PostgreSQL (one DB per service)
```

The **Gateway** is the only entry point a client ever talks to (`:8088`). Everything behind it is private to the Docker network. **Order Service** is the orchestrator: it is the only service that calls SOAP, gRPC, *and* REST to the other services, which makes it the center of the business logic.

## Services

| Service | Port | Protocol it exposes | Responsibility |
|---|---|---|---|
| **gateway** | 8088→8080 | REST (routing) | Single entry point, JWT validation, CORS, path-based routing to the other services |
| **auth-service** | 8081 | REST | Registration, login, JWT issuance, `/me`. Seeds one ADMIN account on startup |
| **catalogue-service** | 8082 | REST | Restaurants and menu items (CRUD), ownership checks for restaurant owners |
| **order-service** | 8083 | REST (+ SSE) | Creates and tracks orders; **orchestrates** calls to POS (SOAP), Matching (gRPC), Notification and Catalogue (REST) |
| **payment-service** | 8084 | REST | Charges and refunds for an order |
| **notification-service** | 8085 | REST | Stores/sends status notifications to customers |
| **matching-service** | 9090 (gRPC), 8086 | gRPC | Matches a driver to an order, computes ETA, streams live driver location |
| **soap-service** | 8090 | SOAP 1.1 + REST adapter | Mock restaurant POS/inventory system: menu, stock checks, push order to kitchen |
| **frontend** | static (served separately, e.g. `:5500`) | — | Plain HTML/CSS/JS client (customer, restaurant, and admin pages) |

Each REST service that owns data has its own PostgreSQL database (`auth_db`, `catalogue_db`, `order_db`, `payment_db`), created by `db-init/init-databases.sql` when Postgres first starts.

## How an order actually flows

This is the core of the system (`order-service`'s `OrderService.create()`):

1. Client `POST /api/v1/orders` (through the Gateway) → Order Service saves the order as `PENDING` and notifies the customer.
2. Order Service calls the **SOAP service** (via its REST adapter) to `checkStock` then `pushOrderToKitchen` at the restaurant's POS.
   - Fails (e.g. `STOCK_UNAVAILABLE`, `RESTAURANT_NOT_FOUND`) → order is **cancelled** and the customer is notified.
   - Succeeds → order becomes `CONFIRMED`.
3. Order Service asks **Catalogue** (REST) for the restaurant's location, then calls **Matching** (gRPC `matchDriver`) with the restaurant and delivery locations.
   - No driver available → order is **cancelled**.
   - Driver found → order becomes `MATCHED`, carrying `driverId` and ETA.
4. Later: `PATCH /api/v1/orders/{id}/status` moves the order through its remaining states, and `GET /api/v1/orders/{id}/tracking` opens a **Server-Sent Events** stream for live status/location updates.
5. **Payment** is a separate call (`POST /api/v1/payments`) tied to the order, with its own refund endpoint.

## Contracts

The `contracts/` module holds the interface definitions all services agree on, kept independent of any one service's code:

- **`contracts/grpc/src/main/proto/matching.proto`** — the gRPC contract for Matching Service: `matchDriver`, `computeETA` (unary), and `streamDriverLocation` (server streaming). Compiled to Java via the `contracts-grpc` Maven module, which every consumer depends on.
- **`contracts/xsd/pos.xsd`** — the SOAP/XML schema for the POS service (namespace `http://fooddelivery.com/pos`). The WSDL is **not hand-written** — Spring-WS generates it at runtime from this XSD (`http://soap-service:8090/ws/pos.wsdl`). Operations: `getMenu`, `checkStock`, `pushOrderToKitchen`. See `docs/pos-soap-contract.md` for the full contract, fault codes, and seed data.
- **`contracts/openapi/auth.yaml`** — OpenAPI spec for the Auth service (Swagger UI at `/swagger-ui.html` on that service). See `docs/auth-jwt.md` for the full JWT contract (claims, header forwarding by the Gateway, error shapes).

## Authentication

- JWT (HS256), issued by **auth-service**, validated by every downstream REST service that needs it (the Gateway validates it first, but services re-validate for defense in depth — same `JWT_SECRET` must be configured everywhere).
- Two roles: `CUSTOMER` (self-registered) and `ADMIN` (seeded once from `ADMIN_EMAIL` / `ADMIN_PASSWORD`, never created through the API).
- On a valid token, the Gateway forwards `X-User-Id` / `X-User-Role` headers to the downstream service (and strips any client-supplied versions of those headers first, so they can't be spoofed).
- Full details, including the error response shape, are in `docs/auth-jwt.md`.

## Tech stack

- **Java 17**, **Spring Boot 3.3.5** (multi-module Maven project, parent `pom.xml` at the repo root)
- **Spring Cloud Gateway** (routing/JWT), **Spring Data JPA** (persistence), **Spring-WS** (SOAP), **gRPC** via `grpc-spring-boot-starter`
- **PostgreSQL 16** (one logical database per service)
- **Docker Compose** for running the whole stack together
- **Plain HTML/CSS/JS** frontend (no framework) — talks to the Gateway over REST

## Project structure

```
projet-soa/
├── contracts/              # Shared interface definitions (no business logic)
│   ├── grpc/                  Matching service's .proto + generated Java
│   ├── openapi/                Auth service's OpenAPI spec
│   └── xsd/                    POS service's XML schema
├── services/
│   ├── gateway/              Entry point, routing, JWT check
│   ├── auth-service/         Registration/login/JWT
│   ├── catalogue-service/    Restaurants & menus
│   ├── order-service/        Order orchestration (REST + SOAP client + gRPC client)
│   ├── payment-service/      Charges & refunds
│   ├── notification-service/ Customer notifications
│   ├── matching-service/     Driver matching (gRPC server)
│   └── soap-service/         Mock POS (SOAP endpoint + REST adapter)
├── frontend/                # Static customer/restaurant/admin pages
├── docs/                    # Written contracts for auth/JWT and SOAP/POS
├── db-init/                 # Per-service database bootstrap SQL
├── docker-compose.yml        # Full stack: Postgres + all 8 services
├── .env.example              # Required environment variables (copy to .env)
└── pom.xml                   # Maven parent/aggregator (Java 17, Spring Boot 3.3.5)
```

## Running it locally

**Requirements:** Docker and Docker Compose. (For running a single service outside Docker: Java 17 and Maven, or just the bundled `./mvnw`.)

1. Copy the environment template and fill in real values:
   ```bash
   cp .env.example .env
   # edit .env: set DB_PASSWORD, JWT_SECRET (32+ chars), ADMIN_EMAIL, ADMIN_PASSWORD
   ```
2. Start everything:
   ```bash
   docker compose up --build
   ```
   This brings up Postgres first (with a healthcheck), then the SOAP service, then every other service, finishing with the Gateway (which waits on Auth, Order, and Payment to be healthy).
3. The **Gateway** is the only port you need: `http://localhost:8088`.
4. Open `frontend/index.html` (e.g. served on `:5500`, which is what CORS on the Gateway is configured for) to use the customer-facing pages, or `frontend/admin.html` / `frontend/restaurant.html` for the other roles.

Useful internal-only ports exposed for debugging: Auth `:8081` (Swagger UI at `/swagger-ui.html`), Catalogue `:8082`, Order `:8083`, Payment `:8084`, Notification `:8085`, Matching gRPC `:9090` / HTTP `:8086`, SOAP/POS `:8090` (WSDL at `/ws/pos.wsdl`).

## API quick reference

All paths below are reached through the Gateway at `http://localhost:8088`.

| Area | Endpoint |
|---|---|
| Auth | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `GET /api/v1/auth/me` |
| Catalogue | `GET/POST /api/v1/catalogue/restaurants`, `PUT/DELETE /api/v1/catalogue/restaurants/{id}`, `POST /api/v1/catalogue/restaurants/{id}/claim`, `GET /api/v1/catalogue/restaurants/{id}/menu`, `POST/PUT/DELETE /api/v1/catalogue/menu-items[/{id}]` |
| Orders | `POST /api/v1/orders`, `GET /api/v1/orders/{id}`, `PATCH /api/v1/orders/{id}/status`, `GET /api/v1/orders/{id}/tracking` (SSE), `GET /api/v1/orders` (restaurant view), `POST /api/v1/orders/{id}/handover` |
| Payments | `POST /api/v1/payments`, `GET /api/v1/payments/{orderId}`, `POST /api/v1/payments/{orderId}/refund` |

POS (SOAP + its REST adapter) and Matching (gRPC) are **internal-only** — Order Service is the sole caller; see `docs/pos-soap-contract.md` and `contracts/grpc/.../matching.proto` for their full contracts.

## Known gaps

- The SOAP/POS service has **no WS-Security** — it's internal-only and never exposed to clients today, but that's a real gap to close before it ever is.
- No refresh tokens for auth — tokens last 24h, after which the user logs in again.

---

*Academic SOA project (Faculty of Sciences of Monastir) demonstrating REST, SOAP, and gRPC interoperating within one system.*
