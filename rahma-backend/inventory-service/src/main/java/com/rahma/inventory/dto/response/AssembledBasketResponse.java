package com.rahma.inventory.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AssembledBasketResponse(
        UUID id,
        UUID templateId,
        UUID warehouseId,
        int quantity,
        UUID assembledBy,
        Instant assembledAt
) {}