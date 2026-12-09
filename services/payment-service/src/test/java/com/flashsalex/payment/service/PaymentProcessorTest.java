package com.flashsalex.payment.service;

import com.flashsalex.payment.domain.PaymentStatus;
import com.flashsalex.payment.events.OrderCreatedEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentProcessorTest {
    private final PaymentProcessor processor = new PaymentProcessor();

    @Test
    void approvesQuantityAtOrBelowLimit() {
        OrderCreatedEvent event = event(10);

        var payment = processor.process(event);

        assertEquals(PaymentStatus.SUCCEEDED, payment.getStatus());
        assertEquals(event.orderId(), payment.getOrderId());
        assertTrue(payment.getPaymentReference().startsWith("SIM-"));
    }

    @Test
    void declinesQuantityAboveLimit() {
        var payment = processor.process(event(11));

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
    }

    private OrderCreatedEvent event(int quantity) {
        return new OrderCreatedEvent(UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), quantity, "test-key", Instant.now());
    }
}
