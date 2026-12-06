package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.util.UUID;

public record DeliveryCompletedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID deliveryId,
        UUID volunteerId,
        UUID donationId
) implements DomainEvent {}
