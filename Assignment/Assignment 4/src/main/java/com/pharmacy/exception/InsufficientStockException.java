package com.pharmacy.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String medicineId, int requested, int available) {
        super(String.format("Insufficient eligible stock for %s: requested %d, available %d.",
                medicineId, requested, available));
    }
}
