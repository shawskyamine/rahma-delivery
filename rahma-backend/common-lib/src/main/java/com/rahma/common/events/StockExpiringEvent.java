package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StockExpiringEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID warehouseId,
        UUID productId,
        double quantity,
        LocalDate expiryDate
) implements DomainEvent {}
