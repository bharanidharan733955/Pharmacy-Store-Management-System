package com.pharmacy.practical.service;

import com.pharmacy.practical.exception.ExpiredBatchException;
import com.pharmacy.practical.exception.InsufficientStockException;
import com.pharmacy.practical.exception.InvalidPrescriptionException;
import com.pharmacy.practical.exception.PharmacyBusinessException;
import com.pharmacy.practical.model.Batch;
import com.pharmacy.practical.model.BatchAllocation;
import com.pharmacy.practical.model.CartItem;
import com.pharmacy.practical.model.Invoice;
import com.pharmacy.practical.model.InvoiceLineItem;
import com.pharmacy.practical.model.Medicine;
import com.pharmacy.practical.strategy.DiscountStrategy;
import com.pharmacy.practical.strategy.NoDiscountStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * Core Flow 2 Service: POS Billing, Prescription Enforcement & Atomic FEFO Stock Dispatch.
 */
public class PosBillingService {

    private final InventoryService inventoryService;
    private final AuditLogService auditLogService;
    private final List<Invoice> invoices = new ArrayList<>();

    public PosBillingService(InventoryService inventoryService, AuditLogService auditLogService) {
        this.inventoryService = inventoryService;
        this.auditLogService = auditLogService;
    }

    /**
     * Executes an atomic multi-item POS checkout:
     * 1. Consolidates requested quantities per medicine.
     * 2. Enforces BR-2 (Prescription reference required for scheduled medicines).
     * 3. Plans FEFO allocations across non-expired batches (BR-1) using a PriorityQueue.
     * 4. Commits batch deductions atomically (or leaves stock untouched on any failure).
     * 5. Applies polymorphic DiscountStrategy and records guaranteed audit entry in finally.
     */
    public Invoice processCheckout(String customerName,
                                   List<CartItem> cartItems,
                                   String prescriptionReference,
                                   DiscountStrategy discountStrategy)
            throws PharmacyBusinessException {

        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart must contain at least one item.");
        }

        DiscountStrategy effectiveDiscount =
                (discountStrategy != null) ? discountStrategy : new NoDiscountStrategy();
        String outcome = "REJECTED";
        String auditDetail = "";

        try {
            // Consolidate duplicate medicine rows so stock validation is cumulative
            Map<String, Integer> consolidatedCart = new LinkedHashMap<>();
            for (CartItem item : cartItems) {
                consolidatedCart.merge(item.getMedicineId(), item.getQuantity(), Integer::sum);
            }

            // Phase 1: Validate all rules and build FEFO allocation plan without mutating stock
            List<PlannedLine> plannedLines = new ArrayList<>();
            double subtotal = 0.0;
            int totalUnits = 0;

            for (Map.Entry<String, Integer> entry : consolidatedCart.entrySet()) {
                String medId = entry.getKey();
                int requestedQty = entry.getValue();

                Medicine medicine = inventoryService.getMedicineOrThrow(medId);

                // Business Rule 2: Scheduled Rx medicines require a non-blank prescription reference
                if (medicine.isRequiresPrescription()
                        && (prescriptionReference == null || prescriptionReference.trim().isEmpty())) {
                    throw new InvalidPrescriptionException(medicine.getId(), medicine.getName());
                }

                // Business Rule 1: Eligible non-expired batches ordered by FEFO min-heap
                PriorityQueue<Batch> fefoQueue = new PriorityQueue<>(inventoryService.getEligibleBatchesByFEFO(medId));
                int eligibleStock = fefoQueue.stream().mapToInt(Batch::getQuantity).sum();

                if (eligibleStock == 0 && inventoryService.hasExpiredStockForMedicine(medId)) {
                    throw new ExpiredBatchException(
                            "Cannot bill " + medicine.getId() + " (" + medicine.getName()
                                    + "): all available stock has expired.");
                }
                if (eligibleStock < requestedQty) {
                    throw new InsufficientStockException(medicine.getId(), requestedQty, eligibleStock);
                }

                List<PlannedDeduction> batchPlan = planFefoDeduction(fefoQueue, requestedQty);
                plannedLines.add(new PlannedLine(medicine, requestedQty, batchPlan));
                subtotal += medicine.getUnitPrice() * requestedQty;
                totalUnits += requestedQty;
            }

            // Phase 2: Commit stock deductions (with rollback safety net)
            List<PlannedDeduction> committedDeductions = new ArrayList<>();
            List<InvoiceLineItem> invoiceLines = new ArrayList<>();
            try {
                for (PlannedLine line : plannedLines) {
                    List<BatchAllocation> allocations = new ArrayList<>();
                    for (PlannedDeduction deduction : line.deductions) {
                        deduction.batch.deduct(deduction.units);
                        committedDeductions.add(deduction);
                        allocations.add(new BatchAllocation(
                                deduction.batch.getBatchNumber(),
                                deduction.batch.getExpiryDate(),
                                deduction.units
                        ));
                    }
                    invoiceLines.add(new InvoiceLineItem(
                            line.medicine.getId(),
                            line.medicine.getName(),
                            line.quantity,
                            line.medicine.getUnitPrice(),
                            allocations
                    ));
                }
            } catch (RuntimeException commitError) {
                for (PlannedDeduction committed : committedDeductions) {
                    committed.batch.restore(committed.units);
                }
                throw commitError;
            }

            double discountAmount = effectiveDiscount.calculateDiscount(subtotal, totalUnits);
            Invoice invoice = new Invoice(
                    customerName,
                    prescriptionReference,
                    effectiveDiscount.getDisplayName(),
                    subtotal,
                    discountAmount,
                    invoiceLines
            );
            invoices.add(invoice);

            outcome = "CONFIRMED";
            auditDetail = String.format("%s | Customer: %s | Units: %d | Net: Rs.%.2f",
                    invoice.getId(), invoice.getCustomerName(), totalUnits, invoice.getNetPayable());
            return invoice;

        } catch (PharmacyBusinessException | RuntimeException ex) {
            auditDetail = ex.getMessage();
            throw ex;
        } finally {
            auditLogService.record("POS_CHECKOUT", outcome, auditDetail);
        }
    }

    private List<PlannedDeduction> planFefoDeduction(PriorityQueue<Batch> fefoQueue, int requestedQty) {
        List<PlannedDeduction> plan = new ArrayList<>();
        int remaining = requestedQty;
        while (remaining > 0 && !fefoQueue.isEmpty()) {
            Batch batch = fefoQueue.poll();
            int take = Math.min(batch.getQuantity(), remaining);
            if (take > 0) {
                plan.add(new PlannedDeduction(batch, take));
                remaining -= take;
            }
        }
        return plan;
    }

    public List<Invoice> getAllInvoices() {
        return Collections.unmodifiableList(invoices);
    }

    public double getTotalRevenue() {
        return invoices.stream().mapToDouble(Invoice::getNetPayable).sum();
    }

    /**
     * Aggregates total units sold per medicine name in alphabetical order using TreeMap + Map.merge().
     */
    public NavigableMap<String, Integer> getUnitsSoldByMedicineReport() {
        NavigableMap<String, Integer> report = new TreeMap<>();
        for (Invoice invoice : invoices) {
            for (InvoiceLineItem line : invoice.getLineItems()) {
                report.merge(line.getMedicineName(), line.getQuantity(), Integer::sum);
            }
        }
        return Collections.unmodifiableNavigableMap(report);
    }

    private record PlannedDeduction(Batch batch, int units) {
    }

    private record PlannedLine(Medicine medicine, int quantity, List<PlannedDeduction> deductions) {
    }
}

