package com.rahma.user.dto.response;

import com.rahma.user.enums.OrganizationType;

import java.time.Instant;
import java.util.UUID;

public record OrganizationResponse(
        UUID id,
        String name,
        OrganizationType type,
        String registrationNumber,
        String address,
        String city,
        Double latitude,
        Double longitude,
        String contactEmail,
        String contactPhone,
        boolean verified,
        Instant verifiedAt,
        String logoUrl
) {}