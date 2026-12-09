# Order Service

Creates pending orders and records an `OrderCreated` event in a PostgreSQL outbox within the same database transaction. A scheduled publisher forwards unpublished rows to Kafka. The service consumes `PaymentCompleted` events to transition orders.

## Create order

`POST /api/v1/orders`

Header: `Idempotency-Key: checkout-abc-001`

```json
{
  "customerId": "11111111-1111-1111-1111-111111111111",
  "productId": "22222222-2222-2222-2222-222222222222",
  "quantity": 1
}
```

Returns HTTP 202 with a `PENDING_PAYMENT` order.

## Get order

`GET /api/v1/orders/{orderId}`

## Events

- Publishes JSON `OrderCreated` messages to Kafka topic `OrderCreated`.
- Consumes JSON `PaymentCompleted` messages from topic `PaymentCompleted`.

## Reliability status

The outbox ensures order creation and event recording share one PostgreSQL transaction. The publisher can publish a message and crash before marking its row as published, so duplicate delivery is possible and consumers must be idempotent. This initial slice does not yet implement the durable consumer inbox, unique idempotency-key table, bounded retry/DLQ policy, reservation/payment compensation, or concurrent outbox claiming. These are planned before production claims.
