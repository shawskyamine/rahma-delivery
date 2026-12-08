package com.rahma.inventory.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StockItemResponse(
        UUID id,
        UUID warehouseId,
        UUID productId,
        BigDecimal quantity,
        BigDecimal reservedQuantity,
        BigDecimal availableQuantity,
        BigDecimal minThreshold,
        String batchNumber,
        LocalDate expiryDate,
        UUID sourceDonationId,
        Instant updatedAt
) {}