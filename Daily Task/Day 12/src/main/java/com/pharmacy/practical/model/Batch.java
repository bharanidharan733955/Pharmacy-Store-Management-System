package com.pharmacy.practical.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a stock batch for a medicine supplied by a vendor.
 * Implements Comparable<Batch> for natural FEFO (First Expiry, First Out) ordering.
 */
public class Batch extends BaseEntity implements Comparable<Batch> {

    private static int counter = 0;

    private final String medicineId;
    private final String supplierId;
    private final LocalDate expiryDate;
    private int quantity;
    private final double purchaseUnitCost;

    public Batch(String medicineId, String supplierId, LocalDate expiryDate, int quantity, double purchaseUnitCost) {
        this(null, medicineId, supplierId, expiryDate, quantity, purchaseUnitCost);
    }

    public Batch(String batchNumber, String medicineId, String supplierId,
                 LocalDate expiryDate, int quantity, double purchaseUnitCost) {
        super(resolveBatchNumber(batchNumber));
        if (medicineId == null || medicineId.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine ID must not be blank.");
        }
        if (supplierId == null || supplierId.trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier ID must not be blank.");
        }
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date must not be null.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Batch quantity cannot be negative.");
        }
        if (purchaseUnitCost < 0) {
            throw new IllegalArgumentException("Purchase unit cost cannot be negative.");
        }
        this.medicineId = medicineId.trim().toUpperCase();
        this.supplierId = supplierId.trim().toUpperCase();
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.purchaseUnitCost = purchaseUnitCost;
    }

    private static String resolveBatchNumber(String batchNumber) {
        counter++;
        if (batchNumber != null && !batchNumber.trim().isEmpty()) {
            return batchNumber.trim();
        }
        return String.format("BAT-%04d", counter);
    }

    public static void resetCounter() {
        counter = 0;
    }

    public String getBatchNumber() {
        return getId();
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPurchaseUnitCost() {
        return purchaseUnitCost;
    }

    public void deduct(int units) {
        if (units <= 0) {
            throw new IllegalArgumentException("Deduction units must be positive.");
        }
        if (units > this.quantity) {
            throw new IllegalStateException("Insufficient quantity in batch " + getBatchNumber());
        }
        this.quantity -= units;
    }

    public void restore(int units) {
        if (units <= 0) {
            throw new IllegalArgumentException("Restore units must be positive.");
        }
        this.quantity += units;
    }

    public boolean isExpired(LocalDate referenceDate) {
        return expiryDate.isBefore(referenceDate);
    }

    public boolean isExpiringWithinDays(LocalDate referenceDate, int days) {
        if (isExpired(referenceDate)) {
            return false;
        }
        long daysUntilExpiry = ChronoUnit.DAYS.between(referenceDate, expiryDate);
        return daysUntilExpiry <= days;
    }

    public String getStatusLabel(LocalDate referenceDate) {
        if (isExpired(referenceDate)) {
            return "EXPIRED";
        }
        if (isExpiringWithinDays(referenceDate, 30)) {
            return "EXPIRING_SOON";
        }
        return "ACTIVE";
    }

    /**
     * Natural FEFO order: earliest expiry date first; ties broken by batch number ascending.
     */
    @Override
    public int compareTo(Batch other) {
        int dateCmp = this.expiryDate.compareTo(other.expiryDate);
        if (dateCmp != 0) {
            return dateCmp;
        }
        return this.getBatchNumber().compareTo(other.getBatchNumber());
    }

    @Override
    public String toString() {
        return String.format("%-10s | Med: %-5s | Sup: %-5s | Exp: %s | Qty: %4d | Cost: Rs.%6.2f | Status: %s",
                getBatchNumber(), medicineId, supplierId, expiryDate, quantity,
                purchaseUnitCost, getStatusLabel(LocalDate.now()));
    }
}

