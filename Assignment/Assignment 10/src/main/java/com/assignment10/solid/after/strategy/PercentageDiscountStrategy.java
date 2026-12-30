package com.assignment10.solid.after.strategy;

public class PercentageDiscountStrategy implements DiscountStrategy {
    private final double percent;

    public PercentageDiscountStrategy(double percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Percent must be between 0 and 100");
        }
        this.percent = percent;
    }

    @Override
    public double applyDiscount(double amount) {
        return amount - (amount * percent / 100.0);
    }
}
