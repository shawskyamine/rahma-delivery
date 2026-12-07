package com.rahma.user.dto.request;

import com.rahma.user.enums.VehicleType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateAvailabilityRequest(
        @NotNull Boolean available,

        @Min(1) @Max(100)
        Integer maxRadiusKm,

        VehicleType vehicleType
) {}