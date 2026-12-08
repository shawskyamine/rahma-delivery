package com.rahma.donation.entity;

import com.rahma.common.enums.Scenario;
import com.rahma.donation.enums.DonationStatus;
import com.rahma.donation.enums.DonationType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "donations")
public class Donation extends BaseEntity {

    @Column(name = "donor_id", nullable = false)
    private UUID donorId;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "campaign_id")
    private UUID campaignId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DonationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DonationStatus status = DonationStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Scenario scenario = Scenario.MOROCCO_RAMADAN;

    @Column(name = "pickup_address", length = 512)
    private String pickupAddress;

    @Column(name = "pickup_latitude")
    private Double pickupLatitude;

    @Column(name = "pickup_longitude")
    private Double pickupLongitude;

    @Column(name = "pickup_window_start")
    private Instant pickupWindowStart;

    @Column(name = "pickup_window_end")
    private Instant pickupWindowEnd;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(length = 8)
    private String currency;

    @Column(nullable = false)
    private boolean anonymous = false;

    @Column(length = 2048)
    private String notes;

    @Column(name = "published_at")
    private Instant publishedAt;

    public UUID getDonorId() { return donorId; }
    public void setDonorId(UUID donorId) { this.donorId = donorId; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getCampaignId() { return campaignId; }
    public void setCampaignId(UUID campaignId) { this.campaignId = campaignId; }
    public DonationType getType() { return type; }
    public void setType(DonationType type) { this.type = type; }
    public DonationStatus getStatus() { return status; }
    public void setStatus(DonationStatus status) { this.status = status; }
    public Scenario getScenario() { return scenario; }
    public void setScenario(Scenario scenario) { this.scenario = scenario; }
    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }
    public Double getPickupLatitude() { return pickupLatitude; }
    public void setPickupLatitude(Double pickupLatitude) { this.pickupLatitude = pickupLatitude; }
    public Double getPickupLongitude() { return pickupLongitude; }
    public void setPickupLongitude(Double pickupLongitude) { this.pickupLongitude = pickupLongitude; }
    public Instant getPickupWindowStart() { return pickupWindowStart; }
    public void setPickupWindowStart(Instant pickupWindowStart) { this.pickupWindowStart = pickupWindowStart; }
    public Instant getPickupWindowEnd() { return pickupWindowEnd; }
    public void setPickupWindowEnd(Instant pickupWindowEnd) { this.pickupWindowEnd = pickupWindowEnd; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public boolean isAnonymous() { return anonymous; }
    public void setAnonymous(boolean anonymous) { this.anonymous = anonymous; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
}