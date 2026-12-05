package com.pharmacy.app;

import com.pharmacy.model.Batch;
import com.pharmacy.model.Invoice;
import com.pharmacy.model.Medicine;
import com.pharmacy.service.PharmacyInventoryService;

import java.time.LocalDate;

public class PharmacyApp {

    public static void main(String[] args) {
        PharmacyInventoryService service = new PharmacyInventoryService();
        LocalDate today = service.today();

        service.addMedicine(new Medicine("M101", "Paracetamol 500mg", "Analgesic", 15.50, false));
        service.addMedicine(new Medicine("M102", "Amoxicillin 250mg", "Antibiotic", 45.00, true));

        service.addBatch(new Batch("BAT-01", "M101", today.plusDays(15), 10));
        service.addBatch(new Batch("BAT-02", "M101", today.plusMonths(6), 30));
        service.addBatch(new Batch("BAT-EXP", "M101", today.minusDays(2), 20));
        service.addBatch(new Batch("BAT-03", "M102", today.plusMonths(9), 25));

        System.out.println("=== PHARMACY STORE SYSTEM (ASSIGNMENT 4) ===");
        System.out.println("Eligible M101 Stock: " + service.getEligibleStock("M101"));

        Invoice inv1 = service.billMedicine("M101", 14, null);
        System.out.println("Generated Invoice 1: " + inv1);

        Invoice inv2 = service.billMedicine("M102", 4, "RX-2026-119");
        System.out.println("Generated Invoice 2: " + inv2);

        int purged = service.removeExpiredBatches();
        System.out.println("Expired Batches Purged: " + purged);
        System.out.println("Remaining M101 Stock  : " + service.getEligibleStock("M101"));
    }
}
