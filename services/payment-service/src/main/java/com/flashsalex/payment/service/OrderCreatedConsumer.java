package com.flashsalex.payment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import com.flashsalex.payment.domain.Payment;
import com.flashsalex.payment.domain.PaymentOutboxEvent;
import com.flashsalex.payment.domain.ProcessedEvent;
import com.flashsalex.payment.events.OrderCreatedEvent;
import com.flashsalex.payment.events.PaymentCompletedEvent;
import com.flashsalex.payment.repository.PaymentOutboxRepository;
import com.flashsalex.payment.repository.PaymentRepository;
import com.flashsalex.payment.repository.ProcessedEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderCreatedConsumer {
    private final ObjectMapper mapper;
    private final PaymentProcessor processor;
    private final PaymentRepository payments;
    private final ProcessedEventRepository processedEvents;
    private final PaymentOutboxRepository outbox;

    public OrderCreatedConsumer(ObjectMapper mapper, PaymentProcessor processor,
            PaymentRepository payments, ProcessedEventRepository processedEvents,
            PaymentOutboxRepository outbox) {
        this.mapper = mapper;
        this.processor = processor;
        this.payments = payments;
        this.processedEvents = processedEvents;
        this.outbox = outbox;
    }

    @KafkaListener(topics = "OrderCreated", groupId = "payment-service")
    @Transactional
    public void onOrderCreated(String payload) throws Exception {
        OrderCreatedEvent event = mapper.readValue(payload, OrderCreatedEvent.class);
        if (processedEvents.existsByEventId(event.eventId())) {
            return;
        }

        // Unique orderId constraint protects against duplicate business processing
        // even if the same order arrives with a different eventId.
        if (payments.findByOrderId(event.orderId()).isPresent()) {
            processedEvents.save(new ProcessedEvent(event.eventId()));
            return;
        }

        Payment payment = payments.save(processor.process(event));
        PaymentCompletedEvent completed = new PaymentCompletedEvent(
                UUID.randomUUID(), event.orderId(),
                payment.getStatus().name().equals("SUCCEEDED"),
                payment.getPaymentReference());

        outbox.save(new PaymentOutboxEvent(event.orderId().toString(),
                "PaymentCompleted", mapper.writeValueAsString(completed)));
        processedEvents.save(new ProcessedEvent(event.eventId()));
    }
}
