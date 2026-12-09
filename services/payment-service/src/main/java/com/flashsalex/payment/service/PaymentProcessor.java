package com.flashsalex.payment.service;

import com.flashsalex.payment.domain.Payment;
import com.flashsalex.payment.domain.PaymentStatus;
import com.flashsalex.payment.events.OrderCreatedEvent;
import org.springframework.stereotype.Component;

@Component
public class PaymentProcessor {
    /**
     * Local deterministic simulator: quantities above 10 are declined so both
     * success and compensation paths can be exercised without a real payment provider.
     * Replace with a provider adapter for any real payment integration.
     */
    public Payment process(OrderCreatedEvent event) {
        PaymentStatus status = event.quantity() <= 10
                ? PaymentStatus.SUCCEEDED
                : PaymentStatus.FAILED;
        return new Payment(event.orderId(), event.customerId(), event.productId(),
                event.quantity(), status);
    }
}
