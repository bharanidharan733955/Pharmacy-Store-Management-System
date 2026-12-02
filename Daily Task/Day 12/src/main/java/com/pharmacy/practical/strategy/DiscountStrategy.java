package com.pharmacy.practical.strategy;

/**
 * Strategy interface for polymorphic POS billing discount calculation.
 */
public interface DiscountStrategy {

    double calculateDiscount(double subtotal, int totalUnits);

    String getDisplayName();
}

