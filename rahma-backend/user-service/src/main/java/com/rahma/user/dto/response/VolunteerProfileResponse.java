package com.rahma.user.dto.response;

import com.rahma.user.enums.VehicleType;

import java.time.Instant;
import java.util.UUID;

public record VolunteerProfileResponse(
        UUID userId,
        VehicleType vehicleType,
        int maxRadiusKm,
        boolean available,
        Double currentLatitude,
        Double currentLongitude,
        Instant lastLocationAt,
        int deliveriesCompleted,
        double rating,
        boolean idVerified
) {}