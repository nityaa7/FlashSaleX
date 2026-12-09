package com.flashsalex.inventory.service;

import com.flashsalex.inventory.api.dto.ReservationResponse;
import com.flashsalex.inventory.repository.InventoryItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class InventoryServiceTest {
    private InventoryItemRepository repository;
    private StringRedisTemplate redis;
    private DefaultRedisScript<List> reserveScript;
    private DefaultRedisScript<List> releaseScript;
    private InventoryService service;

    @BeforeEach
    void setUp() {
        repository = mock(InventoryItemRepository.class);
        redis = mock(StringRedisTemplate.class);
        reserveScript = mock(DefaultRedisScript.class);
        releaseScript = mock(DefaultRedisScript.class);
        service = new InventoryService(repository, redis, reserveScript, releaseScript);
    }

    @Test
    void reservesStockAndReturnsRemainingQuantity() {
        UUID productId = UUID.randomUUID();
        when(redis.execute(eq(reserveScript), anyList(), any(), any()))
                .thenReturn(List.of(1L, "7"));

        ReservationResponse response = service.reserve(productId, 3, "key-1");

        assertEquals(productId, response.productId());
        assertEquals(3, response.quantity());
        assertEquals(7, response.remainingStock());
        assertEquals("RESERVED", response.status());
        assertFalse(response.duplicateRequest());
    }

    @Test
    void recognizesDuplicateReservation() {
        UUID productId = UUID.randomUUID();
        when(redis.execute(eq(reserveScript), anyList(), any(), any()))
                .thenReturn(List.of(2L, "3|7"));

        ReservationResponse response = service.reserve(productId, 3, "key-1");

        assertEquals(7, response.remainingStock());
        assertEquals("ALREADY_RESERVED", response.status());
        assertTrue(response.duplicateRequest());
    }

    @Test
    void reportsInsufficientStock() {
        when(redis.execute(eq(reserveScript), anyList(), any(), any()))
                .thenReturn(List.of(0L, "0"));

        assertThrows(InsufficientStockException.class,
                () -> service.reserve(UUID.randomUUID(), 5, "key-2"));
    }

    @Test
    void releasesReservationAndReportsRemainingStock() {
        UUID productId = UUID.randomUUID();
        when(redis.execute(eq(releaseScript), anyList(), any()))
                .thenReturn(List.of(1L, "10"));

        var response = service.release(productId, "key-1");

        assertEquals(10, response.get("remainingStock"));
        assertEquals("RELEASED", response.get("status"));
        assertEquals(false, response.get("duplicate"));
    }

    @Test
    void treatsRepeatedReleaseAsIdempotent() {
        when(redis.execute(eq(releaseScript), anyList(), any()))
                .thenReturn(List.of(2L, "10"));

        var response = service.release(UUID.randomUUID(), "key-1");

        assertEquals("ALREADY_RELEASED", response.get("status"));
        assertEquals(true, response.get("duplicate"));
    }
}
