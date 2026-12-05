package com.pharmacy.exception;

import java.time.LocalDate;

public class ExpiredBatchException extends RuntimeException {

    public ExpiredBatchException(String medicineId, LocalDate referenceDate) {
        super(String.format("No non-expired stock available for %s as of %s.", medicineId, referenceDate));
    }
}
