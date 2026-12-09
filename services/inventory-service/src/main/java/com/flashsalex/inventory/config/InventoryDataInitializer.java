package com.flashsalex.inventory.config;

import com.flashsalex.inventory.domain.InventoryItem;
import com.flashsalex.inventory.repository.InventoryItemRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class InventoryDataInitializer implements ApplicationRunner {
    private static final Map<UUID, Integer> DEMO_STOCK = Map.of(
            UUID.fromString("22222222-2222-2222-2222-222222222222"), 24,
            UUID.fromString("33333333-3333-3333-3333-333333333333"), 12,
            UUID.fromString("44444444-4444-4444-4444-444444444444"), 8
    );

    private final InventoryItemRepository repository;
    private final StringRedisTemplate redis;

    public InventoryDataInitializer(InventoryItemRepository repository, StringRedisTemplate redis) {
        this.repository = repository;
        this.redis = redis;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Demo seed only initializes missing counters; it never resets live stock on restart.
        DEMO_STOCK.forEach((productId, stock) -> {
            repository.findById(productId).orElseGet(() -> repository.save(new InventoryItem(productId, stock)));
            String key = "flashsalex:{" + productId + "}:stock";
            redis.opsForValue().setIfAbsent(key, Integer.toString(stock));
        });
    }
}