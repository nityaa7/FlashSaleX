package com.flashsalex.payment.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments", uniqueConstraints = {
        @UniqueConstraint(name = "uk_payment_order_id", columnNames = "orderId")
}, indexes = {
        @Index(name = "idx_payments_status_created", columnList = "status,createdAt")
})
public class Payment {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID orderId;
    @Column(nullable = false)
    private UUID customerId;
    @Column(nullable = false)
    private UUID productId;
    @Column(nullable = false)
    private int quantity;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private PaymentStatus status;
    @Column(nullable = false, unique = true, length = 80)
    private String paymentReference;
    @Column(nullable = false)
    private Instant createdAt;

    protected Payment() {}

    public Payment(UUID orderId, UUID customerId, UUID productId, int quantity, PaymentStatus status) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;
        this.paymentReference = "SIM-" + UUID.randomUUID();
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public PaymentStatus getStatus() { return status; }
    public String getPaymentReference() { return paymentReference; }
}
