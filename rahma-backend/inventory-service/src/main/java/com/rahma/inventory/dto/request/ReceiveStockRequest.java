package com.rahma.inventory.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ReceiveStockRequest(
        @NotNull UUID warehouseId,
        @NotNull UUID productId,
        @NotNull @DecimalMin(value = "0.001") BigDecimal quantity,
        @DecimalMin(value = "0.0") BigDecimal minThreshold,
        String batchNumber,
        LocalDate expiryDate,
        UUID sourceDonationId
) {}