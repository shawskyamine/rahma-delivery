package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AidRequestCreatedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID requestId,
        UUID beneficiaryId,
        String urgency,
        List<Item> items,
        Location location
) implements DomainEvent {
    public record Item(String category, double quantity, String unit) {}
    public record Location(double latitude, double longitude) {}
}
