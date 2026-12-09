package com.flashsalex.order.events;

import java.util.UUID;

public record PaymentCompletedEvent(
        UUID eventId,
        UUID orderId,
        boolean successful,
        String paymentReference
) {}
