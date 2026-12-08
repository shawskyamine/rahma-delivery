package com.rahma.donation.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "distribution_point_commits")
public class DistributionPointCommit extends BaseEntity {

    @Column(name = "distribution_point_id", nullable = false)
    private UUID distributionPointId;

    @Column(name = "donation_id", nullable = false)
    private UUID donationId;

    @Column(nullable = false)
    private int meals;

    public UUID getDistributionPointId() { return distributionPointId; }
    public void setDistributionPointId(UUID distributionPointId) { this.distributionPointId = distributionPointId; }
    public UUID getDonationId() { return donationId; }
    public void setDonationId(UUID donationId) { this.donationId = donationId; }
    public int getMeals() { return meals; }
    public void setMeals(int meals) { this.meals = meals; }
}