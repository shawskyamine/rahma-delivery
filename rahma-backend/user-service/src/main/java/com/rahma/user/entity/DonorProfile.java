package com.rahma.user.entity;

import com.rahma.user.enums.DonorType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "donor_profiles")
public class DonorProfile {

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "donor_type", nullable = false, length = 16)
    private DonorType donorType;

    @Column(name = "total_donations_count", nullable = false)
    private int totalDonationsCount = 0;

    @Column(name = "anonymous_by_default", nullable = false)
    private boolean anonymousByDefault = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public DonorType getDonorType() { return donorType; }
    public void setDonorType(DonorType donorType) { this.donorType = donorType; }
    public int getTotalDonationsCount() { return totalDonationsCount; }
    public void setTotalDonationsCount(int totalDonationsCount) { this.totalDonationsCount = totalDonationsCount; }
    public boolean isAnonymousByDefault() { return anonymousByDefault; }
    public void setAnonymousByDefault(boolean anonymousByDefault) { this.anonymousByDefault = anonymousByDefault; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}