package com.rahma.inventory.dto.request;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record CreateWarehouseRequest(
        @NotBlank String name,
        String address,
        String city,
        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
        @Min(0) Integer capacityUnits,
        UUID managerUserId
) {}