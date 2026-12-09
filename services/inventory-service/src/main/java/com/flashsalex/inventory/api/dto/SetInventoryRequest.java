package com.flashsalex.inventory.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SetInventoryRequest(
        @NotNull @Min(0) Integer initialStock
) {}
