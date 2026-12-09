# FlashSaleX architecture

## Initial service boundaries

| Service | Owns | Primary storage |
|---|---|---|
| API Gateway | Routing and edge concerns | None |
| Product Service | Product and sale metadata | PostgreSQL |
| Inventory Service | Reservation lifecycle | Redis + PostgreSQL |
| Order Service | Order state and orchestration | PostgreSQL |
| Payment Service | Simulated payment attempts | PostgreSQL |

## Core purchase flow

1. Client sends a purchase request with an idempotency key.
2. Inventory Service validates sale availability and atomically reserves stock through a Redis Lua script.
3. Order Service persists a pending order and publishes an event through an outbox.
4. Payment Service consumes the event and records a simulated payment result idempotently.
5. Order workflow transitions to confirmed or triggers compensation.
6. Failed events are retried with bounded exponential backoff and eventually routed to a dead-letter topic.

## Consistency boundaries

Redis and PostgreSQL do not share an atomic transaction. Reservation records therefore need explicit states, expiry, reconciliation and compensation. Kafka consumers must tolerate redelivery. An outbox is used to avoid losing an event between a database commit and message publication.

## First local topology

Docker Compose runs one PostgreSQL instance, one Redis instance and a single-node Kafka broker in KRaft mode. This is for local development and testing, not production high availability.
