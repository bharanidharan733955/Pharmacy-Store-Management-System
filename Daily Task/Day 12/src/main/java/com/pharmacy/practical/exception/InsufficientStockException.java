package com.pharmacy.practical.exception;

/**
 * Thrown when saleable (non-expired) stock is insufficient to fulfill a POS request.
 */
public class InsufficientStockException extends PharmacyBusinessException {

    private final String medicineId;
    private final int requestedUnits;
    private final int availableUnits;

    public InsufficientStockException(String medicineId, int requestedUnits, int availableUnits) {
        super("INSUFFICIENT_STOCK",
                String.format("Insufficient non-expired stock for %s: requested %d, available %d.",
                        medicineId, requestedUnits, availableUnits));
        this.medicineId = medicineId;
        this.requestedUnits = requestedUnits;
        this.availableUnits = availableUnits;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public int getRequestedUnits() {
        return requestedUnits;
    }

    public int getAvailableUnits() {
        return availableUnits;
    }
}

