package com.flashsalex.order.api.dto;

import com.flashsalex.order.domain.CustomerOrder;
import com.flashsalex.order.domain.OrderStatus;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        UUID customerId,
        UUID productId,
        int quantity,
        OrderStatus status,
        Instant createdAt
) {
    public static OrderResponse from(CustomerOrder order) {
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getProductId(),
                order.getQuantity(), order.getStatus(), order.getCreatedAt());
    }
}
