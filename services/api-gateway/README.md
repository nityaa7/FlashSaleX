# API Gateway

Spring Cloud Gateway routes:
- `/api/v1/inventory/**` → Inventory Service
- `/api/v1/orders/**` → Order Service
- `/api/v1/payments/**` → Payment Service

The local CORS allowlist defaults to `http://localhost:3000`. Override `CORS_ALLOWED_ORIGINS` for another trusted frontend origin. Gateway listens on port 8080.
