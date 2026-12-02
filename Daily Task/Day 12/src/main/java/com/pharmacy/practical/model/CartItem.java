package com.pharmacy.practical.model;

/**
 * Immutable value object representing a medicine item requested during POS billing.
 */
public final class CartItem {

    private final String medicineId;
    private final int quantity;

    public CartItem(String medicineId, int quantity) {
        if (medicineId == null || medicineId.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine ID must not be blank.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Requested quantity must be positive.");
        }
        this.medicineId = medicineId.trim().toUpperCase();
        this.quantity = quantity;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return medicineId + " x " + quantity;
    }
}

