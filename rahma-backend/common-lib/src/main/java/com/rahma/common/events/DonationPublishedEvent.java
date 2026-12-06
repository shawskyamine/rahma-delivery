package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DonationPublishedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID donationId,
        UUID donorId,
        String type,
        List<Item> items,
        Pickup pickup,
        Instant expiresAt
) implements DomainEvent {
    public record Item(String category, String productName, double quantity, String unit) {}
    public record Pickup(double latitude, double longitude) {}
}
