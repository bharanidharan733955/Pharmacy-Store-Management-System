package com.pharmacy.practical.model;

import java.time.LocalDate;

/**
 * Tracks how many units were drawn from a specific batch during FEFO POS dispatch.
 */
public final class BatchAllocation {

    private final String batchNumber;
    private final LocalDate expiryDate;
    private final int allocatedUnits;

    public BatchAllocation(String batchNumber, LocalDate expiryDate, int allocatedUnits) {
        this.batchNumber = batchNumber;
        this.expiryDate = expiryDate;
        this.allocatedUnits = allocatedUnits;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public int getAllocatedUnits() {
        return allocatedUnits;
    }

    @Override
    public String toString() {
        return String.format("%s(exp %s) x%d", batchNumber, expiryDate, allocatedUnits);
    }
}

