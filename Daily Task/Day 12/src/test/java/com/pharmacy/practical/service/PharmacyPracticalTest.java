package com.pharmacy.practical.service;

import com.pharmacy.practical.exception.EntityNotFoundException;
import com.pharmacy.practical.exception.ExpiredBatchException;
import com.pharmacy.practical.exception.InsufficientStockException;
import com.pharmacy.practical.exception.InvalidPrescriptionException;
import com.pharmacy.practical.model.Batch;
import com.pharmacy.practical.model.CartItem;
import com.pharmacy.practical.model.Invoice;
import com.pharmacy.practical.model.InvoiceLineItem;
import com.pharmacy.practical.model.Medicine;
import com.pharmacy.practical.model.PurchaseOrder;
import com.pharmacy.practical.model.Supplier;
import com.pharmacy.practical.strategy.BulkPurchaseDiscountStrategy;
import com.pharmacy.practical.strategy.NoDiscountStrategy;
import com.pharmacy.practical.strategy.SeniorCitizenDiscountStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NavigableMap;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 12 - A1 Core Java Practical Unit Tests")
public class PharmacyPracticalTest {

    private static final LocalDate FIXED_TODAY = LocalDate.of(2026, 12, 1);
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);

    private AuditLogService auditLogService;
    private InventoryService inventoryService;
    private PosBillingService posBillingService;

    @BeforeEach
    void setUp() {
        Medicine.resetCounter();
        Supplier.resetCounter();
        Batch.resetCounter();
        PurchaseOrder.resetCounter();
        Invoice.resetCounter();

        auditLogService = new AuditLogService();
        inventoryService = new InventoryService(auditLogService, FIXED_CLOCK);
        posBillingService = new PosBillingService(inventoryService, auditLogService);

        inventoryService.registerMedicine(new Medicine("M101", "Paracetamol 500mg", "Analgesic", 15.00, false));
        inventoryService.registerMedicine(new Medicine("M102", "Amoxicillin 250mg", "Antibiotic", 45.00, true));
        inventoryService.registerMedicine(new Medicine("M103", "Cetirizine 10mg", "Antihistamine", 12.00, false));

        inventoryService.registerSupplier(new Supplier("S101", "Apex Pharma", "Rajesh", "9876543210"));
        inventoryService.registerSupplier(new Supplier("S102", "MedLife", "Anitha", "9123456789"));

        // Earliest non-expired batch + later non-expired batch for M101
        inventoryService.seedBatch(new Batch("BAT-EARLY", "M101", "S101", FIXED_TODAY.plusDays(15), 8, 9.00));
        inventoryService.seedBatch(new Batch("BAT-LATER", "M101", "S102", FIXED_TODAY.plusMonths(6), 30, 8.50));
        // Scheduled Rx medicine batch
        inventoryService.seedBatch(new Batch("BAT-RX1", "M102", "S101", FIXED_TODAY.plusMonths(9), 20, 30.00));
        // Expired-only medicine batch for M103
        inventoryService.seedBatch(new Batch("BAT-EXP", "M103", "S102", FIXED_TODAY.minusDays(5), 12, 6.00));
    }

    @Nested
    @DisplayName("1. Core Flow 1: Purchase Intake, FEFO & Quarantine")
    class PurchaseAndInventoryTests {

        @Test
        @DisplayName("1a. Valid purchase intake creates batch, PO, and SUCCESS audit entry")
        void testValidPurchaseIntake() throws Exception {
            PurchaseOrder po = inventoryService.recordPurchaseIntake(
                    "S102", "M103", "BAT-M103-NEW", 25, 7.20, FIXED_TODAY.plusMonths(10));

            assertEquals("PO-0001", po.getId());
            assertEquals(25, po.getQuantityReceived());
            assertEquals(25, inventoryService.getEligibleSaleableStock("M103"));
            assertEquals(1, auditLogService.count());
            assertEquals("SUCCESS", auditLogService.getAllRecords().get(0).getOutcome());
        }

        @Test
        @DisplayName("1b. Purchase intake with expired date throws ExpiredBatchException and logs REJECTED audit")
        void testRejectExpiredPurchaseIntake() {
            assertThrows(ExpiredBatchException.class, () ->
                    inventoryService.recordPurchaseIntake(
                            "S101", "M101", "BAT-OLD", 10, 8.00, FIXED_TODAY.minusDays(1)));
            assertEquals(0, inventoryService.getPurchaseOrders().size());
            assertEquals("REJECTED", auditLogService.getAllRecords().get(0).getOutcome());
        }

        @Test
        @DisplayName("1c. Duplicate batch number or unknown entity is rejected cleanly")
        void testDuplicateBatchAndUnknownEntity() {
            assertThrows(IllegalArgumentException.class, () ->
                    inventoryService.recordPurchaseIntake(
                            "S101", "M101", "BAT-EARLY", 10, 8.00, FIXED_TODAY.plusMonths(3)));
            assertThrows(EntityNotFoundException.class, () ->
                    inventoryService.recordPurchaseIntake(
                            "S999", "M101", "BAT-OK1", 10, 8.00, FIXED_TODAY.plusMonths(3)));
            assertThrows(EntityNotFoundException.class, () ->
                    inventoryService.recordPurchaseIntake(
                            "S101", "M999", "BAT-OK2", 10, 8.00, FIXED_TODAY.plusMonths(3)));
        }

        @Test
        @DisplayName("1d. FEFO returns batches strictly ordered by earliest expiry first")
        void testFefoOrdering() {
            List<Batch> fefo = inventoryService.getEligibleBatchesByFEFO("M101");
            assertEquals(2, fefo.size());
            assertEquals("BAT-EARLY", fefo.get(0).getBatchNumber());
            assertEquals("BAT-LATER", fefo.get(1).getBatchNumber());
        }

        @Test
        @DisplayName("1e. Quarantine removes expired batches safely via Iterator.remove()")
        void testQuarantineExpiredBatches() {
            List<Batch> quarantined = inventoryService.quarantineExpiredBatches();
            assertEquals(1, quarantined.size());
            assertEquals("BAT-EXP", quarantined.get(0).getBatchNumber());
            assertEquals(1, inventoryService.getQuarantinedBatches().size());
            assertFalse(inventoryService.hasExpiredStockForMedicine("M103"));
            assertEquals(38, inventoryService.getEligibleSaleableStock("M101"));
        }

        @Test
        @DisplayName("1f. Category stock report uses TreeMap alphabetical order and excludes expired stock")
        void testCategoryStockSummaryTreeMap() {
            NavigableMap<String, Integer> report = inventoryService.getCategorySaleableStockReport();
            assertEquals(List.of("Analgesic", "Antibiotic", "Antihistamine"), List.copyOf(report.keySet()));
            assertEquals(38, report.get("Analgesic"));
            assertEquals(20, report.get("Antibiotic"));
            assertEquals(0, report.get("Antihistamine"));
        }
    }

    @Nested
    @DisplayName("2. Core Flow 2: POS Billing, Rx Enforcement & Atomic FEFO")
    class PosBillingTests {

        @Test
        @DisplayName("2a. Multi-batch FEFO allocation splits deduction across earliest batches")
        void testFefoMultiBatchSplit() throws Exception {
            Invoice invoice = posBillingService.processCheckout(
                    "Rohan Verma",
                    List.of(new CartItem("M101", 12)),
                    null,
                    new NoDiscountStrategy());

            assertEquals("INV-0001", invoice.getId());
            assertEquals(180.00, invoice.getNetPayable(), 0.001);
            InvoiceLineItem line = invoice.getLineItems().get(0);
            assertEquals(2, line.getBatchAllocations().size());
            assertEquals("BAT-EARLY", line.getBatchAllocations().get(0).getBatchNumber());
            assertEquals(8, line.getBatchAllocations().get(0).getAllocatedUnits());
            assertEquals("BAT-LATER", line.getBatchAllocations().get(1).getBatchNumber());
            assertEquals(4, line.getBatchAllocations().get(1).getAllocatedUnits());
            assertEquals(26, inventoryService.getEligibleSaleableStock("M101"));
        }

        @Test
        @DisplayName("2b. Scheduled Rx medicine without prescription throws InvalidPrescriptionException")
        void testPrescriptionEnforcement() {
            assertThrows(InvalidPrescriptionException.class, () ->
                    posBillingService.processCheckout(
                            "Patient A",
                            List.of(new CartItem("M102", 2)),
                            "   ",
                            new NoDiscountStrategy()));
            assertEquals(20, inventoryService.getEligibleSaleableStock("M102"));
            assertEquals("REJECTED", auditLogService.getAllRecords().get(0).getOutcome());
        }

        @Test
        @DisplayName("2c. Selling expired-only medicine throws ExpiredBatchException")
        void testExpiredOnlyMedicineRejected() {
            assertThrows(ExpiredBatchException.class, () ->
                    posBillingService.processCheckout(
                            "Patient B",
                            List.of(new CartItem("M103", 1)),
                            null,
                            new NoDiscountStrategy()));
            assertEquals(0, posBillingService.getAllInvoices().size());
        }

        @Test
        @DisplayName("2d. Atomic rollback: failure on second item leaves first item stock untouched")
        void testAtomicRollbackOnMultiItemFailure() {
            int beforeM101 = inventoryService.getEligibleSaleableStock("M101");

            assertThrows(InsufficientStockException.class, () ->
                    posBillingService.processCheckout(
                            "Patient C",
                            List.of(new CartItem("M101", 5), new CartItem("M102", 99)),
                            "RX-901",
                            new NoDiscountStrategy()));

            assertEquals(beforeM101, inventoryService.getEligibleSaleableStock("M101"));
            assertEquals(0, posBillingService.getAllInvoices().size());
        }

        @Test
        @DisplayName("2e. Duplicate medicine rows in cart are consolidated before stock check")
        void testDuplicateCartRowsConsolidated() {
            assertThrows(InsufficientStockException.class, () ->
                    posBillingService.processCheckout(
                            "Patient D",
                            List.of(new CartItem("M101", 25), new CartItem("M101", 25)),
                            null,
                            new NoDiscountStrategy()));
            assertEquals(38, inventoryService.getEligibleSaleableStock("M101"));
        }

        @Test
        @DisplayName("2f. Polymorphic DiscountStrategy calculations (Senior Citizen & Bulk)")
        void testDiscountStrategies() throws Exception {
            Invoice seniorInv = posBillingService.processCheckout(
                    "Senior Citizen",
                    List.of(new CartItem("M101", 4)),
                    null,
                    new SeniorCitizenDiscountStrategy());
            assertEquals(60.00, seniorInv.getSubtotal(), 0.001);
            assertEquals(6.00, seniorInv.getDiscountAmount(), 0.001);
            assertEquals(54.00, seniorInv.getNetPayable(), 0.001);

            Invoice bulkInv = posBillingService.processCheckout(
                    "Clinic Order",
                    List.of(new CartItem("M101", 10), new CartItem("M102", 2)),
                    "RX-550",
                    new BulkPurchaseDiscountStrategy());
            // Subtotal = 10*15 + 2*45 = 240.00; 12% discount = 28.80; Net = 211.20
            assertEquals(240.00, bulkInv.getSubtotal(), 0.001);
            assertEquals(28.80, bulkInv.getDiscountAmount(), 0.001);
            assertEquals(211.20, bulkInv.getNetPayable(), 0.001);
        }
    }

    @Nested
    @DisplayName("3. OOP Contracts & Validation")
    class OopContractTests {

        @Test
        @DisplayName("3a. Constructor chaining auto-generates IDs and enforces equality by uppercase ID")
        void testConstructorChainingAndEquality() {
            Medicine.resetCounter();
            Medicine auto1 = new Medicine("Dolo 650");
            Medicine sameId = new Medicine(auto1.getId().toLowerCase(), "Dolo 650", "GENERAL", 10.0, false);

            assertEquals("M101", auto1.getId());
            assertEquals(auto1, sameId);
            assertEquals(auto1.hashCode(), sameId.hashCode());
        }
    }
}

