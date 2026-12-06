package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.util.UUID;

public record StockLowEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID warehouseId,
        UUID productId,
        double quantity,
        double threshold
) implements DomainEvent {}
