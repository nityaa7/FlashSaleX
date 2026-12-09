package com.flashsalex.payment.service;

import com.flashsalex.payment.domain.PaymentOutboxEvent;
import com.flashsalex.payment.repository.PaymentOutboxRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaymentOutboxPublisher {
    private final PaymentOutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    public PaymentOutboxPublisher(PaymentOutboxRepository outbox, KafkaTemplate<String, String> kafka) {
        this.outbox = outbox;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    @Transactional
    public void publishPending() {
        for (PaymentOutboxEvent event : outbox.findTop50ByPublishedFalseOrderByCreatedAtAsc()) {
            try {
                kafka.send(event.getEventType(), event.getAggregateId(), event.getPayload()).get();
                event.markPublished();
            } catch (Exception ex) {
                // Leave event pending for retry on the next poll.
                break;
            }
        }
    }
}
