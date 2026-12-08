package com.rahma.inventory.dto.response;

import com.rahma.common.enums.ItemCategory;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String nameAr,
        String nameFr,
        ItemCategory category,
        String unit,
        boolean perishable,
        Integer defaultShelfLifeDays,
        String barcode,
        boolean essential
) {}