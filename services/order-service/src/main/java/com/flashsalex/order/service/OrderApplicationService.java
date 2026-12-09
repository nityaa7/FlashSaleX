package com.flashsalex.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsalex.order.api.dto.CreateOrderRequest;
import com.flashsalex.order.domain.CustomerOrder;
import com.flashsalex.order.domain.OutboxEvent;
import com.flashsalex.order.events.OrderCreatedEvent;
import com.flashsalex.order.repository.OrderRepository;
import com.flashsalex.order.repository.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class OrderApplicationService {
    private final OrderRepository orders;
    private final OutboxRepository outbox;
    private final ObjectMapper objectMapper;

    public OrderApplicationService(OrderRepository orders, OutboxRepository outbox, ObjectMapper objectMapper) {
        this.orders = orders;
        this.outbox = outbox;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CustomerOrder create(CreateOrderRequest request, String idempotencyKey) {
        CustomerOrder existing = orders.findByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null) {
            if (!existing.getCustomerId().equals(request.customerId())
                    || !existing.getProductId().equals(request.productId())
                    || existing.getQuantity() != request.quantity()) {
                throw new IllegalArgumentException("Idempotency-Key was already used for a different order");
            }
            return existing;
        }

        CustomerOrder order = orders.save(new CustomerOrder(
                request.customerId(), request.productId(), request.quantity(), idempotencyKey));

        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID(), order.getId(), order.getCustomerId(), order.getProductId(),
                order.getQuantity(), idempotencyKey, Instant.now());

        try {
            outbox.save(new OutboxEvent("ORDER", order.getId().toString(),
                    "OrderCreated", objectMapper.writeValueAsString(event)));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize OrderCreated event", ex);
        }
        return order;
    }
}
