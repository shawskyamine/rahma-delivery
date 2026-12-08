package com.rahma.inventory.dto.response;

import java.util.List;
import java.util.UUID;

public record BasketTemplateResponse(
        UUID id,
        UUID organizationId,
        String name,
        String description,
        int targetHouseholdSize,
        boolean active,
        List<BasketTemplateItemResponse> items
) {}