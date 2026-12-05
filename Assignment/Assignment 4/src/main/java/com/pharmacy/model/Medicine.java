package com.pharmacy.model;

import java.util.Objects;

public class Medicine {

    private final String id;
    private final String name;
    private final String category;
    private final double unitPrice;
    private final boolean requiresPrescription;

    public Medicine(String id, String name, String category, double unitPrice, boolean requiresPrescription) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Medicine ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medicine name must not be blank.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Medicine category must not be blank.");
        }
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be positive.");
        }
        this.id = id.strip().toUpperCase();
        this.name = name.strip();
        this.category = category.strip();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Medicine medicine = (Medicine) o;
        return Objects.equals(id, medicine.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Rs.%.2f | Rx: %s",
                id, name, category, unitPrice, requiresPrescription ? "YES" : "NO");
    }
}
