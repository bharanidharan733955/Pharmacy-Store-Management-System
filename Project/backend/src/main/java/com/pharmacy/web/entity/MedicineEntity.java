package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "medicines",
        indexes = {
                @Index(name = "idx_medicines_category", columnList = "category"),
                @Index(name = "idx_medicines_active", columnList = "active")
        }
)
public class MedicineEntity {

    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private double unitPrice;

    @Column(nullable = false)
    private boolean requiresPrescription;

    private Boolean active = true;

    private Double gstPercent = 12.0;

    private Double profitPercentage = 25.0;

    private Integer reorderLevel = 20;

    protected MedicineEntity() {
    }

    public MedicineEntity(String id, String name, String category, double unitPrice, boolean requiresPrescription) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.requiresPrescription = requiresPrescription;
        this.active = true;
        this.gstPercent = 12.0;
        this.reorderLevel = 20;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public boolean isRequiresPrescription() {
        return requiresPrescription;
    }

    public void setRequiresPrescription(boolean requiresPrescription) {
        this.requiresPrescription = requiresPrescription;
    }

    public boolean isActive() {
        return active == null || active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public double getGstPercent() {
        return gstPercent == null ? 12.0 : gstPercent;
    }

    public void setGstPercent(double gstPercent) {
        this.gstPercent = gstPercent;
    }

    public int getReorderLevel() {
        return reorderLevel == null ? 20 : reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public double getProfitPercentage() {
        return profitPercentage == null ? 25.0 : profitPercentage;
    }

    public void setProfitPercentage(double profitPercentage) {
        this.profitPercentage = profitPercentage;
    }
}
