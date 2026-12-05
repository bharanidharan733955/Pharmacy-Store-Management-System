package com.pharmacy.model;

import java.time.LocalDate;
import java.util.Objects;

public class Batch implements Comparable<Batch> {

    private final String batchNumber;
    private final String medicineId;
    private final LocalDate expiryDate;
    private int quantity;

    public Batch(String batchNumber, String medicineId, LocalDate expiryDate, int quantity) {
        if (batchNumber == null || batchNumber.isBlank()) {
            throw new IllegalArgumentException("Batch number must not be blank.");
        }
        if (medicineId == null || medicineId.isBlank()) {
            throw new IllegalArgumentException("Medicine ID must not be blank.");
        }
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date must not be null.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Batch quantity cannot be negative.");
        }
        this.batchNumber = batchNumber.strip().toUpperCase();
        this.medicineId = medicineId.strip().toUpperCase();
        this.expiryDate = expiryDate;
        this.quantity = quantity;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public void deduct(int units) {
        if (units <= 0) {
            throw new IllegalArgumentException("Deduction units must be positive.");
        }
        if (units > quantity) {
            throw new IllegalStateException("Insufficient units in batch " + batchNumber);
        }
        this.quantity -= units;
    }

    public boolean isExpired(LocalDate referenceDate) {
        return expiryDate.isBefore(referenceDate);
    }

    @Override
    public int compareTo(Batch other) {
        int cmp = this.expiryDate.compareTo(other.expiryDate);
        if (cmp != 0) {
            return cmp;
        }
        return this.batchNumber.compareTo(other.batchNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Batch batch = (Batch) o;
        return Objects.equals(batchNumber, batch.batchNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(batchNumber);
    }

    @Override
    public String toString() {
        return String.format("%s | Med: %s | Exp: %s | Qty: %d",
                batchNumber, medicineId, expiryDate, quantity);
    }
}
