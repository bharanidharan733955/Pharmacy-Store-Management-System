package com.pharmacy.practical.strategy;

public class NoDiscountStrategy implements DiscountStrategy {

    @Override
    public double calculateDiscount(double subtotal, int totalUnits) {
        return 0.0;
    }

    @Override
    public String getDisplayName() {
        return "Standard Retail (0%)";
    }
}
