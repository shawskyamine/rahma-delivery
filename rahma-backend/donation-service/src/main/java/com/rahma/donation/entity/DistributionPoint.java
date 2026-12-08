package com.rahma.donation.entity;

import jakarta.persistence.*;
import org.locationtech.jts.geom.Point;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "distribution_points")
public class DistributionPoint extends BaseEntity {

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    @Column(length = 512)
    private String address;

    private String city;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(columnDefinition = "geography(Point,4326)")
    private Point location;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "service_start_time", nullable = false)
    private LocalTime serviceStartTime;

    @Column(name = "meals_capacity", nullable = false)
    private int mealsCapacity = 0;

    @Column(name = "meals_committed", nullable = false)
    private int mealsCommitted = 0;

    @Column(nullable = false)
    private boolean active = true;

    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Point getLocation() { return location; }
    public void setLocation(Point location) { this.location = location; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getServiceStartTime() { return serviceStartTime; }
    public void setServiceStartTime(LocalTime serviceStartTime) { this.serviceStartTime = serviceStartTime; }
    public int getMealsCapacity() { return mealsCapacity; }
    public void setMealsCapacity(int mealsCapacity) { this.mealsCapacity = mealsCapacity; }
    public int getMealsCommitted() { return mealsCommitted; }
    public void setMealsCommitted(int mealsCommitted) { this.mealsCommitted = mealsCommitted; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}