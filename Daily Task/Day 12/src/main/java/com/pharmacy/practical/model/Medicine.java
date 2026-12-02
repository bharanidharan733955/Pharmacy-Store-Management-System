package com.pharmacy.practical.model;

/**
 * Represents a catalog medicine with pricing and prescription classification.
 * Demonstrates encapsulation, constructor chaining, and static counter ID generation.
 */
public class Medicine extends BaseEntity {

    private static int counter = 0;

    private String name;
    private String category;
    private double unitPrice;
    private boolean requiresPrescription;

    public Medicine(String name) {
        this(name, "GENERAL", 10.00);
    }

    public Medicine(String name, String category, double unitPrice) {
        this(null, name, category, unitPrice, false);
    }

    public Medicine(String id, String name, String category, double unitPrice, boolean requiresPrescription) {
        super(resolveId(id));
        setName(name);
        setCategory(category);
        setUnitPrice(unitPrice);
        this.requiresPrescription = requiresPrescription;
    }

    private static String resolveId(String id) {
        counter++;
        if (id != null && !id.trim().isEmpty()) {
            return id.trim();
        }
        return String.format("M%03d", 100 + counter);
    }

    public static void resetCounter() {
        counter = 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine name must not be blank.");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine category must not be blank.");
        }
        this.category = category.trim();
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }
        this.unitPrice = unitPrice;
    }

    public boolean isRequiresPrescription() {
        return requiresPrescription;
    }

    public void setRequiresPrescription(boolean requiresPrescription) {
        this.requiresPrescription = requiresPrescription;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | Category: %-14s | Price: Rs.%7.2f | Rx: %s",
                getId(), name, category, unitPrice, requiresPrescription ? "YES (Schedule)" : "NO (OTC)");
    }
}

