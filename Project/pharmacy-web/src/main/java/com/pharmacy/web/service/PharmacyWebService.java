package com.pharmacy.web.service;

import com.pharmacy.core.exception.BusinessRuleException;
import com.pharmacy.core.exception.ExpiredBatchException;
import com.pharmacy.core.exception.InsufficientStockException;
import com.pharmacy.core.exception.InvalidPrescriptionException;
import com.pharmacy.core.exception.ResourceNotFoundException;
import com.pharmacy.core.model.Batch;
import com.pharmacy.core.model.Invoice;
import com.pharmacy.core.model.Medicine;
import com.pharmacy.core.model.Supplier;
import com.pharmacy.web.dto.*;
import com.pharmacy.web.entity.*;
import com.pharmacy.web.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PharmacyWebService {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final SupplierRepository supplierRepository;
    private final BatchRepository batchRepository;
    private final PurchaseLogRepository purchaseLogRepository;
    private final InvoiceRepository invoiceRepository;

    public static class UserAccount {
        private final String username;
        private final String passwordHash;
        private final String role;
        private final String fullName;
        private final Set<String> permissions;

        public UserAccount(String username, String passwordHash, String role, String fullName, Set<String> permissions) {
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.fullName = fullName;
            this.permissions = permissions;
        }

        public String getUsername() { return username; }
        public String getPasswordHash() { return passwordHash; }
        public String getRole() { return role; }
        public String getFullName() { return fullName; }
        public Set<String> getPermissions() { return permissions; }
    }

    public PharmacyWebService(
            PasswordEncoder passwordEncoder,
            UserAccountRepository userRepository,
            MedicineRepository medicineRepository,
            SupplierRepository supplierRepository,
            BatchRepository batchRepository,
            PurchaseLogRepository purchaseLogRepository,
            InvoiceRepository invoiceRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.medicineRepository = medicineRepository;
        this.supplierRepository = supplierRepository;
        this.batchRepository = batchRepository;
        this.purchaseLogRepository = purchaseLogRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @PostConstruct
    @Transactional
    public void seedIfEmpty() {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new UserAccountEntity("admin", passwordEncoder.encode("admin123"),
                            "ADMIN", "Dr. Alice Morgan (Store Director)",
                            Set.of("MEDICINE_MANAGE", "SUPPLIER_MANAGE", "STAFF_MANAGE", "REPORTS_VIEW", "BILLING_ACCESS")),
                    new UserAccountEntity("pharmacist", passwordEncoder.encode("pharma123"),
                            "PHARMACIST", "John Doe (Lead Pharmacist)",
                            Set.of("MEDICINE_VIEW", "PURCHASE_RECORD", "INVENTORY_VIEW", "EXPIRY_MANAGE", "BILLING_ACCESS")),
                    new UserAccountEntity("cashier", passwordEncoder.encode("cashier123"),
                            "CASHIER", "Emily Watson (Chief Cashier)",
                            Set.of("MEDICINE_SEARCH", "BILLING_ACCESS", "INVOICE_VIEW"))
            ));
        }

        if (medicineRepository.count() == 0) {
            medicineRepository.saveAll(List.of(
                    new MedicineEntity("M101", "Paracetamol 500mg", "Analgesic", 15.50, false),
                    new MedicineEntity("M102", "Amoxicillin 250mg", "Antibiotic", 45.00, true),
                    new MedicineEntity("M103", "Cetirizine 10mg", "Antihistamine", 12.00, false),
                    new MedicineEntity("M104", "Morphine Sulfate 10mg", "Narcotic/Analgesic", 120.00, true)
            ));
        }

        if (supplierRepository.count() == 0) {
            supplierRepository.saveAll(List.of(
                    new SupplierEntity("S101", "Apex Pharma Dist", "Rajesh Kumar", "+91 9876543210"),
                    new SupplierEntity("S102", "Med Life Logistics", "Anitha Rao", "+91 9123456789")
            ));
        }

        if (batchRepository.count() == 0) {
            batchRepository.saveAll(List.of(
                    new BatchEntity("B2026-A", "M101", LocalDate.now().plusMonths(6), 150, false),
                    new BatchEntity("B2025-X", "M101", LocalDate.now().plusMonths(2), 50, false),
                    new BatchEntity("B2026-B", "M102", LocalDate.now().plusMonths(12), 200, false),
                    new BatchEntity("B2024-EXP", "M103", LocalDate.now().minusDays(10), 30, false),
                    new BatchEntity("B2026-M", "M104", LocalDate.now().plusMonths(18), 80, false)
            ));
        }

        if (purchaseLogRepository.count() == 0) {
            purchaseLogRepository.save(new PurchaseLogEntity(
                    "PUR-1001", "S101", "Apex Pharma Dist", "M101", "Paracetamol 500mg",
                    "B2026-A", 150, LocalDate.now().plusMonths(6).toString(),
                    LocalDateTime.now().minusDays(2).format(TS_FORMAT)
            ));
        }

        if (invoiceRepository.count() == 0) {
            invoiceRepository.save(new InvoiceEntity(
                    "INV-1001", "Paracetamol 500mg", 10, 155.00,
                    LocalDateTime.now().format(TS_FORMAT)
            ));
        }
    }

    public UserAccount authenticate(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return null;
        }
        return userRepository.findById(username.trim())
                .filter(u -> passwordEncoder.matches(rawPassword, u.getPasswordHash()))
                .map(this::toUserAccount)
                .orElse(null);
    }

    public UserAccount getUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        return userRepository.findById(username.trim())
                .map(this::toUserAccount)
                .orElse(null);
    }

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll().stream()
                .map(this::toMedicine)
                .toList();
    }

    public Medicine getMedicineById(String id) {
        MedicineEntity entity = medicineRepository.findByIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        return toMedicine(entity);
    }

    @Transactional
    public Medicine addMedicine(CreateMedicineRequest req) {
        if (req.getId() != null && !req.getId().isBlank()) {
            String trimmedId = req.getId().trim();
            if (medicineRepository.findByIdIgnoreCase(trimmedId).isPresent()) {
                throw new BusinessRuleException("Medicine ID '" + trimmedId + "' already exists.");
            }
        }
        Medicine med = new Medicine(req.getId(), req.getName(), req.getCategory(), req.getUnitPrice(), req.isRequiresPrescription());
        MedicineEntity saved = medicineRepository.save(new MedicineEntity(
                med.getId(), med.getName(), med.getCategory(), med.getUnitPrice(), med.isRequiresPrescription()));
        return toMedicine(saved);
    }

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll().stream()
                .map(this::toSupplier)
                .toList();
    }

    public Supplier getSupplierById(String id) {
        SupplierEntity entity = supplierRepository.findByIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        return toSupplier(entity);
    }

    @Transactional
    public Supplier addSupplier(CreateSupplierRequest req) {
        if (req.getId() != null && !req.getId().isBlank()) {
            String trimmedId = req.getId().trim();
            if (supplierRepository.findByIdIgnoreCase(trimmedId).isPresent()) {
                throw new BusinessRuleException("Supplier ID '" + trimmedId + "' already exists.");
            }
        }
        Supplier sup = new Supplier(req.getId(), req.getName(), req.getContactPerson(), req.getPhone());
        SupplierEntity saved = supplierRepository.save(new SupplierEntity(
                sup.getId(), sup.getName(), sup.getContactPerson(), sup.getPhone()));
        return toSupplier(saved);
    }

    public List<Batch> getAllBatches() {
        return batchRepository.findAll().stream()
                .map(this::toBatch)
                .toList();
    }

    public List<Batch> getBatchesForMedicine(String medicineId) {
        return batchRepository.findByMedicineIdIgnoreCase(medicineId.trim()).stream()
                .map(this::toBatch)
                .toList();
    }

    public int getSaleableStock(String medicineId) {
        return batchRepository.findByMedicineIdIgnoreCase(medicineId.trim()).stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired() && b.getQuantity() > 0)
                .mapToInt(BatchEntity::getQuantity)
                .sum();
    }

    public List<Batch> getExpiredBatches() {
        return batchRepository.findAll().stream()
                .filter(b -> b.isExpired() && b.getQuantity() > 0)
                .map(this::toBatch)
                .toList();
    }

    @Transactional
    public Map<String, Object> quarantineExpiredBatches() {
        List<BatchEntity> toQuarantine = batchRepository.findAll().stream()
                .filter(b -> !b.isQuarantined() && b.isExpired())
                .toList();

        long units = 0;
        for (BatchEntity entity : toQuarantine) {
            entity.setQuarantined(true);
            units += entity.getQuantity();
        }
        batchRepository.saveAll(toQuarantine);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("quarantinedCount", toQuarantine.size());
        result.put("quarantinedUnits", units);
        result.put("batches", toQuarantine.stream().map(this::toBatch).toList());
        return result;
    }

    @Transactional
    public Map<String, Object> recordPurchase(PurchaseEntryRequest req) {
        Medicine med = getMedicineById(req.getMedicineId());
        Supplier sup = getSupplierById(req.getSupplierId());

        if (req.getExpiryDate().isBefore(LocalDate.now())) {
            throw new ExpiredBatchException(req.getBatchNumber(), med.getId(), req.getExpiryDate());
        }
        if (batchRepository.findByBatchNumberIgnoreCase(req.getBatchNumber().trim()).isPresent()) {
            throw new BusinessRuleException("Batch number '" + req.getBatchNumber().trim() + "' already exists.");
        }

        Batch batch = new Batch(req.getBatchNumber(), med.getId(), req.getExpiryDate(), req.getQuantity());
        batchRepository.save(new BatchEntity(
                batch.getBatchNumber(), batch.getMedicineId(), batch.getExpiryDate(), batch.getQuantity(), false));

        String purchaseId = "PUR-" + (1000 + purchaseLogRepository.count() + 1);
        String ts = LocalDateTime.now().format(TS_FORMAT);
        PurchaseLogEntity savedLog = purchaseLogRepository.save(new PurchaseLogEntity(
                purchaseId, sup.getId(), sup.getName(), med.getId(), med.getName(),
                batch.getBatchNumber(), req.getQuantity(), req.getExpiryDate().toString(), ts));

        return toPurchaseMap(savedLog);
    }

    @Transactional
    public Invoice createInvoice(CreateInvoiceRequest req) {
        if (req.getMedicineId() == null || req.getMedicineId().isBlank()) {
            throw new IllegalArgumentException("Medicine ID cannot be blank.");
        }
        if (req.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }

        Medicine medicine = getMedicineById(req.getMedicineId());

        if (medicine.isRequiresPrescription()) {
            if (req.getPrescriptionReference() == null || req.getPrescriptionReference().trim().isEmpty()) {
                throw new InvalidPrescriptionException(medicine.getId(), medicine.getName());
            }
        }

        if (req.getBatchNumber() != null && !req.getBatchNumber().trim().isEmpty()) {
            BatchEntity targetBatch = batchRepository.findByBatchNumberIgnoreCase(req.getBatchNumber().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Batch", req.getBatchNumber()));

            if (targetBatch.isExpired() || targetBatch.isQuarantined()) {
                throw new ExpiredBatchException(targetBatch.getBatchNumber(), medicine.getId(), targetBatch.getExpiryDate());
            }
            if (targetBatch.getQuantity() < req.getQuantity()) {
                throw new InsufficientStockException(medicine.getId(), req.getQuantity(), targetBatch.getQuantity());
            }
            targetBatch.setQuantity(targetBatch.getQuantity() - req.getQuantity());
            batchRepository.save(targetBatch);
        } else {
            List<BatchEntity> medBatches = batchRepository.findByMedicineIdIgnoreCase(medicine.getId());
            List<BatchEntity> eligibleBatches = medBatches.stream()
                    .filter(b -> !b.isQuarantined() && b.getQuantity() > 0 && !b.isExpired())
                    .sorted(Comparator.comparing(BatchEntity::getExpiryDate))
                    .toList();

            int totalEligible = eligibleBatches.stream().mapToInt(BatchEntity::getQuantity).sum();

            if (totalEligible == 0) {
                boolean hasExpired = medBatches.stream().anyMatch(BatchEntity::isExpired);
                if (hasExpired) {
                    throw new ExpiredBatchException("Cannot dispense medicine '" + medicine.getName() + "': all available batches have expired.");
                }
                throw new InsufficientStockException(medicine.getId(), req.getQuantity(), 0);
            }

            if (totalEligible < req.getQuantity()) {
                throw new InsufficientStockException(medicine.getId(), req.getQuantity(), totalEligible);
            }

            int remaining = req.getQuantity();
            List<BatchEntity> updated = new ArrayList<>();
            for (BatchEntity b : eligibleBatches) {
                int take = Math.min(b.getQuantity(), remaining);
                b.setQuantity(b.getQuantity() - take);
                updated.add(b);
                remaining -= take;
                if (remaining == 0) {
                    break;
                }
            }
            batchRepository.saveAll(updated);
        }

        double totalAmount = medicine.getUnitPrice() * req.getQuantity();
        String invoiceId = "INV-" + (1000 + invoiceRepository.count() + 1);
        String ts = LocalDateTime.now().format(TS_FORMAT);
        InvoiceEntity saved = invoiceRepository.save(new InvoiceEntity(
                invoiceId, medicine.getName(), req.getQuantity(), totalAmount, ts));
        return toInvoice(saved);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(this::toInvoice)
                .toList();
    }

    public Invoice getInvoiceById(String id) {
        InvoiceEntity entity = invoiceRepository.findByInvoiceIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
        return toInvoice(entity);
    }

    public AdminDashboardDTO getAdminDashboard() {
        AdminDashboardDTO dto = new AdminDashboardDTO();
        List<MedicineEntity> allMedicines = medicineRepository.findAll();
        List<BatchEntity> allBatches = batchRepository.findAll();
        List<InvoiceEntity> allInvoices = invoiceRepository.findAll();
        List<PurchaseLogEntity> allPurchases = purchaseLogRepository.findAll();

        dto.setTotalActiveMedicines(allMedicines.size());
        dto.setTotalSuppliers((int) supplierRepository.count());

        long availableUnits = allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired())
                .mapToLong(BatchEntity::getQuantity)
                .sum();
        dto.setTotalAvailableStock(availableUnits);
        dto.setStockUnitMeasure("Units (Tablets / Bottles)");

        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        long expiringCount = allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired() && !b.getExpiryDate().isAfter(in30Days))
                .count();
        dto.setMedicinesExpiringWithin30Days(expiringCount);

        String todayPrefix = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        List<InvoiceEntity> todayInvoices = allInvoices.stream()
                .filter(inv -> inv.getTimestamp() != null && inv.getTimestamp().startsWith(todayPrefix))
                .toList();

        dto.setTodaySalesTotal(todayInvoices.stream().mapToDouble(InvoiceEntity::getTotalAmount).sum());
        dto.setTodayInvoiceCount(todayInvoices.size());

        dto.setRecentPurchases(allPurchases.stream()
                .sorted((a, b) -> b.getPurchaseId().compareTo(a.getPurchaseId()))
                .limit(5)
                .map(this::toPurchaseMap)
                .toList());
        dto.setRecentInvoices(allInvoices.stream()
                .sorted((a, b) -> b.getInvoiceId().compareTo(a.getInvoiceId()))
                .limit(5)
                .map(this::toInvoice)
                .toList());
        dto.setQuickActions(List.of("Manage Medicines", "Manage Suppliers", "Manage Staff", "View Sales Reports"));
        return dto;
    }

    public PharmacistDashboardDTO getPharmacistDashboard(int lowStockThreshold) {
        PharmacistDashboardDTO dto = new PharmacistDashboardDTO();
        List<MedicineEntity> allMedicines = medicineRepository.findAll();
        List<BatchEntity> allBatches = batchRepository.findAll();
        List<PurchaseLogEntity> allPurchases = purchaseLogRepository.findAll();

        dto.setTotalCatalogMedicines(allMedicines.size());
        dto.setLowStockThreshold(lowStockThreshold);

        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);

        List<Map<String, Object>> lowStockList = new ArrayList<>();
        for (MedicineEntity m : allMedicines) {
            int saleableStock = getSaleableStock(m.getId());
            if (saleableStock <= lowStockThreshold) {
                Map<String, Object> item = new HashMap<>();
                item.put("medicineId", m.getId());
                item.put("medicineName", m.getName());
                item.put("category", m.getCategory());
                item.put("unitPrice", m.getUnitPrice());
                item.put("saleableStock", saleableStock);
                item.put("status", saleableStock == 0 ? "OUT_OF_STOCK" : "LOW_STOCK");
                lowStockList.add(item);
            }
        }
        dto.setLowStockMedicines(lowStockList);

        List<Batch> expiringBatches = allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired() && !b.getExpiryDate().isAfter(in30Days) && b.getQuantity() > 0)
                .sorted(Comparator.comparing(BatchEntity::getExpiryDate))
                .map(this::toBatch)
                .toList();
        dto.setBatchesExpiringWithin30Days(expiringBatches);

        List<Batch> expiredBatches = allBatches.stream()
                .filter(BatchEntity::isExpired)
                .map(this::toBatch)
                .toList();
        dto.setExpiredBatchesRequiringAttention(expiredBatches);

        dto.setTotalSaleableStock(allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired())
                .mapToLong(BatchEntity::getQuantity)
                .sum());
        dto.setTotalQuarantinedExpiredStock(allBatches.stream()
                .filter(BatchEntity::isExpired)
                .mapToLong(BatchEntity::getQuantity)
                .sum());
        dto.setRecentPurchases(allPurchases.stream()
                .sorted((a, b) -> b.getPurchaseId().compareTo(a.getPurchaseId()))
                .limit(5)
                .map(this::toPurchaseMap)
                .toList());
        dto.setQuickActions(List.of("Record Incoming Purchase", "View Batch Inventory", "Quarantine Expired Batches"));
        return dto;
    }

    public CashierDashboardDTO getCashierDashboard() {
        CashierDashboardDTO dto = new CashierDashboardDTO();
        LocalDate today = LocalDate.now();
        String todayPrefix = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        List<InvoiceEntity> allInvoices = invoiceRepository.findAll();

        List<InvoiceEntity> todayInvoices = allInvoices.stream()
                .filter(inv -> inv.getTimestamp() != null && inv.getTimestamp().startsWith(todayPrefix))
                .toList();

        dto.setTodaySalesTotal(todayInvoices.stream().mapToDouble(InvoiceEntity::getTotalAmount).sum());
        dto.setTodayInvoiceCount(todayInvoices.size());
        dto.setRecentInvoices(allInvoices.stream()
                .sorted((a, b) -> b.getInvoiceId().compareTo(a.getInvoiceId()))
                .limit(5)
                .map(this::toInvoice)
                .toList());
        dto.setQuickSearchMedicines(getAllMedicines());
        dto.setQuickActions(List.of("Start New Bill", "Search Medicines", "View Recent Invoices"));
        return dto;
    }

    public Map<String, Object> getSalesAndInventoryReport() {
        List<MedicineEntity> allMedicines = medicineRepository.findAll();
        List<BatchEntity> allBatches = batchRepository.findAll();
        List<InvoiceEntity> allInvoices = invoiceRepository.findAll();
        List<PurchaseLogEntity> allPurchases = purchaseLogRepository.findAll();

        Map<String, String> categoryByMedId = new HashMap<>();
        for (MedicineEntity m : allMedicines) {
            categoryByMedId.put(m.getId().toUpperCase(), m.getCategory());
        }

        Map<String, Integer> categoryStock = new TreeMap<>();
        for (MedicineEntity m : allMedicines) {
            categoryStock.putIfAbsent(m.getCategory(), 0);
        }
        for (BatchEntity b : allBatches) {
            if (!b.isQuarantined() && !b.isExpired() && b.getQuantity() > 0) {
                String cat = categoryByMedId.getOrDefault(b.getMedicineId().toUpperCase(), "Uncategorized");
                categoryStock.merge(cat, b.getQuantity(), Integer::sum);
            }
        }

        double totalRevenue = allInvoices.stream().mapToDouble(InvoiceEntity::getTotalAmount).sum();
        long saleableUnits = allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired())
                .mapToLong(BatchEntity::getQuantity)
                .sum();
        long expiredUnits = allBatches.stream()
                .filter(BatchEntity::isExpired)
                .mapToLong(BatchEntity::getQuantity)
                .sum();

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalRevenue", totalRevenue);
        report.put("totalInvoices", allInvoices.size());
        report.put("totalPurchases", allPurchases.size());
        report.put("totalMedicines", allMedicines.size());
        report.put("totalSuppliers", supplierRepository.count());
        report.put("saleableUnits", saleableUnits);
        report.put("expiredUnits", expiredUnits);
        report.put("categoryStock", categoryStock);
        report.put("recentInvoices", allInvoices.stream()
                .sorted((a, b) -> b.getInvoiceId().compareTo(a.getInvoiceId()))
                .limit(10)
                .map(this::toInvoice)
                .toList());
        report.put("recentPurchases", allPurchases.stream()
                .sorted((a, b) -> b.getPurchaseId().compareTo(a.getPurchaseId()))
                .limit(10)
                .map(this::toPurchaseMap)
                .toList());
        return report;
    }

    private UserAccount toUserAccount(UserAccountEntity entity) {
        return new UserAccount(
                entity.getUsername(),
                entity.getPasswordHash(),
                entity.getRole(),
                entity.getFullName(),
                entity.getPermissions()
        );
    }

    private Medicine toMedicine(MedicineEntity entity) {
        return new Medicine(
                entity.getId(),
                entity.getName(),
                entity.getCategory(),
                entity.getUnitPrice(),
                entity.isRequiresPrescription()
        );
    }

    private Supplier toSupplier(SupplierEntity entity) {
        return new Supplier(entity.getId(), entity.getName(), entity.getContactPerson(), entity.getPhone());
    }

    private Batch toBatch(BatchEntity entity) {
        return new Batch(entity.getBatchNumber(), entity.getMedicineId(), entity.getExpiryDate(), entity.getQuantity());
    }

    private Invoice toInvoice(InvoiceEntity entity) {
        return new Invoice(entity.getInvoiceId(), entity.getMedicineName(), entity.getQuantity(), entity.getTotalAmount());
    }

    private Map<String, Object> toPurchaseMap(PurchaseLogEntity entity) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("purchaseId", entity.getPurchaseId());
        map.put("supplierId", entity.getSupplierId());
        map.put("supplierName", entity.getSupplierName());
        map.put("medicineId", entity.getMedicineId());
        map.put("medicineName", entity.getMedicineName());
        map.put("batchNumber", entity.getBatchNumber());
        map.put("quantity", entity.getQuantity());
        map.put("expiryDate", entity.getExpiryDate());
        map.put("timestamp", entity.getTimestamp());
        return map;
    }
}
