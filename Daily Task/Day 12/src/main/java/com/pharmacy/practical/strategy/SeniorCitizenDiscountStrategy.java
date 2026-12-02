package com.pharmacy.practical.strategy;

/**
 * Applies a 10% senior citizen welfare discount on the invoice subtotal.
 */
public class SeniorCitizenDiscountStrategy implements DiscountStrategy {

    private static final double RATE = 0.10;

    @Override
    public double calculateDiscount(double subtotal, int totalUnits) {
        return Math.round(subtotal * RATE * 100.0) / 100.0;
    }

    @Override
    public String getDisplayName() {
        return "Senior Citizen (10%)";
    }
}

