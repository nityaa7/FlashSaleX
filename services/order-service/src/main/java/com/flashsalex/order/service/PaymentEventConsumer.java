package com.flashsalex.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsalex.order.domain.CustomerOrder;
import com.flashsalex.order.events.PaymentCompletedEvent;
import com.flashsalex.order.repository.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class PaymentEventConsumer {
    private final OrderRepository orders;
    private final ObjectMapper objectMapper;

    public PaymentEventConsumer(OrderRepository orders, ObjectMapper objectMapper) {
        this.orders = orders;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "PaymentCompleted", groupId = "order-service")
    @Transactional
    public void onPaymentCompleted(String payload) throws Exception {
        PaymentCompletedEvent event = objectMapper.readValue(payload, PaymentCompletedEvent.class);
        CustomerOrder order = orders.findById(event.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + event.orderId()));
        if (event.successful()) {
            order.confirm();
        } else {
            order.failPayment();
        }
    }
}
