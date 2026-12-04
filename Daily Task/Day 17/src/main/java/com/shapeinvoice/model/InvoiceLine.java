package com.shapeinvoice.model;

public record InvoiceLine(String itemName, int quantity, double unitPrice) {

    public InvoiceLine {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        itemName = itemName.strip();
    }

    public double lineTotal() {
        return quantity * unitPrice;
    }
}
