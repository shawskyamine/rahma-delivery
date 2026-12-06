package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MatchApprovedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID matchId,
        UUID donationId,
        UUID warehouseId,
        UUID aidRequestId,
        List<Item> items,
        Pickup pickup,
        Dropoff dropoff
) implements DomainEvent {
    public record Item(String category, String productName, double quantity, String unit) {}
    public record Pickup(double latitude, double longitude) {}
    public record Dropoff(double latitude, double longitude) {}
}
