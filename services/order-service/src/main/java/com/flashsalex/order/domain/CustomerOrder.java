package com.flashsalex.order.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customer_orders", indexes = {
        @Index(name = "idx_orders_customer_created", columnList = "customerId,createdAt"),
        @Index(name = "idx_orders_status_created", columnList = "status,createdAt")
})
public class CustomerOrder {
    @Id
    private UUID id;
    @Column(nullable = false)
    private UUID customerId;
    @Column(nullable = false)
    private UUID productId;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false, unique = true, length = 128)
    private String idempotencyKey;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OrderStatus status;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Version
    private long version;

    protected CustomerOrder() {}

    public CustomerOrder(UUID customerId, UUID productId, int quantity, String idempotencyKey) {
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.idempotencyKey = idempotencyKey;
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void confirm() {
        if (status == OrderStatus.PENDING_PAYMENT) {
            status = OrderStatus.CONFIRMED;
            updatedAt = Instant.now();
        }
    }

    public void failPayment() {
        if (status == OrderStatus.PENDING_PAYMENT) {
            status = OrderStatus.PAYMENT_FAILED;
            updatedAt = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public UUID getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
