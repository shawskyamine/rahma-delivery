package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.util.UUID;

public record DeliveryFailedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID deliveryId,
        String reason
) implements DomainEvent {}
