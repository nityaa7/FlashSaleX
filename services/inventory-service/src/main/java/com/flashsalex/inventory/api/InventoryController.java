package com.flashsalex.inventory.api;

import com.flashsalex.inventory.api.dto.ReservationResponse;
import com.flashsalex.inventory.api.dto.ReserveStockRequest;
import com.flashsalex.inventory.api.dto.SetInventoryRequest;
import com.flashsalex.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PutMapping("/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> setInitialStock(
            @PathVariable UUID productId,
            @Valid @RequestBody SetInventoryRequest request) {
        int stock = inventoryService.setInitialStock(productId, request.initialStock());
        return Map.of("productId", productId, "initialStock", stock, "status", "CONFIGURED");
    }

    @PostMapping("/{productId}/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse reserve(
            @PathVariable UUID productId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody ReserveStockRequest request) {
        validateKey(idempotencyKey);
        return inventoryService.reserve(productId, request.quantity(), idempotencyKey);
    }

    @PostMapping("/{productId}/reservations/{idempotencyKey}/release")
    public Map<String, Object> release(
            @PathVariable UUID productId,
            @PathVariable String idempotencyKey) {
        validateKey(idempotencyKey);
        return inventoryService.release(productId, idempotencyKey);
    }

    private void validateKey(String key) {
        if (key == null || key.isBlank() || key.length() > 128
                || !key.matches("[A-Za-z0-9._:-]+")) {
            throw new IllegalArgumentException("Idempotency key must be 1-128 safe characters");
        }
    }
}
