package com.flashsalex.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsalex.order.api.dto.CreateOrderRequest;
import com.flashsalex.order.domain.CustomerOrder;
import com.flashsalex.order.domain.OutboxEvent;
import com.flashsalex.order.repository.OrderRepository;
import com.flashsalex.order.repository.OutboxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {
    @Mock OrderRepository orders;
    @Mock OutboxRepository outbox;
    @Mock ObjectMapper objectMapper;

    private OrderApplicationService service;

    @BeforeEach
    void setUp() {
        service = new OrderApplicationService(orders, outbox, objectMapper);
    }

    @Test
    void createsOrderAndOutboxEventForNewIdempotencyKey() throws Exception {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        CreateOrderRequest request = new CreateOrderRequest(customerId, productId, 2);
        when(orders.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(orders.save(any(CustomerOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        CustomerOrder result = service.create(request, "key-1");

        assertEquals(customerId, result.getCustomerId());
        assertEquals(productId, result.getProductId());
        assertEquals(2, result.getQuantity());
        assertEquals("key-1", result.getIdempotencyKey());
        verify(outbox).save(any(OutboxEvent.class));
    }

    @Test
    void returnsExistingOrderForSameRequestAndKeyWithoutCreatingAnotherEvent() {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        CreateOrderRequest request = new CreateOrderRequest(customerId, productId, 2);
        CustomerOrder existing = new CustomerOrder(customerId, productId, 2, "key-1");
        when(orders.findByIdempotencyKey("key-1")).thenReturn(Optional.of(existing));

        CustomerOrder result = service.create(request, "key-1");

        assertSame(existing, result);
        verify(orders, never()).save(any());
        verifyNoInteractions(outbox);
    }

    @Test
    void rejectsReusingKeyForDifferentRequest() {
        CustomerOrder existing = new CustomerOrder(UUID.randomUUID(), UUID.randomUUID(), 2, "key-1");
        CreateOrderRequest differentRequest =
                new CreateOrderRequest(UUID.randomUUID(), existing.getProductId(), 2);
        when(orders.findByIdempotencyKey("key-1")).thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class,
                () -> service.create(differentRequest, "key-1"));

        verify(orders, never()).save(any());
        verifyNoInteractions(outbox);
    }
}
