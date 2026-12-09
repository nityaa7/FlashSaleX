# FlashSaleX

**High-Concurrency Distributed Inventory & Order Engine**

FlashSaleX is a portfolio project that demonstrates a flash-sale checkout workflow where many customers compete for limited inventory. It is a local demo and learning system, not a production payment platform.

## Technology stack

- Java 21, Spring Boot 3.4.5, Maven
- Spring Cloud Gateway
- Apache Kafka (event-driven order/payment workflow)
- Redis Lua scripts (atomic inventory reservation and release)
- PostgreSQL (orders, payments, outbox/inbox records)
- React 19, Vite 6
- Docker Compose
- JUnit 5, Mockito, Apache JMeter

## Architecture

```text
React storefront
      |
API Gateway (:8080)
      |
      +------ Inventory Service (:8081) ---- Redis
      |                |
      |             PostgreSQL
      |
      +------ Order Service (:8082) -------- PostgreSQL
      |                |
      |              Kafka
      |                |
      +------ Payment Service (:8083) ------ PostgreSQL
                       |
                 PaymentCompleted
                       |
                 Order Service
                       |
              Inventory compensation
```

The browser reserves stock with the Inventory Service, then submits an order with the same idempotency key. The Order Service persists the order and an `OrderCreated` outbox event in one database transaction. The Payment Service consumes that event, records a payment and a `PaymentCompleted` outbox event, and the Order Service consumes the result. Failed payment triggers an idempotent inventory release.

## Local prerequisites

- Docker Desktop with Docker Compose v2
- Git
- JDK 21 and Maven (optional for running services outside Docker)
- Node.js 22 (optional for running the frontend outside Docker)
- Apache JMeter 5.6.3+ (only for load testing)

## Run the full demo

From the repository root:

```bash
docker compose up --build
```

Then open:

- Storefront: http://localhost:3000
- API Gateway health: http://localhost:8080/actuator/health
- Inventory health: http://localhost:8081/actuator/health
- Order health: http://localhost:8082/actuator/health
- Payment health: http://localhost:8083/actuator/health

The demo catalogue and initial Redis stock counters are seeded when Inventory Service starts; existing Redis stock values are not overwritten by the seed initializer.

Stop the stack:

```bash
docker compose down
```

Add `-v` only if you intentionally want to delete the local PostgreSQL, Redis, and Kafka volumes.

Default Compose credentials are for local development only. Do not expose this stack publicly with the example credentials.

## Service endpoints

| Service | Endpoint | Purpose |
|---|---|---|
| Inventory | `PUT /api/v1/inventory/{productId}` | Set initial stock |
| Inventory | `POST /api/v1/inventory/{productId}/reservations` | Reserve stock with `Idempotency-Key` |
| Inventory | `POST /api/v1/inventory/{productId}/reservations/{key}/release` | Release a reservation |
| Orders | `POST /api/v1/orders` | Create/replay an order with `Idempotency-Key` |
| Orders | `GET /api/v1/orders/{orderId}` | Retrieve order status |
| Payments | `GET /api/v1/payments/orders/{orderId}` | Retrieve simulated payment |

## Tests and CI

Each Java service has its own Maven project under `services/`. Run a service's tests with:

```bash
mvn -B -f services/inventory-service/pom.xml verify
mvn -B -f services/order-service/pom.xml verify
mvn -B -f services/payment-service/pom.xml verify
mvn -B -f services/api-gateway/pom.xml verify
```

Build the frontend with:

```bash
cd frontend/flashsalex-ui
npm install
npm run build
```

The GitHub Actions workflow is configured to run Java verification, the frontend build, and Docker Compose configuration validation on pushes and pull requests to `main`. A configured workflow is not proof that a run has passed; check the Actions tab for the latest results.

## Load testing

The JMeter plan at `load-testing/jmeter/flashsalex-concurrency.jmx` currently targets concurrent inventory reservations through the API Gateway. Follow the instructions in [load-testing/README.md](load-testing/README.md). It does not yet benchmark the full order/payment workflow.

Do not publish throughput, latency, or no-oversell claims until the load test has actually run and the resulting inventory state has been reconciled.

## Current limitations

- The payment processor is a deterministic local simulator: quantities up to 10 succeed and quantities above 10 fail. No real payment provider is integrated.
- The JMeter plan covers the inventory reservation endpoint, not the full Saga.
- The order consumer currently performs the inventory release HTTP call while processing the payment event; the release endpoint is idempotent, but a durable compensation outbox would be a stronger production design.
- Outbox publishers are at-least-once and still need concurrency-safe row claiming and operational monitoring.
- Automated unit tests have been added, but build/test results and full Docker end-to-end execution must be confirmed before calling the project verified.
- This is not production-ready: authentication, authorization, secrets management, schema migrations, observability, and production payment integration are outside the current demo scope.

## Engineering notes

- Redis Lua scripts make stock reservation/release atomic within Redis; they do not create a distributed transaction across Redis, PostgreSQL, and Kafka.
- PostgreSQL is the durable record for orders and payments; outbox/inbox records support retry-safe event processing.
- Performance claims must include reproducible test configuration, environment details, raw JMeter results, and final stock reconciliation.
