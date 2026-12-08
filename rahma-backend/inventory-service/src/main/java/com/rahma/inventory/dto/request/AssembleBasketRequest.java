package com.rahma.inventory.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AssembleBasketRequest(
        @NotNull UUID templateId,
        @NotNull UUID warehouseId,
        @NotNull @Min(1) Integer count
) {}