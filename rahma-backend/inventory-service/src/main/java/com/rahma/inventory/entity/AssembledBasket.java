package com.rahma.inventory.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "assembled_baskets")
public class AssembledBasket extends BaseEntity {

    @Column(name = "template_id", nullable = false)
    private UUID templateId;

    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "assembled_by", nullable = false)
    private UUID assembledBy;

    @Column(name = "assembled_at", nullable = false)
    private Instant assembledAt = Instant.now();

    public UUID getTemplateId() { return templateId; }
    public void setTemplateId(UUID templateId) { this.templateId = templateId; }
    public UUID getWarehouseId() { return warehouseId; }
    public void setWarehouseId(UUID warehouseId) { this.warehouseId = warehouseId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public UUID getAssembledBy() { return assembledBy; }
    public void setAssembledBy(UUID assembledBy) { this.assembledBy = assembledBy; }
    public Instant getAssembledAt() { return assembledAt; }
    public void setAssembledAt(Instant assembledAt) { this.assembledAt = assembledAt; }
}