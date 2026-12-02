package com.pharmacy.practical.strategy;

public interface DiscountStrategy {

    double calculateDiscount(double subtotal, int totalUnits);

    String getDisplayName();
}
