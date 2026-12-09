package com.flashsalex.inventory.api;

import com.flashsalex.inventory.service.InsufficientStockException;
import com.flashsalex.inventory.service.IdempotencyConflictException;
import com.flashsalex.inventory.service.InventoryNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(InventoryNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(RuntimeException ex) {
        return Map.of("error", "INVENTORY_NOT_FOUND", "message", ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> insufficientStock(RuntimeException ex) {
        return Map.of("error", "INSUFFICIENT_STOCK", "message", ex.getMessage());
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> idempotencyConflict(IdempotencyConflictException ex) {
        return Map.of("error", "IDEMPOTENCY_KEY_CONFLICT", "message", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(RuntimeException ex) {
        return Map.of("error", "BAD_REQUEST", "message", ex.getMessage());
    }
}
