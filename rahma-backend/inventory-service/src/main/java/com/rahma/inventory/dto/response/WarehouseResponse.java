package com.rahma.inventory.dto.response;

import java.time.Instant;
import java.util.UUID;

public record WarehouseResponse(
        UUID id,
        UUID organizationId,
        String name,
        String address,
        String city,
        Double latitude,
        Double longitude,
        int capacityUnits,
        UUID managerUserId,
        boolean active,
        Instant createdAt
) {}