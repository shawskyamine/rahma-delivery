package com.rahma.inventory.dto.request;

import com.rahma.common.enums.ItemCategory;
import jakarta.validation.constraints.*;

public record CreateProductRequest(
        @NotBlank String name,
        String nameAr,
        String nameFr,
        @NotNull ItemCategory category,
        @NotBlank String unit,
        boolean perishable,
        @Min(0) Integer defaultShelfLifeDays,
        String barcode,
        boolean essential
) {}