package com.pharmacy.practical.exception;

import java.time.LocalDate;

/**
 * Thrown when an operation attempts to intake or sell an expired medicine batch.
 */
public class ExpiredBatchException extends PharmacyBusinessException {

    public ExpiredBatchException(String message) {
        super("EXPIRED_BATCH", message);
    }

    public ExpiredBatchException(String batchNumber, String medicineId, LocalDate expiryDate) {
        super("EXPIRED_BATCH",
                String.format("Batch %s (%s) expired on %s and cannot be sold or received.",
                        batchNumber, medicineId, expiryDate));
    }
}

