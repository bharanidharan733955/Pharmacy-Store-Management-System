package com.pharmacy.practical.strategy;

/**
 * Applies a 12% bulk discount when total units in a single invoice reach 10 or more.
 */
public class BulkPurchaseDiscountStrategy implements DiscountStrategy {

    private static final int MIN_BULK_UNITS = 10;
    private static final double RATE = 0.12;

    @Override
    public double calculateDiscount(double subtotal, int totalUnits) {
        if (totalUnits < MIN_BULK_UNITS) {
            return 0.0;
        }
        return Math.round(subtotal * RATE * 100.0) / 100.0;
    }

    @Override
    public String getDisplayName() {
        return "Bulk Purchase (12% on >=10 units)";
    }
}

