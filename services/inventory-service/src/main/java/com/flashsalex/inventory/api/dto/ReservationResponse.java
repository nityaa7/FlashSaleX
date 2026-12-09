package com.flashsalex.inventory.api.dto;

import java.util.UUID;

public record ReservationResponse(
        UUID productId,
        int quantity,
        int remainingStock,
        String status,
        boolean duplicateRequest
) {}
