package com.pharmacy.practical.model;

import java.util.Collections;
import java.util.List;

/**
 * Represents one billed line item on a customer POS Invoice with FEFO batch traceability.
 */
public final class InvoiceLineItem {

    private final String medicineId;
    private final String medicineName;
    private final int quantity;
    private final double unitPrice;
    private final double lineSubtotal;
    private final List<BatchAllocation> batchAllocations;

    public InvoiceLineItem(String medicineId, String medicineName, int quantity,
                           double unitPrice, List<BatchAllocation> batchAllocations) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineSubtotal = unitPrice * quantity;
        this.batchAllocations = List.copyOf(batchAllocations);
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineSubtotal() {
        return lineSubtotal;
    }

    public List<BatchAllocation> getBatchAllocations() {
        return Collections.unmodifiableList(batchAllocations);
    }

    @Override
    public String toString() {
        return String.format("%-5s | %-20s | Qty: %3d | Unit: Rs.%6.2f | Sub: Rs.%8.2f | FEFO: %s",
                medicineId, medicineName, quantity, unitPrice, lineSubtotal, batchAllocations);
    }
}

