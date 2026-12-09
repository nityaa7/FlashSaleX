package com.flashsalex.payment.api;

import com.flashsalex.payment.domain.Payment;
import com.flashsalex.payment.repository.PaymentRepository;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentRepository payments;

    public PaymentController(PaymentRepository payments) {
        this.payments = payments;
    }

    @GetMapping("/orders/{orderId}")
    public Payment getByOrder(@PathVariable UUID orderId) {
        return payments.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found for order " + orderId));
    }
}
