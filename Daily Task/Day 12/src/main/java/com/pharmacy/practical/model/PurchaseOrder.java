package com.pharmacy.practical.model;

import java.time.LocalDate;

/**
 * Immutable purchase intake receipt created when stock arrives from a supplier.
 */
public class PurchaseOrder extends BaseEntity {

    private static int counter = 0;

    private final String supplierId;
    private final String medicineId;
    private final String batchNumber;
    private final int quantityReceived;
    private final double unitCost;
    private final LocalDate expiryDate;

    public PurchaseOrder(String supplierId, String medicineId, String batchNumber,
                         int quantityReceived, double unitCost, LocalDate expiryDate) {
        super(nextId());
        this.supplierId = supplierId;
        this.medicineId = medicineId;
        this.batchNumber = batchNumber;
        this.quantityReceived = quantityReceived;
        this.unitCost = unitCost;
        this.expiryDate = expiryDate;
    }

    private static String nextId() {
        counter++;
        return String.format("PO-%04d", counter);
    }

    public static void resetCounter() {
        counter = 0;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public int getQuantityReceived() {
        return quantityReceived;
    }

    public double getUnitCost() {
        return unitCost;
    }

    public double getTotalCost() {
        return unitCost * quantityReceived;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    @Override
    public String toString() {
        return String.format("[%s] Sup: %-5s | Med: %-5s | Batch: %-10s | Qty: %4d | Exp: %s | Total Cost: Rs.%8.2f",
                getId(), supplierId, medicineId, batchNumber, quantityReceived, expiryDate, getTotalCost());
    }
}

