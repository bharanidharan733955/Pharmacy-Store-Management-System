package com.assignment10.solid.after.strategy;

/**
 * Strategy Pattern: interchangeable discount calculation algorithms.
 */
public interface DiscountStrategy {
    double applyDiscount(double amount);
}
