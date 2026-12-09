package com.flashsalex.order.repository;

import com.flashsalex.order.domain.ProcessedPaymentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProcessedPaymentEventRepository extends JpaRepository<ProcessedPaymentEvent, UUID> {
    boolean existsByEventId(UUID eventId);
}
