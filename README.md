# FlashSaleX

**High-Concurrency Distributed Inventory & Order Engine**

FlashSaleX is a learning project that demonstrates how to design and test a flash-sale workflow where many customers compete for limited inventory.

## Technology stack

- Java 21, Spring Boot 3, Maven
- Spring Cloud Gateway
- Apache Kafka
- Redis (Lua scripts for atomic stock reservation)
- PostgreSQL
- React + Vite
- Docker Compose
- JUnit 5, Mockito, Testcontainers, Apache JMeter

## Architecture (target)

```text
React storefront
      |
API Gateway
      |
  +---+-------------------+
  |           |           |
Product   Inventory      Order ---- Payment
Service    Service       Service    Service
  |           |             |          |
Postgres    Redis        Postgres   Postgres
                \          /
                 Kafka events
```

Services will be independently deployable. Kafka consumers will be idempotent, and order workflows will use explicit state transitions and compensating actions. Redis is used for fast reservation decisions; PostgreSQL remains the durable system of record.

## Repository status

This repository is being built incrementally. The initial commit establishes project conventions and local infrastructure. Features and performance claims will only be marked complete after implementation and tests.

## Prerequisites

- JDK 21
- Docker Desktop with Docker Compose
- Git
- Node.js LTS (for the React client, added in a later phase)
- IntelliJ IDEA or VS Code

## Local infrastructure

1. Copy `.env.example` to `.env`.
2. Start infrastructure:

   ```bash
   docker compose up -d
   ```

3. Check containers:

   ```bash
   docker compose ps
   ```

4. Stop infrastructure:

   ```bash
   docker compose down
   ```

PostgreSQL is exposed on port 5432, Redis on 6379, and Kafka on 9092. Do not use the example credentials outside local development.

## Planned implementation milestones

1. Local development environment and infrastructure
2. Product and inventory APIs
3. Order Service with PostgreSQL transactional outbox and Kafka event publishing
4. Payment Service with durable event deduplication and payment-outcome outbox
5. Payment event consumption and bounded retry/DLT handling
5. Atomic Redis Lua stock reservation and expiry/release handling
6. Payment simulator, Saga compensation and durable idempotency/inbox handling
7. React flash-sale storefront
8. Observability, integration tests and JMeter load tests
9. Performance analysis and deployment documentation

## Engineering guarantees and caveats

- A Redis Lua script can make the reservation operation atomic within Redis; it does not by itself create a distributed transaction with PostgreSQL.
- Kafka delivery and database writes require idempotent consumers and an outbox/inbox strategy to handle retries and process crashes.
- Distributed locks will only be introduced where a concrete correctness requirement exists; stock correctness should primarily come from atomic operations and well-defined state transitions.
- p95 latency and throughput targets will be reported only with reproducible JMeter scenarios, environment details and measured results.

## License

MIT (to be added with the first public release).


## Run the local demo stack

The demo catalogue and initial Redis stock counters are seeded automatically when Inventory Service starts (only missing counters are initialized).

1. Install Docker Desktop and ensure its engine is running.
2. From the repository root, run:

   ```bash
   docker compose up --build
   ```

3. Open the storefront at [http://localhost:3000](http://localhost:3000).
4. API Gateway health: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health).
5. Inventory Service health: [http://localhost:8081/actuator/health](http://localhost:8081/actuator/health).
6. Order Service health: [http://localhost:8082/actuator/health](http://localhost:8082/actuator/health).
7. Payment Service health: [http://localhost:8083/actuator/health](http://localhost:8083/actuator/health).

Stop the stack with `docker compose down`. Add `-v` only if you intentionally want to delete local database, Redis and Kafka volumes.

### Current implementation limitations

This repository is an active engineering project, not yet a production-ready commerce platform. In particular, the current browser demo calls inventory reservation and order creation as separate requests; a failure between those requests needs a compensating release workflow. The order service currently accepts an idempotency header but does not yet persist/enforce it. The payment service has a durable event inbox, but concurrent duplicate deliveries and outbox publisher coordination still need hardening. The JMeter plan covers inventory reservations only. Run compilation, integration tests and end-to-end tests before describing the system as verified.
