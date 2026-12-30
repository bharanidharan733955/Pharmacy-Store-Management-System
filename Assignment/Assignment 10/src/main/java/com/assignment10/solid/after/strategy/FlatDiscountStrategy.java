package com.assignment10.solid.after.strategy;

public class FlatDiscountStrategy implements DiscountStrategy {
    private final double flatAmount;

    public FlatDiscountStrategy(double flatAmount) {
        if (flatAmount < 0) {
            throw new IllegalArgumentException("Flat discount cannot be negative");
        }
        this.flatAmount = flatAmount;
    }

    @Override
    public double applyDiscount(double amount) {
        return Math.max(0.0, amount - flatAmount);
    }
}
