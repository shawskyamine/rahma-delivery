package com.rahma.common.events;

import com.rahma.common.enums.Scenario;
import java.time.Instant;
import java.util.UUID;

public record CampaignContributionAddedEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Scenario scenario,
        UUID campaignId,
        double collectedQuantity,
        double collectedAmount
) implements DomainEvent {}
