package com.flashsalex.payment.repository;

import com.flashsalex.payment.domain.PaymentOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PaymentOutboxRepository extends JpaRepository<PaymentOutboxEvent, UUID> {
    List<PaymentOutboxEvent> findTop50ByPublishedFalseOrderByCreatedAtAsc();
}
