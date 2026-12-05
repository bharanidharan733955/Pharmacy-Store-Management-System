package com.pharmacy.service;

import com.pharmacy.exception.ExpiredBatchException;
import com.pharmacy.exception.InsufficientStockException;
import com.pharmacy.exception.InvalidPrescriptionException;
import com.pharmacy.model.Batch;
import com.pharmacy.model.Invoice;
import com.pharmacy.model.Medicine;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

public class PharmacyInventoryService {

    private final Map<String, Medicine> medicines = new LinkedHashMap<>();
    private final List<Batch> batches = new ArrayList<>();
    private final List<Invoice> invoices = new ArrayList<>();
    private final Clock clock;
    private int invoiceSequence = 0;

    public PharmacyInventoryService() {
        this(Clock.systemDefaultZone());
    }

    public PharmacyInventoryService(Clock clock) {
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public void addMedicine(Medicine medicine) {
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine must not be null.");
        }
        if (medicines.containsKey(medicine.getId())) {
            throw new IllegalArgumentException("Duplicate medicine ID: " + medicine.getId());
        }
        medicines.put(medicine.getId(), medicine);
    }

    public void addBatch(Batch batch) {
        if (batch == null) {
            throw new IllegalArgumentException("Batch must not be null.");
        }
        if (!medicines.containsKey(batch.getMedicineId())) {
            throw new IllegalArgumentException("Unknown medicine ID: " + batch.getMedicineId());
        }
        if (batches.contains(batch)) {
            throw new IllegalArgumentException("Duplicate batch number: " + batch.getBatchNumber());
        }
        batches.add(batch);
    }

    public Optional<Medicine> findMedicine(String medicineId) {
        if (medicineId == null || medicineId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(medicines.get(medicineId.strip().toUpperCase()));
    }

    public List<Batch> getEligibleBatchesFefo(String medicineId) {
        String key = normalizeId(medicineId);
        LocalDate refDate = today();
        return batches.stream()
                .filter(b -> b.getMedicineId().equals(key))
                .filter(b -> b.getQuantity() > 0 && !b.isExpired(refDate))
                .sorted()
                .toList();
    }

    public int getEligibleStock(String medicineId) {
        return getEligibleBatchesFefo(medicineId).stream()
                .mapToInt(Batch::getQuantity)
                .sum();
    }

    public int removeExpiredBatches() {
        LocalDate refDate = today();
        int removed = 0;
        Iterator<Batch> iterator = batches.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().isExpired(refDate)) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    public Invoice billMedicine(String medicineId, int requestedQty, String prescriptionRef) {
        if (requestedQty <= 0) {
            throw new IllegalArgumentException("Requested quantity must be positive.");
        }

        Medicine medicine = findMedicine(medicineId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + medicineId));

        if (medicine.isRequiresPrescription() && (prescriptionRef == null || prescriptionRef.isBlank())) {
            throw new InvalidPrescriptionException(medicine.getId(), medicine.getName());
        }

        LocalDate refDate = today();
        List<Batch> eligible = getEligibleBatchesFefo(medicine.getId());
        int totalEligible = eligible.stream().mapToInt(Batch::getQuantity).sum();

        if (totalEligible == 0) {
            boolean hasExpired = batches.stream()
                    .anyMatch(b -> b.getMedicineId().equals(medicine.getId()) && b.getQuantity() > 0 && b.isExpired(refDate));
            if (hasExpired) {
                throw new ExpiredBatchException(medicine.getId(), refDate);
            }
            throw new InsufficientStockException(medicine.getId(), requestedQty, 0);
        }

        if (totalEligible < requestedQty) {
            throw new InsufficientStockException(medicine.getId(), requestedQty, totalEligible);
        }

        PriorityQueue<Batch> fefoQueue = new PriorityQueue<>(eligible);
        List<String> allocated = new ArrayList<>();
        int remaining = requestedQty;
        while (remaining > 0 && !fefoQueue.isEmpty()) {
            Batch batch = fefoQueue.poll();
            int take = Math.min(batch.getQuantity(), remaining);
            batch.deduct(take);
            allocated.add(batch.getBatchNumber() + "x" + take);
            remaining -= take;
        }

        double totalAmount = Math.round(medicine.getUnitPrice() * requestedQty * 100.0) / 100.0;
        invoiceSequence++;
        String cleanRx = (prescriptionRef == null || prescriptionRef.isBlank()) ? "N/A" : prescriptionRef.strip();
        Invoice invoice = new Invoice(
                String.format("INV-%04d", invoiceSequence),
                medicine.getId(),
                medicine.getName(),
                requestedQty,
                totalAmount,
                cleanRx,
                allocated,
                LocalDateTime.now(clock)
        );
        invoices.add(invoice);
        return invoice;
    }

    public List<Invoice> getInvoices() {
        return List.copyOf(invoices);
    }

    private String normalizeId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID must not be blank.");
        }
        return id.strip().toUpperCase();
    }
}
