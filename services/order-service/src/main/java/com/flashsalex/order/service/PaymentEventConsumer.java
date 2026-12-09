package com.flashsalex.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsalex.order.domain.CustomerOrder;
import com.flashsalex.order.domain.OrderStatus;
import com.flashsalex.order.domain.ProcessedPaymentEvent;
import com.flashsalex.order.events.PaymentCompletedEvent;
import com.flashsalex.order.repository.OrderRepository;
import com.flashsalex.order.repository.ProcessedPaymentEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Component
public class PaymentEventConsumer {
    private final OrderRepository orders;
    private final ProcessedPaymentEventRepository inbox;
    private final ObjectMapper objectMapper;
    private final RestClient inventoryClient;

    public PaymentEventConsumer(
            OrderRepository orders,
            ProcessedPaymentEventRepository inbox,
            ObjectMapper objectMapper,
            @Value("${app.inventory.base-url:http://localhost:8081}") String inventoryBaseUrl) {
        this.orders = orders;
        this.inbox = inbox;
        this.objectMapper = objectMapper;
        this.inventoryClient = RestClient.builder().baseUrl(inventoryBaseUrl).build();
    }

    @KafkaListener(topics = "PaymentCompleted", groupId = "order-service")
    @Transactional
    public void onPaymentCompleted(String payload) throws Exception {
        PaymentCompletedEvent event = objectMapper.readValue(payload, PaymentCompletedEvent.class);
        if (inbox.existsByEventId(event.eventId())) {
            return;
        }

        CustomerOrder order = orders.findById(event.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + event.orderId()));

        if (event.successful()) {
            order.confirm();
        } else {
            boolean wasPending = order.getStatus() == OrderStatus.PENDING_PAYMENT;
            order.failPayment();
            if (wasPending) {
                inventoryClient.post()
                        .uri("/api/v1/inventory/{productId}/reservations/{key}/release",
                                order.getProductId(), order.getIdempotencyKey())
                        .retrieve()
                        .toBodilessEntity();
            }
        }

        // The inbox receipt and order state transition commit together. If processing
        // fails, Kafka can redeliver and the inventory release endpoint is idempotent.
        inbox.save(new ProcessedPaymentEvent(event.eventId()));
    }
}
