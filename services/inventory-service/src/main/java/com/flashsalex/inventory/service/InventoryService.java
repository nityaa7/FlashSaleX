package com.flashsalex.inventory.service;

import com.flashsalex.inventory.api.dto.ReservationResponse;
import com.flashsalex.inventory.domain.InventoryItem;
import com.flashsalex.inventory.repository.InventoryItemRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class InventoryService {
    private final InventoryItemRepository repository;
    private final StringRedisTemplate redis;
    private final DefaultRedisScript<List> reserveStockScript;
    private final DefaultRedisScript<List> releaseStockScript;

    public InventoryService(
            InventoryItemRepository repository,
            StringRedisTemplate redis,
            @Qualifier("reserveStockScript") DefaultRedisScript<List> reserveStockScript,
            @Qualifier("releaseStockScript") DefaultRedisScript<List> releaseStockScript) {
        this.repository = repository;
        this.redis = redis;
        this.reserveStockScript = reserveStockScript;
        this.releaseStockScript = releaseStockScript;
    }

    @Transactional
    public int setInitialStock(UUID productId, int initialStock) {
        InventoryItem item = repository.findById(productId)
                .orElseGet(() -> new InventoryItem(productId, initialStock));
        item.changeInitialStock(initialStock);
        repository.save(item);
        redis.opsForValue().set(stockKey(productId), Integer.toString(initialStock));
        return initialStock;
    }

    public ReservationResponse reserve(UUID productId, int quantity, String idempotencyKey) {
        List<?> result = redis.execute(
                reserveStockScript,
                List.of(stockKey(productId), reservationKey(productId, idempotencyKey)),
                Integer.toString(quantity),
                "24"
        );

        if (result == null || result.size() < 2) {
            throw new IllegalStateException("Redis returned an invalid reservation result");
        }

        long status = ((Number) result.get(0)).longValue();
        String value = String.valueOf(result.get(1));

        if (status == -1) {
            throw new InventoryNotFoundException("No active inventory for product " + productId);
        }
        if (status == 0) {
            throw new InsufficientStockException("Insufficient stock for product " + productId);
        }
        if (status == -2) {
            throw new IdempotencyConflictException(
                    "This Idempotency-Key was already used with a different quantity");
        }

        boolean duplicate = status == 2;
        int remaining = duplicate
                ? Integer.parseInt(value.substring(value.indexOf('|') + 1))
                : Integer.parseInt(value);

        return new ReservationResponse(productId, quantity, remaining,
                duplicate ? "ALREADY_RESERVED" : "RESERVED", duplicate);
    }

    public Map<String, Object> release(UUID productId, String idempotencyKey) {
        List<?> result = redis.execute(
                releaseStockScript,
                List.of(stockKey(productId),
                        reservationKey(productId, idempotencyKey),
                        releaseKey(productId, idempotencyKey)),
                "24"
        );

        if (result == null || result.size() < 2) {
            throw new IllegalStateException("Redis returned an invalid release result");
        }

        long status = ((Number) result.get(0)).longValue();
        int remaining = Integer.parseInt(String.valueOf(result.get(1)));
        if (status == -1) {
            throw new InventoryNotFoundException("Reservation was not found");
        }
        if (status == -2) {
            throw new IllegalStateException("Stored reservation quantity is invalid");
        }
        return Map.of(
                "productId", productId,
                "remainingStock", remaining,
                "status", status == 2 ? "ALREADY_RELEASED" : "RELEASED",
                "duplicate", status == 2
        );
    }

    private String stockKey(UUID productId) {
        return "flashsalex:{" + productId + "}:stock";
    }

    private String reservationKey(UUID productId, String idempotencyKey) {
        return "flashsalex:{" + productId + "}:reservation:" + idempotencyKey;
    }

    private String releaseKey(UUID productId, String idempotencyKey) {
        return "flashsalex:{" + productId + "}:released:" + idempotencyKey;
    }
}
