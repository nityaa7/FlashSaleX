package com.flashsalex.order.events;

import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        UUID orderId,
        UUID customerId,
        UUID productId,
        int quantity,
        String idempotencyKey,
        Instant occurredAt
) {}
