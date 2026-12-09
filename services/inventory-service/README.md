# Inventory Service

Spring Boot service that configures starting inventory and reserves stock atomically through a Redis Lua script.

## Endpoints

### Configure inventory

`PUT /api/v1/inventory/{productId}`

```json
{ "initialStock": 100 }
```

### Reserve stock

`POST /api/v1/inventory/{productId}/reservations`

Header: `Idempotency-Key: checkout-123`

```json
{ "quantity": 2 }
```

The Lua script checks the idempotency key and decrements the Redis stock counter in one atomic Redis execution. A repeated key does not decrement stock again.

## Current scope and known limitations

- PostgreSQL stores configured starting inventory.
- Redis holds the live reservation counter and short-lived idempotency records.
- This first slice does not yet persist individual reservation records or reconcile Redis reservations back to PostgreSQL after failures/restarts.
- Reusing an idempotency key with a different quantity currently returns the original reservation result; request fingerprint validation will be added with the order workflow.
- Redis data durability/replication and multi-node failover are not configured for production.

Do not describe this slice as a complete distributed inventory consistency solution until the reservation ledger, outbox, expiry/release, reconciliation and integration tests are implemented.
