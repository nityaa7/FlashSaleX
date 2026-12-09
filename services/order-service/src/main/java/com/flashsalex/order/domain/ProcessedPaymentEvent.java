package com.flashsalex.order.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_payment_events", uniqueConstraints = {
        @UniqueConstraint(name = "uk_processed_payment_event_id", columnNames = "eventId")
})
public class ProcessedPaymentEvent {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true)
    private UUID eventId;
    @Column(nullable = false)
    private Instant processedAt;

    protected ProcessedPaymentEvent() {}

    public ProcessedPaymentEvent(UUID eventId) {
        this.id = UUID.randomUUID();
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }
}
