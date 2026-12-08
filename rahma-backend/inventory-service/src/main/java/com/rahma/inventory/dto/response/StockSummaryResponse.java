package com.rahma.inventory.dto.response;

import com.rahma.common.enums.ItemCategory;
import java.math.BigDecimal;

public record StockSummaryResponse(
        ItemCategory category,
        BigDecimal totalQuantity
) {}