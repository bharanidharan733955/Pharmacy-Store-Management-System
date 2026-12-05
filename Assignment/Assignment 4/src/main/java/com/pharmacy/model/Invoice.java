package com.pharmacy.model;

import java.time.LocalDateTime;
import java.util.List;

public record Invoice(
        String invoiceId,
        String medicineId,
        String medicineName,
        int quantity,
        double totalAmount,
        String prescriptionRef,
        List<String> allocatedBatches,
        LocalDateTime issuedAt
) {

    public Invoice {
        allocatedBatches = List.copyOf(allocatedBatches);
    }
}
