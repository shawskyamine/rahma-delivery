package com.rahma.inventory.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record AdjustStockRequest(
        @NotNull UUID stockItemId,
        @NotNull BigDecimal delta,
        @NotBlank String reason
) {}