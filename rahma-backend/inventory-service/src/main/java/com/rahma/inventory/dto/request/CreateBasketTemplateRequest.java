package com.rahma.inventory.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateBasketTemplateRequest(
        @NotBlank String name,
        String description,
        @Min(1) Integer targetHouseholdSize,
        @NotEmpty List<Item> items
) {
    public record Item(
            @NotNull UUID productId,
            @NotNull @DecimalMin(value = "0.001") BigDecimal quantity
    ) {}
}