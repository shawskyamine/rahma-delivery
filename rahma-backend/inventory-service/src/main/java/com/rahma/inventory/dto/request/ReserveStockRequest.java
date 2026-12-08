package com.rahma.inventory.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ReserveStockRequest(
        @NotNull UUID warehouseId,
        @NotEmpty List<Item> items,
        @NotNull UUID referenceId
) {
    public record Item(
            @NotNull UUID stockItemId,
            @NotNull @DecimalMin(value = "0.001") BigDecimal quantity
    ) {}
}