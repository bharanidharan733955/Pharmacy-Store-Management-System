package com.pharmacy.service;

import com.pharmacy.exception.ExpiredBatchException;
import com.pharmacy.exception.InsufficientStockException;
import com.pharmacy.exception.InvalidPrescriptionException;
import com.pharmacy.model.Batch;
import com.pharmacy.model.Invoice;
import com.pharmacy.model.Medicine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PharmacyInventoryService Unit Tests")
class PharmacyInventoryServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 5);
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-05T09:00:00Z"), ZoneOffset.UTC);

    private PharmacyInventoryService service;

    @BeforeEach
    void setUp() {
        service = new PharmacyInventoryService(FIXED_CLOCK);
        service.addMedicine(new Medicine("M101", "Paracetamol 500mg", "Analgesic", 15.50, false));
        service.addMedicine(new Medicine("M102", "Amoxicillin 250mg", "Antibiotic", 45.00, true));
        service.addMedicine(new Medicine("M103", "Cetirizine 10mg", "Antihistamine", 12.00, false));

        service.addBatch(new Batch("BAT-TODAY", "M101", TODAY, 5));
        service.addBatch(new Batch("BAT-LATER", "M101", TODAY.plusMonths(4), 25));
        service.addBatch(new Batch("BAT-EXP1", "M101", TODAY.minusDays(1), 15));
        service.addBatch(new Batch("BAT-RX1", "M102", TODAY.plusMonths(6), 20));
        service.addBatch(new Batch("BAT-EXP2", "M103", TODAY.minusDays(10), 12));
    }

    @Test
    @DisplayName("Batch expiring today remains eligible and FEFO splits across earliest batches")
    void fefoIncludesTodayExpiryAndSplitsAcrossBatches() {
        assertEquals(30, service.getEligibleStock("M101"));

        Invoice invoice = service.billMedicine("M101", 8, null);

        assertEquals("INV-0001", invoice.invoiceId());
        assertEquals(124.00, invoice.totalAmount(), 0.001);
        assertEquals(List.of("BAT-TODAYx5", "BAT-LATERx3"), invoice.allocatedBatches());
        assertEquals(22, service.getEligibleStock("M101"));
    }

    @Test
    @DisplayName("Expired-only stock raises ExpiredBatchException and leaves invoices empty")
    void expiredOnlyMedicineIsRejected() {
        assertThrows(ExpiredBatchException.class, () -> service.billMedicine("M103", 1, null));
        assertTrue(service.getInvoices().isEmpty());
    }

    @Test
    @DisplayName("Insufficient stock throws InsufficientStockException without partial batch mutation")
    void insufficientStockDoesNotPartiallyDeduct() {
        assertThrows(InsufficientStockException.class, () -> service.billMedicine("M101", 35, null));
        assertEquals(30, service.getEligibleStock("M101"));
        assertEquals(5, service.getEligibleBatchesFefo("M101").get(0).getQuantity());
    }

    @Test
    @DisplayName("Scheduled Rx medicine rejects null or blank prescription references")
    void scheduledMedicineRequiresNonBlankPrescription() {
        assertThrows(InvalidPrescriptionException.class, () -> service.billMedicine("M102", 2, null));
        assertThrows(InvalidPrescriptionException.class, () -> service.billMedicine("M102", 2, "   "));

        Invoice valid = service.billMedicine("M102", 2, " RX-908 ");
        assertEquals("RX-908", valid.prescriptionRef());
        assertEquals(18, service.getEligibleStock("M102"));
    }

    @Test
    @DisplayName("Purges expired batches cleanly without affecting valid stock")
    void removeExpiredBatchesPurgesOnlyExpired() {
        int removed = service.removeExpiredBatches();
        assertEquals(2, removed);
        assertEquals(30, service.getEligibleStock("M101"));
        assertEquals(0, service.getEligibleStock("M103"));
    }

    @Test
    @DisplayName("Rejects duplicate medicine IDs, duplicate batch numbers, and non-positive quantities")
    void validatesDuplicatesAndInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addMedicine(new Medicine("m101", "Dup", "Analgesic", 10.0, false)));
        assertThrows(IllegalArgumentException.class,
                () -> service.addBatch(new Batch("bat-today", "M101", TODAY.plusDays(10), 5)));
        assertThrows(IllegalArgumentException.class,
                () -> service.billMedicine("M101", 0, null));
    }
}
