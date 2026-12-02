package com.pharmacy.practical.exception;

public class InvalidPrescriptionException extends PharmacyBusinessException {

    private final String medicineId;

    public InvalidPrescriptionException(String medicineId, String medicineName) {
        super("PRESCRIPTION_REQUIRED",
                String.format("Medicine %s (%s) is a scheduled Rx item and requires a valid prescription reference.",
                        medicineId, medicineName));
        this.medicineId = medicineId;
    }

    public String getMedicineId() {
        return medicineId;
    }
}
