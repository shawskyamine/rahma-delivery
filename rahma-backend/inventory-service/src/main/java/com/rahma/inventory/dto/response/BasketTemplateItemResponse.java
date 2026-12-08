package com.rahma.inventory.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record BasketTemplateItemResponse(
        UUID id,
        UUID productId,
        BigDecimal quantity
) {}