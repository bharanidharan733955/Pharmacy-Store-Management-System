package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "medicines")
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

    protected MedicineEntity() {
    }

    public MedicineEntity(String id, String name, String category, double unitPrice, boolean requiresPrescription) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.requiresPrescription = requiresPrescription;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public boolean isRequiresPrescription() {
        return requiresPrescription;
    }
}
