# Payment Service

Consumes `OrderCreated` events, simulates a payment, persists the result and a `PaymentCompleted` event in one PostgreSQL transaction, then publishes the event through a transactional outbox.

## Local simulation rule

Quantities from 1 through 10 succeed; quantities above 10 are declined. This deterministic rule exists only to exercise both success and failure paths. No real payment provider or money movement is involved.

## API

`GET /api/v1/payments/orders/{orderId}`

## Reliability

- A durable processed-event table deduplicates Kafka event IDs.
- A unique order ID constraint prevents more than one payment record per order.
- Payment outcome and outbox event are stored in one transaction.
- Outbox publication is at-least-once: a crash after Kafka accepts a message but before the database marks it published can cause a duplicate. Order Service consumers must therefore be idempotent.
- Concurrent outbox publisher coordination and explicit retry/DLT topic provisioning remain to be completed.
