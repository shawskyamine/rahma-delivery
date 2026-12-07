package com.rahma.inventory.entity;

import com.rahma.common.enums.ItemCategory;
import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(name = "name_ar")
    private String nameAr;

    @Column(name = "name_fr")
    private String nameFr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ItemCategory category;

    @Column(nullable = false, length = 16)
    private String unit;

    @Column(nullable = false)
    private boolean perishable = false;

    @Column(name = "default_shelf_life_days")
    private Integer defaultShelfLifeDays;

    private String barcode;

    @Column(nullable = false)
    private boolean essential = false;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = nameAr; }
    public String getNameFr() { return nameFr; }
    public void setNameFr(String nameFr) { this.nameFr = nameFr; }
    public ItemCategory getCategory() { return category; }
    public void setCategory(ItemCategory category) { this.category = category; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public boolean isPerishable() { return perishable; }
    public void setPerishable(boolean perishable) { this.perishable = perishable; }
    public Integer getDefaultShelfLifeDays() { return defaultShelfLifeDays; }
    public void setDefaultShelfLifeDays(Integer defaultShelfLifeDays) { this.defaultShelfLifeDays = defaultShelfLifeDays; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public boolean isEssential() { return essential; }
    public void setEssential(boolean essential) { this.essential = essential; }
}