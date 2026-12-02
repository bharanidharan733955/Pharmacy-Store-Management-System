package com.pharmacy.practical.service;

import com.pharmacy.practical.exception.EntityNotFoundException;
import com.pharmacy.practical.exception.ExpiredBatchException;
import com.pharmacy.practical.model.Batch;
import com.pharmacy.practical.model.Medicine;
import com.pharmacy.practical.model.PurchaseOrder;
import com.pharmacy.practical.model.Supplier;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Core Flow 1 Service: Supplier Purchase Intake & FEFO Batch Inventory Management.
 * Manages catalog lookup (HashMap/LinkedHashMap), FEFO ordering (Comparable),
 * safe expired-stock quarantine (Iterator.remove), and category stock aggregation (TreeMap + Map.merge).
 */
public class InventoryService {

    private final Map<String, Medicine> medicines = new LinkedHashMap<>();
    private final Map<String, Supplier> suppliers = new LinkedHashMap<>();
    private final List<Batch> activeBatches = new ArrayList<>();
    private final List<Batch> quarantinedBatches = new ArrayList<>();
    private final List<PurchaseOrder> purchaseOrders = new ArrayList<>();
    private final AuditLogService auditLogService;
    private final Clock clock;

    public InventoryService(AuditLogService auditLogService) {
        this(auditLogService, Clock.systemDefaultZone());
    }

    public InventoryService(AuditLogService auditLogService, Clock clock) {
        this.auditLogService = auditLogService;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public Medicine registerMedicine(Medicine medicine) {
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine must not be null.");
        }
        if (medicines.containsKey(medicine.getId())) {
            throw new IllegalArgumentException("Duplicate Medicine ID: " + medicine.getId());
        }
        medicines.put(medicine.getId(), medicine);
        return medicine;
    }

    public Supplier registerSupplier(Supplier supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("Supplier must not be null.");
        }
        if (suppliers.containsKey(supplier.getId())) {
            throw new IllegalArgumentException("Duplicate Supplier ID: " + supplier.getId());
        }
        suppliers.put(supplier.getId(), supplier);
        return supplier;
    }

    public Medicine getMedicineOrThrow(String medicineId) {
        if (medicineId == null || medicineId.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine ID must not be blank.");
        }
        Medicine medicine = medicines.get(medicineId.trim().toUpperCase());
        if (medicine == null) {
            throw new EntityNotFoundException("Medicine", medicineId);
        }
        return medicine;
    }

    public Supplier getSupplierOrThrow(String supplierId) {
        if (supplierId == null || supplierId.trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier ID must not be blank.");
        }
        Supplier supplier = suppliers.get(supplierId.trim().toUpperCase());
        if (supplier == null) {
            throw new EntityNotFoundException("Supplier", supplierId);
        }
        return supplier;
    }

    /**
     * Core Flow 1: Records a supplier purchase intake, validates non-expired stock,
     * creates a tracked Batch, and logs a PurchaseOrder receipt.
     */
    public PurchaseOrder recordPurchaseIntake(String supplierId, String medicineId, String batchNumber,
                                              int quantity, double unitCost, LocalDate expiryDate)
            throws ExpiredBatchException {
        String outcome = "REJECTED";
        String detail = "";
        try {
            Supplier supplier = getSupplierOrThrow(supplierId);
            Medicine medicine = getMedicineOrThrow(medicineId);

            if (quantity <= 0) {
                throw new IllegalArgumentException("Purchase intake quantity must be positive.");
            }
            if (unitCost < 0) {
                throw new IllegalArgumentException("Purchase unit cost cannot be negative.");
            }
            if (expiryDate == null) {
                throw new IllegalArgumentException("Expiry date must not be null.");
            }
            if (expiryDate.isBefore(today())) {
                throw new ExpiredBatchException(
                        batchNumber == null ? "NEW-BATCH" : batchNumber,
                        medicine.getId(),
                        expiryDate
                );
            }

            Batch newBatch = new Batch(batchNumber, medicine.getId(), supplier.getId(),
                    expiryDate, quantity, unitCost);
            boolean duplicateBatch = activeBatches.stream().anyMatch(b -> b.equals(newBatch))
                    || quarantinedBatches.stream().anyMatch(b -> b.equals(newBatch));
            if (duplicateBatch) {
                throw new IllegalArgumentException("Batch number already exists: " + newBatch.getBatchNumber());
            }

            activeBatches.add(newBatch);
            PurchaseOrder po = new PurchaseOrder(supplier.getId(), medicine.getId(),
                    newBatch.getBatchNumber(), quantity, unitCost, expiryDate);
            purchaseOrders.add(po);

            outcome = "SUCCESS";
            detail = String.format("%s | +%d units of %s (%s) from %s",
                    po.getId(), quantity, medicine.getId(), newBatch.getBatchNumber(), supplier.getId());
            return po;
        } catch (ExpiredBatchException | RuntimeException ex) {
            detail = ex.getMessage();
            throw ex;
        } finally {
            auditLogService.record("PURCHASE_INTAKE", outcome, detail);
        }
    }

    /**
     * Seeds pre-existing batch data (including expired samples for quarantine demos).
     */
    public void seedBatch(Batch batch) {
        if (batch == null) {
            throw new IllegalArgumentException("Batch must not be null.");
        }
        getMedicineOrThrow(batch.getMedicineId());
        getSupplierOrThrow(batch.getSupplierId());
        activeBatches.add(batch);
    }

    /**
     * Returns all active batches for a medicine sorted in natural FEFO order.
     */
    public List<Batch> getBatchesByFEFO(String medicineId) {
        Medicine medicine = getMedicineOrThrow(medicineId);
        List<Batch> result = new ArrayList<>();
        for (Batch batch : activeBatches) {
            if (batch.getMedicineId().equals(medicine.getId()) && batch.getQuantity() > 0) {
                result.add(batch);
            }
        }
        Collections.sort(result);
        return Collections.unmodifiableList(result);
    }

    /**
     * Returns non-expired saleable batches for a medicine sorted in strict FEFO order.
     */
    public List<Batch> getEligibleBatchesByFEFO(String medicineId) {
        Medicine medicine = getMedicineOrThrow(medicineId);
        LocalDate refDate = today();
        List<Batch> result = new ArrayList<>();
        for (Batch batch : activeBatches) {
            if (batch.getMedicineId().equals(medicine.getId())
                    && batch.getQuantity() > 0
                    && !batch.isExpired(refDate)) {
                result.add(batch);
            }
        }
        Collections.sort(result);
        return Collections.unmodifiableList(result);
    }

    public int getEligibleSaleableStock(String medicineId) {
        return getEligibleBatchesByFEFO(medicineId).stream()
                .mapToInt(Batch::getQuantity)
                .sum();
    }

    public boolean hasExpiredStockForMedicine(String medicineId) {
        Medicine medicine = getMedicineOrThrow(medicineId);
        LocalDate refDate = today();
        return activeBatches.stream().anyMatch(b ->
                b.getMedicineId().equals(medicine.getId())
                        && b.getQuantity() > 0
                        && b.isExpired(refDate));
    }

    /**
     * Returns active non-expired batches expiring within the specified number of days.
     */
    public List<Batch> getExpiringSoonBatches(int daysThreshold) {
        if (daysThreshold < 0) {
            throw new IllegalArgumentException("Days threshold cannot be negative.");
        }
        LocalDate refDate = today();
        List<Batch> soon = new ArrayList<>();
        for (Batch batch : activeBatches) {
            if (batch.getQuantity() > 0 && batch.isExpiringWithinDays(refDate, daysThreshold)) {
                soon.add(batch);
            }
        }
        Collections.sort(soon);
        return Collections.unmodifiableList(soon);
    }

    /**
     * Safely removes expired batches from active stock using Iterator.remove()
     * and transfers them into the quarantined registry for supplier returns.
     */
    public List<Batch> quarantineExpiredBatches() {
        LocalDate refDate = today();
        List<Batch> newlyQuarantined = new ArrayList<>();
        try {
            Iterator<Batch> iterator = activeBatches.iterator();
            while (iterator.hasNext()) {
                Batch batch = iterator.next();
                if (batch.isExpired(refDate)) {
                    iterator.remove();
                    quarantinedBatches.add(batch);
                    newlyQuarantined.add(batch);
                }
            }
            return Collections.unmodifiableList(newlyQuarantined);
        } finally {
            auditLogService.record(
                    "EXPIRY_QUARANTINE",
                    "SUCCESS",
                    String.format("Moved %d expired batch(es) to quarantine.", newlyQuarantined.size())
            );
        }
    }

    /**
     * Uses TreeMap + Map.merge() to produce an alphabetically sorted summary
     * of non-expired saleable units by medicine category.
     */
    public NavigableMap<String, Integer> getCategorySaleableStockReport() {
        LocalDate refDate = today();
        NavigableMap<String, Integer> summary = new TreeMap<>();
        for (Medicine med : medicines.values()) {
            summary.putIfAbsent(med.getCategory(), 0);
        }
        for (Batch batch : activeBatches) {
            if (batch.getQuantity() > 0 && !batch.isExpired(refDate)) {
                Medicine med = medicines.get(batch.getMedicineId());
                if (med != null) {
                    summary.merge(med.getCategory(), batch.getQuantity(), Integer::sum);
                }
            }
        }
        return Collections.unmodifiableNavigableMap(summary);
    }

    public List<Medicine> getAllMedicines() {
        return List.copyOf(medicines.values());
    }

    public List<Supplier> getAllSuppliers() {
        return List.copyOf(suppliers.values());
    }

    public List<Batch> getAllActiveBatches() {
        List<Batch> sorted = new ArrayList<>(activeBatches);
        Collections.sort(sorted);
        return Collections.unmodifiableList(sorted);
    }

    public List<Batch> getQuarantinedBatches() {
        return Collections.unmodifiableList(quarantinedBatches);
    }

    public List<PurchaseOrder> getPurchaseOrders() {
        return Collections.unmodifiableList(purchaseOrders);
    }
}

