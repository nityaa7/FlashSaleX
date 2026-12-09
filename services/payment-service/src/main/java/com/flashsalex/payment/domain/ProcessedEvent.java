package com.flashsalex.payment.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_events", uniqueConstraints = {
        @UniqueConstraint(name = "uk_processed_event_id", columnNames = "eventId")
})
public class ProcessedEvent {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true)
    private UUID eventId;
    @Column(nullable = false)
    private Instant processedAt;

    protected ProcessedEvent() {}

    public ProcessedEvent(UUID eventId) {
        this.id = UUID.randomUUID();
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }
}
