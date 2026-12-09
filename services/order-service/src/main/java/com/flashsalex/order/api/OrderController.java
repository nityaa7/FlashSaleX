package com.flashsalex.order.api;

import com.flashsalex.order.api.dto.CreateOrderRequest;
import com.flashsalex.order.api.dto.OrderResponse;
import com.flashsalex.order.domain.CustomerOrder;
import com.flashsalex.order.repository.OrderRepository;
import com.flashsalex.order.service.OrderApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderApplicationService orderService;
    private final OrderRepository orders;

    public OrderController(OrderApplicationService orderService, OrderRepository orders) {
        this.orderService = orderService;
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OrderResponse create(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 128) {
            throw new IllegalArgumentException("Idempotency-Key must be 1-128 characters");
        }
        return OrderResponse.from(orderService.create(request, idempotencyKey));
    }

    @GetMapping("/{orderId}")
    public OrderResponse get(@PathVariable UUID orderId) {
        CustomerOrder order = orders.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        return OrderResponse.from(order);
    }
}
