package com.rahma.inventory.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "basket_templates")
public class BasketTemplate extends BaseEntity {

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    @Column(length = 1024)
    private String description;

    @Column(name = "target_household_size", nullable = false)
    private int targetHouseholdSize = 4;

    @Column(nullable = false)
    private boolean active = true;

    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getTargetHouseholdSize() { return targetHouseholdSize; }
    public void setTargetHouseholdSize(int targetHouseholdSize) { this.targetHouseholdSize = targetHouseholdSize; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}