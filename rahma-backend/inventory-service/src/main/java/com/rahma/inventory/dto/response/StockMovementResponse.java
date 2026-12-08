package com.rahma.inventory.dto.response;

import com.rahma.inventory.enums.MovementType;
import com.rahma.inventory.enums.ReferenceType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record StockMovementResponse(
        UUID id,
        UUID stockItemId,
        MovementType type,
        BigDecimal quantity,
        ReferenceType referenceType,
        UUID referenceId,
        UUID performedBy,
        String reason,
        Instant createdAt
) {}