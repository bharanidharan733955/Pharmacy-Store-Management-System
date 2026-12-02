package com.analytics.model;

public record OrderLine(String productName, String category, int quantity, double unitPrice) {

    public OrderLine {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        productName = productName.trim();
        category = category.trim();
    }

    public double lineRevenue() {
        return quantity * unitPrice;
    }
}
