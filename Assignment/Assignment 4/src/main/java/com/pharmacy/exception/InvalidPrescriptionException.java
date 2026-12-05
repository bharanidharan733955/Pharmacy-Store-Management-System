package com.pharmacy.exception;

public class InvalidPrescriptionException extends RuntimeException {

    public InvalidPrescriptionException(String medicineId, String medicineName) {
        super(String.format("Medicine %s (%s) requires a valid prescription reference.", medicineId, medicineName));
    }
}
