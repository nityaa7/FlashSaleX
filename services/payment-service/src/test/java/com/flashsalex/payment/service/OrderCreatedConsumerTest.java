package com.flashsalex.payment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsalex.payment.domain.Payment;
import com.flashsalex.payment.domain.PaymentOutboxEvent;
import com.flashsalex.payment.domain.PaymentStatus;
import com.flashsalex.payment.domain.ProcessedEvent;
import com.flashsalex.payment.events.OrderCreatedEvent;
import com.flashsalex.payment.repository.PaymentOutboxRepository;
import com.flashsalex.payment.repository.PaymentRepository;
import com.flashsalex.payment.repository.ProcessedEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OrderCreatedConsumerTest {
    private ObjectMapper mapper;
    private PaymentProcessor processor;
    private PaymentRepository payments;
    private ProcessedEventRepository processedEvents;
    private PaymentOutboxRepository outbox;
    private OrderCreatedConsumer consumer;

    @BeforeEach
    void setUp() {
        mapper = mock(ObjectMapper.class);
        processor = mock(PaymentProcessor.class);
        payments = mock(PaymentRepository.class);
        processedEvents = mock(ProcessedEventRepository.class);
        outbox = mock(PaymentOutboxRepository.class);
        consumer = new OrderCreatedConsumer(mapper, processor, payments, processedEvents, outbox);
    }

    @Test
    void ignoresAlreadyProcessedEvent() throws Exception {
        OrderCreatedEvent event = event();
        when(mapper.readValue("{}", OrderCreatedEvent.class)).thenReturn(event);
        when(processedEvents.existsByEventId(event.eventId())).thenReturn(true);

        consumer.onOrderCreated("{}");

        verifyNoInteractions(processor, payments, outbox);
        verify(processedEvents, never()).save(any(ProcessedEvent.class));
    }

    @Test
    void createsPaymentOutboxAndInboxReceiptForNewOrder() throws Exception {
        OrderCreatedEvent event = event();
        Payment payment = new Payment(event.orderId(), event.customerId(), event.productId(),
                event.quantity(), PaymentStatus.SUCCEEDED);
        when(mapper.readValue("{}", OrderCreatedEvent.class)).thenReturn(event);
        when(processedEvents.existsByEventId(event.eventId())).thenReturn(false);
        when(payments.findByOrderId(event.orderId())).thenReturn(Optional.empty());
        when(processor.process(event)).thenReturn(payment);
        when(payments.save(payment)).thenReturn(payment);
        when(mapper.writeValueAsString(any())).thenReturn("{}");

        consumer.onOrderCreated("{}");

        verify(payments).save(payment);
        verify(outbox).save(any(PaymentOutboxEvent.class));
        verify(processedEvents).save(any(ProcessedEvent.class));
    }

    @Test
    void recordsNewEventIdWithoutCreatingSecondPaymentForExistingOrder() throws Exception {
        OrderCreatedEvent event = event();
        Payment existing = new Payment(event.orderId(), event.customerId(), event.productId(),
                event.quantity(), PaymentStatus.SUCCEEDED);
        when(mapper.readValue("{}", OrderCreatedEvent.class)).thenReturn(event);
        when(processedEvents.existsByEventId(event.eventId())).thenReturn(false);
        when(payments.findByOrderId(event.orderId())).thenReturn(Optional.of(existing));

        consumer.onOrderCreated("{}");

        verify(processor, never()).process(any());
        verify(payments, never()).save(any());
        verify(outbox, never()).save(any());
        verify(processedEvents).save(any(ProcessedEvent.class));
    }

    private OrderCreatedEvent event() {
        return new OrderCreatedEvent(UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), 2, "test-key", Instant.now());
    }
}
