package com.pharmacy.web.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.core.exception.BusinessRuleException;
import com.pharmacy.core.exception.ExpiredBatchException;
import com.pharmacy.core.exception.InsufficientStockException;
import com.pharmacy.core.exception.InvalidPrescriptionException;
import com.pharmacy.core.exception.ResourceNotFoundException;
import com.pharmacy.core.model.Batch;
import com.pharmacy.core.model.Invoice;
import com.pharmacy.core.model.Medicine;
import com.pharmacy.core.model.Supplier;
import com.pharmacy.web.dto.AdminDashboardDTO;
import com.pharmacy.web.dto.CartInvoiceRequest;
import com.pharmacy.web.dto.CashierDashboardDTO;
import com.pharmacy.web.dto.CreateInvoiceRequest;
import com.pharmacy.web.dto.CreateMedicineRequest;
import com.pharmacy.web.dto.CreatePurchaseOrderRequest;
import com.pharmacy.web.dto.CreatePurchaseRequestDTO;
import com.pharmacy.web.dto.CreateStaffRequest;
import com.pharmacy.web.dto.CreateSupplierRequest;
import com.pharmacy.web.dto.PartialRefundRequest;
import com.pharmacy.web.dto.PharmacistDashboardDTO;
import com.pharmacy.web.dto.PurchaseEntryRequest;
import com.pharmacy.web.dto.ReceiveOrderItemRequest;
import com.pharmacy.web.dto.StockAdjustmentRequest;
import com.pharmacy.web.entity.AuditLogEntity;
import com.pharmacy.web.entity.BatchEntity;
import com.pharmacy.web.entity.InvoiceEntity;
import com.pharmacy.web.entity.InvoiceItemEntity;
import com.pharmacy.web.entity.MedicineEntity;
import com.pharmacy.web.entity.PurchaseLogEntity;
import com.pharmacy.web.entity.PurchaseOrderEntity;
import com.pharmacy.web.entity.PurchaseOrderItemEntity;
import com.pharmacy.web.entity.PurchaseRequestEntity;
import com.pharmacy.web.entity.StockAdjustmentEntity;
import com.pharmacy.web.entity.SupplierEntity;
import com.pharmacy.web.entity.UserAccountEntity;
import com.pharmacy.web.repository.AuditLogRepository;
import com.pharmacy.web.repository.BatchRepository;
import com.pharmacy.web.repository.InvoiceRepository;
import com.pharmacy.web.repository.MedicineRepository;
import com.pharmacy.web.repository.PurchaseLogRepository;
import com.pharmacy.web.repository.PurchaseOrderRepository;
import com.pharmacy.web.repository.PurchaseRequestRepository;
import com.pharmacy.web.repository.StockAdjustmentRepository;
import com.pharmacy.web.repository.SupplierRepository;
import com.pharmacy.web.repository.UserAccountRepository;

import jakarta.annotation.PostConstruct;

@Service
public class PharmacyWebService {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "PHARMACIST", "CASHIER");

    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final SupplierRepository supplierRepository;
    private final BatchRepository batchRepository;
    private final PurchaseLogRepository purchaseLogRepository;
    private final InvoiceRepository invoiceRepository;
    private final AuditLogRepository auditLogRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;

    public static class UserAccount {
        private final String username;
        private final String passwordHash;
        private final String role;
        private final String fullName;
        private final Set<String> permissions;
        private final boolean active;

        public UserAccount(String username, String passwordHash, String role, String fullName, Set<String> permissions) {
            this(username, passwordHash, role, fullName, permissions, true);
        }

        public UserAccount(String username, String passwordHash, String role, String fullName, Set<String> permissions, boolean active) {
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.fullName = fullName;
            this.permissions = permissions;
            this.active = active;
        }

        public String getUsername() { return username; }
        public String getPasswordHash() { return passwordHash; }
        public String getRole() { return role; }
        public String getFullName() { return fullName; }
        public Set<String> getPermissions() { return permissions; }
        public boolean isActive() { return active; }
    }

    public PharmacyWebService(
            PasswordEncoder passwordEncoder,
            UserAccountRepository userRepository,
            MedicineRepository medicineRepository,
            SupplierRepository supplierRepository,
            BatchRepository batchRepository,
            PurchaseLogRepository purchaseLogRepository,
            InvoiceRepository invoiceRepository,
            AuditLogRepository auditLogRepository,
            StockAdjustmentRepository stockAdjustmentRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseRequestRepository purchaseRequestRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.medicineRepository = medicineRepository;
        this.supplierRepository = supplierRepository;
        this.batchRepository = batchRepository;
        this.purchaseLogRepository = purchaseLogRepository;
        this.invoiceRepository = invoiceRepository;
        this.auditLogRepository = auditLogRepository;
        this.stockAdjustmentRepository = stockAdjustmentRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
    }

    @PostConstruct
    @Transactional
    public void seedIfEmpty() {
        String nowTs = LocalDateTime.now().format(TS_FORMAT);

        if (userRepository.count() == 0) {
            UserAccountEntity admin = new UserAccountEntity("admin", passwordEncoder.encode("admin123"),
                    "ADMIN", "Dr. Alice Morgan (Store Director)", permissionsForRole("ADMIN"));
            admin.setCreatedAt(nowTs);
            UserAccountEntity pharma = new UserAccountEntity("pharmacist", passwordEncoder.encode("pharma123"),
                    "PHARMACIST", "John Doe (Lead Pharmacist)", permissionsForRole("PHARMACIST"));
            pharma.setCreatedAt(nowTs);
            UserAccountEntity cashier = new UserAccountEntity("cashier", passwordEncoder.encode("cashier123"),
                    "CASHIER", "Emily Watson (Chief Cashier)", permissionsForRole("CASHIER"));
            cashier.setCreatedAt(nowTs);
            userRepository.saveAll(List.of(admin, pharma, cashier));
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
            String seedTs = LocalDateTime.now().minusDays(2).format(TS_FORMAT);
            List<PurchaseLogEntity> seedLogs = List.of(
                    buildSeedPurchase("PUR-1001", "S101", "Apex Pharma Dist", "M101", "Paracetamol 500mg",
                            "B2026-A", 150, 10.50, LocalDate.now().plusMonths(6).toString(), seedTs),
                    buildSeedPurchase("PUR-1002", "S101", "Apex Pharma Dist", "M101", "Paracetamol 500mg",
                            "B2025-X", 50, 10.50, LocalDate.now().plusMonths(2).toString(), seedTs),
                    buildSeedPurchase("PUR-1003", "S102", "Med Life Logistics", "M102", "Amoxicillin 250mg",
                            "B2026-B", 200, 31.50, LocalDate.now().plusMonths(12).toString(), seedTs),
                    buildSeedPurchase("PUR-1004", "S102", "Med Life Logistics", "M103", "Cetirizine 10mg",
                            "B2024-EXP", 30, 8.40, LocalDate.now().minusDays(10).toString(), seedTs),
                    buildSeedPurchase("PUR-1005", "S101", "Apex Pharma Dist", "M104", "Morphine Sulfate 10mg",
                            "B2026-M", 80, 84.00, LocalDate.now().plusMonths(18).toString(), seedTs)
            );
            purchaseLogRepository.saveAll(seedLogs);
        }
        backfillSeedBatchPurchaseLogsIfMissing();

        if (invoiceRepository.count() == 0) {
            InvoiceEntity seedInvoice = new InvoiceEntity(
                    "INV-1001", "Paracetamol 500mg", 10, 155.00, nowTs
            );
            seedInvoice.setMedicineId("M101");
            seedInvoice.setBatchNumber("B2026-A");
            seedInvoice.setSubtotalAmount(138.39);
            seedInvoice.setGstAmount(16.61);
            seedInvoice.setPaymentMethod("CASH");
            seedInvoice.setStatus("PAID");
            seedInvoice.setBilledBy("cashier");
            seedInvoice.setItemsSummary("Paracetamol 500mg x 10 (B2026-A)");
            seedInvoice.addItem(new InvoiceItemEntity(
                    "M101",
                    "Paracetamol 500mg",
                    "Analgesic",
                    "B2026-A",
                    10,
                    BigDecimal.valueOf(15.50).setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(12.00).setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(138.39).setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(16.61).setScale(2, RoundingMode.HALF_UP),
                    BigDecimal.valueOf(10.50).setScale(4, RoundingMode.HALF_UP),
                    false
            ));
            invoiceRepository.save(seedInvoice);
        }

        if (stockAdjustmentRepository.count() == 0) {
            stockAdjustmentRepository.save(new StockAdjustmentEntity(
                    "ADJ-1001", "B2025-X", "M101", "RECONCILE", -2,
                    "Initial shelf audit variance check", "pharmacist", "PENDING", nowTs
            ));
        }

        if (purchaseOrderRepository.count() == 0) {
            PurchaseOrderEntity seedOrder = new PurchaseOrderEntity(
                    "PO-1001", "S101", "Apex Pharma Dist", "admin", "WAITING", nowTs
            );
            seedOrder.addItem(new PurchaseOrderItemEntity("M101", "Paracetamol 500mg", 50, 10.50));
            seedOrder.addItem(new PurchaseOrderItemEntity("M102", "Amoxicillin 250mg", 30, 31.50));
            purchaseOrderRepository.save(seedOrder);
        }

        if (purchaseRequestRepository.count() == 0) {
            purchaseRequestRepository.save(new PurchaseRequestEntity(
                    "REQ-1001", "M103", "Cetirizine 10mg", 60,
                    "Low stock replenishment after expired batch quarantine",
                    "pharmacist", "PENDING_ORDER", nowTs
            ));
        }

        if (auditLogRepository.count() == 0) {
            auditLogRepository.save(new AuditLogEntity(
                    "admin", "ADMIN", "SYSTEM_SEED", "DATABASE", "pharmacy_db",
                    "Initialized default pharmacy catalog, staff accounts, and seed ledger", nowTs
            ));
        }
    }

    // -------------------------------------------------------------------------
    // Authentication & Staff Management
    // -------------------------------------------------------------------------

    public UserAccount authenticate(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return null;
        }
        UserAccount account = userRepository.findById(username.trim())
                .filter(UserAccountEntity::isActive)
                .filter(u -> passwordEncoder.matches(rawPassword, u.getPasswordHash()))
                .map(this::toUserAccount)
                .orElse(null);

        if (account != null) {
            recordAudit(account.getUsername(), account.getRole(), "USER_LOGIN", "USER",
                    account.getUsername(), "User authenticated successfully");
        }
        return account;
    }

    public UserAccount getUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        return userRepository.findById(username.trim())
                .filter(UserAccountEntity::isActive)
                .map(this::toUserAccount)
                .orElse(null);
    }

    public List<Map<String, Object>> getAllStaff() {
        return userRepository.findAll().stream()
                .sorted(Comparator.comparing(UserAccountEntity::getUsername))
                .map(this::toStaffMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> createStaff(CreateStaffRequest req) {
        String uname = req.getUsername().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsById(uname)) {
            throw new BusinessRuleException("Username '" + uname + "' already exists.");
        }
        String normalizedRole = normalizeRole(req.getRole());
        UserAccountEntity entity = new UserAccountEntity(
                uname,
                passwordEncoder.encode(req.getPassword()),
                normalizedRole,
                req.getFullName().trim(),
                permissionsForRole(normalizedRole)
        );
        entity.setCreatedAt(LocalDateTime.now().format(TS_FORMAT));
        UserAccountEntity saved = userRepository.save(entity);
        recordAuditAction("STAFF_CREATED", "USER", uname,
                "Created staff account '" + uname + "' with role " + normalizedRole);
        return toStaffMap(saved);
    }

    @Transactional
    public Map<String, Object> updateStaffRole(String username, String newRole) {
        UserAccountEntity entity = userRepository.findById(username.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
        String normalizedRole = normalizeRole(newRole);
        String oldRole = entity.getRole();
        entity.setRole(normalizedRole);
        entity.setPermissionsCsv(String.join(",", permissionsForRole(normalizedRole)));
        UserAccountEntity saved = userRepository.save(entity);
        recordAuditAction("STAFF_ROLE_UPDATED", "USER", saved.getUsername(),
                "Changed role from " + oldRole + " to " + normalizedRole);
        return toStaffMap(saved);
    }

    @Transactional
    public Map<String, Object> setStaffActive(String username, boolean active) {
        UserAccountEntity entity = userRepository.findById(username.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
        if (!active && entity.getUsername().equalsIgnoreCase(currentUsername())) {
            throw new BusinessRuleException("You cannot deactivate your own active administrator session.");
        }
        entity.setActive(active);
        UserAccountEntity saved = userRepository.save(entity);
        recordAuditAction(active ? "STAFF_ACTIVATED" : "STAFF_DEACTIVATED", "USER", saved.getUsername(),
                "Updated active status to " + active);
        return toStaffMap(saved);
    }

    public List<Map<String, Object>> getStaffActivity(String username) {
        return auditLogRepository.findByUsernameIgnoreCaseOrderByIdDesc(username.trim()).stream()
                .map(this::toAuditMap)
                .toList();
    }

    public List<Map<String, Object>> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByIdDesc().stream()
                .map(this::toAuditMap)
                .toList();
    }

    public Page<Map<String, Object>> getAuditLogsPaged(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)));
        return auditLogRepository.findAllByOrderByIdDesc(pageable)
                .map(this::toAuditMap);
    }

    // -------------------------------------------------------------------------
    // Medicines Catalog Management
    // -------------------------------------------------------------------------

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll().stream()
                .filter(MedicineEntity::isActive)
                .map(this::toMedicine)
                .toList();
    }

    public List<Map<String, Object>> getMedicineCatalog(boolean includeInactive) {
        return medicineRepository.findAll().stream()
                .filter(m -> includeInactive || m.isActive())
                .sorted(Comparator.comparing(MedicineEntity::getId))
                .map(this::toMedicineDetailMap)
                .toList();
    }

    public Page<Map<String, Object>> getMedicineCatalogPaged(boolean includeInactive, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by("id").ascending());
        Page<MedicineEntity> entityPage = includeInactive
                ? medicineRepository.findAll(pageable)
                : medicineRepository.findByActiveTrue(pageable);
        return entityPage.map(this::toMedicineDetailMap);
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
        MedicineEntity entity = new MedicineEntity(
                med.getId(), med.getName(), med.getCategory(), med.getUnitPrice(), med.isRequiresPrescription());
        if (req.getGstPercent() != null && req.getGstPercent() >= 0) {
            entity.setGstPercent(req.getGstPercent());
        }
        if (req.getReorderLevel() != null && req.getReorderLevel() >= 0) {
            entity.setReorderLevel(req.getReorderLevel());
        }
        if (req.getProfitPercentage() != null && req.getProfitPercentage() >= 0) {
            entity.setProfitPercentage(round2(req.getProfitPercentage()));
        }
        MedicineEntity saved = medicineRepository.save(entity);
        recordAuditAction("MEDICINE_CREATED", "MEDICINE", saved.getId(),
                "Added medicine '" + saved.getName() + "' (Price: " + saved.getUnitPrice() + ")");
        return toMedicine(saved);
    }

    @Transactional
    public Map<String, Object> updateMedicine(String id, CreateMedicineRequest req) {
        MedicineEntity entity = medicineRepository.findByIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        entity.setName(req.getName().trim());
        entity.setCategory(req.getCategory().trim());
        entity.setUnitPrice(req.getUnitPrice());
        entity.setRequiresPrescription(req.isRequiresPrescription());
        if (req.getGstPercent() != null && req.getGstPercent() >= 0) {
            entity.setGstPercent(req.getGstPercent());
        }
        if (req.getReorderLevel() != null && req.getReorderLevel() >= 0) {
            entity.setReorderLevel(req.getReorderLevel());
        }
        if (req.getProfitPercentage() != null && req.getProfitPercentage() >= 0) {
            entity.setProfitPercentage(round2(req.getProfitPercentage()));
        }
        MedicineEntity saved = medicineRepository.save(entity);
        recordAuditAction("MEDICINE_UPDATED", "MEDICINE", saved.getId(),
                "Updated details for '" + saved.getName() + "' (Price: " + saved.getUnitPrice() + ")");
        return toMedicineDetailMap(saved);
    }

    @Transactional
    public Map<String, Object> updateMedicineProfitPercentage(String id, double profitPercentage) {
        if (profitPercentage < 0) {
            throw new BusinessRuleException("Profit percentage cannot be negative.");
        }
        MedicineEntity entity = medicineRepository.findByIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        double roundedPct = round2(profitPercentage);
        entity.setProfitPercentage(roundedPct);
        Double latestCost = resolveLatestMedicineUnitCost(entity.getId());
        if (latestCost != null && latestCost > 0) {
            entity.setUnitPrice(round2(latestCost * (1.0 + roundedPct / 100.0)));
        }
        MedicineEntity saved = medicineRepository.save(entity);
        recordAuditAction("MEDICINE_PROFIT_UPDATED", "MEDICINE", saved.getId(),
                "Updated profit percentage for '" + saved.getName() + "' to " + roundedPct
                        + "% (Retail Price: Rs " + saved.getUnitPrice() + ")");
        return toMedicineDetailMap(saved);
    }

    private Double resolveLatestMedicineUnitCost(String medicineId) {
        return purchaseLogRepository.findAll().stream()
                .filter(p -> p.getMedicineId().equalsIgnoreCase(medicineId)
                        && "APPROVED".equalsIgnoreCase(p.getApprovalStatus())
                        && p.getUnitCost() > 0.0)
                .max(Comparator.comparing(PurchaseLogEntity::getTimestamp))
                .map(PurchaseLogEntity::getUnitCost)
                .orElse(null);
    }

    @Transactional
    public Map<String, Object> setMedicineActive(String id, boolean active) {
        MedicineEntity entity = medicineRepository.findByIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        entity.setActive(active);
        MedicineEntity saved = medicineRepository.save(entity);
        recordAuditAction(active ? "MEDICINE_ACTIVATED" : "MEDICINE_DEACTIVATED", "MEDICINE", saved.getId(),
                (active ? "Activated" : "Deactivated") + " medicine '" + saved.getName() + "'");
        return toMedicineDetailMap(saved);
    }

    // -------------------------------------------------------------------------
    // Suppliers Management
    // -------------------------------------------------------------------------

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll().stream()
                .filter(SupplierEntity::isActive)
                .map(this::toSupplier)
                .toList();
    }

    public List<Map<String, Object>> getSupplierDirectory(boolean includeInactive) {
        return supplierRepository.findAll().stream()
                .filter(s -> includeInactive || s.isActive())
                .sorted(Comparator.comparing(SupplierEntity::getId))
                .map(this::toSupplierDetailMap)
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
        recordAuditAction("SUPPLIER_CREATED", "SUPPLIER", saved.getId(),
                "Registered supplier '" + saved.getName() + "'");
        return toSupplier(saved);
    }

    @Transactional
    public Map<String, Object> updateSupplier(String id, CreateSupplierRequest req) {
        SupplierEntity entity = supplierRepository.findByIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        entity.setName(req.getName().trim());
        entity.setContactPerson(req.getContactPerson().trim());
        entity.setPhone(req.getPhone().trim());
        SupplierEntity saved = supplierRepository.save(entity);
        recordAuditAction("SUPPLIER_UPDATED", "SUPPLIER", saved.getId(),
                "Updated supplier '" + saved.getName() + "'");
        return toSupplierDetailMap(saved);
    }

    @Transactional
    public Map<String, Object> setSupplierActive(String id, boolean active) {
        SupplierEntity entity = supplierRepository.findByIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        entity.setActive(active);
        SupplierEntity saved = supplierRepository.save(entity);
        recordAuditAction(active ? "SUPPLIER_ACTIVATED" : "SUPPLIER_DEACTIVATED", "SUPPLIER", saved.getId(),
                (active ? "Activated" : "Deactivated") + " supplier '" + saved.getName() + "'");
        return toSupplierDetailMap(saved);
    }

    public Map<String, Object> getSupplierHistory(String supplierId) {
        SupplierEntity supplier = supplierRepository.findByIdIgnoreCase(supplierId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", supplierId));
        List<Map<String, Object>> purchases = purchaseLogRepository.findAll().stream()
                .filter(p -> p.getSupplierId().equalsIgnoreCase(supplier.getId()))
                .sorted((a, b) -> b.getPurchaseId().compareTo(a.getPurchaseId()))
                .map(this::toPurchaseMap)
                .toList();
        double totalSpend = purchases.stream()
                .mapToDouble(p -> ((Number) p.get("totalCost")).doubleValue())
                .sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("supplier", toSupplierDetailMap(supplier));
        result.put("purchaseCount", purchases.size());
        result.put("totalSpend", round2(totalSpend));
        result.put("purchases", purchases);
        return result;
    }

    // -------------------------------------------------------------------------
    // Batches, Purchases, Quarantine & Stock Adjustments
    // -------------------------------------------------------------------------

    public List<Batch> getAllBatches() {
        return batchRepository.findAll().stream()
                .map(this::toBatch)
                .toList();
    }

    public List<Map<String, Object>> getAllBatchesDetailed() {
        Map<String, String> medNames = new HashMap<>();
        for (MedicineEntity m : medicineRepository.findAll()) {
            medNames.put(m.getId().toUpperCase(Locale.ROOT), m.getName());
        }
        return batchRepository.findAll().stream()
                .sorted(Comparator.comparing(BatchEntity::getExpiryDate))
                .map(b -> toBatchDetailMap(b, medNames.getOrDefault(b.getMedicineId().toUpperCase(Locale.ROOT), b.getMedicineId())))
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
                .filter(b -> b.isExpired() && b.getQuantity() > 0
                        && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition()))
                .map(this::toBatch)
                .toList();
    }

    public List<Batch> getQuarantinedBatches() {
        return batchRepository.findAll().stream()
                .filter(b -> b.isQuarantined() && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition()))
                .map(this::toBatch)
                .toList();
    }

    @Transactional
    public Map<String, Object> quarantineExpiredBatches() {
        List<BatchEntity> toQuarantine = batchRepository.findAll().stream()
                .filter(b -> !b.isQuarantined() && b.isExpired()
                        && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition()))
                .toList();

        String ts = LocalDateTime.now().format(TS_FORMAT);
        String actor = currentUsername();
        long units = 0;
        for (BatchEntity entity : toQuarantine) {
            entity.setQuarantined(true);
            entity.setExpiryDisposition("DECLARED_EXPIRED");
            entity.setDeclaredExpiredBy(actor);
            entity.setDeclaredExpiredAt(ts);
            units += entity.getQuantity();
        }
        batchRepository.saveAll(toQuarantine);
        recordAuditAction("BATCHES_QUARANTINED", "BATCH", "EXPIRED_SWEEP",
                "Pharmacist declared " + toQuarantine.size() + " expired batches (" + units + " units)");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("quarantinedCount", toQuarantine.size());
        result.put("quarantinedUnits", units);
        result.put("batches", toQuarantine.stream().map(this::toBatch).toList());
        return result;
    }

    @Transactional
    public Map<String, Object> declareBatchExpired(String batchNumber) {
        BatchEntity entity = batchRepository.findByBatchNumberIgnoreCase(batchNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Batch", batchNumber));

        if ("MOVED_TO_RETURN".equalsIgnoreCase(entity.getExpiryDisposition())) {
            throw new BusinessRuleException("Batch '" + entity.getBatchNumber() + "' has already been moved to return.");
        }
        if ("DECLARED_EXPIRED".equalsIgnoreCase(entity.getExpiryDisposition()) && entity.isQuarantined()) {
            throw new BusinessRuleException("Batch '" + entity.getBatchNumber() + "' is already declared expired.");
        }

        String ts = LocalDateTime.now().format(TS_FORMAT);
        entity.setQuarantined(true);
        entity.setExpiryDisposition("DECLARED_EXPIRED");
        entity.setDeclaredExpiredBy(currentUsername());
        entity.setDeclaredExpiredAt(ts);
        BatchEntity saved = batchRepository.save(entity);

        String medName = medicineRepository.findByIdIgnoreCase(saved.getMedicineId())
                .map(MedicineEntity::getName)
                .orElse(saved.getMedicineId());
        recordAuditAction("BATCH_DECLARED_EXPIRED", "BATCH", saved.getBatchNumber(),
                "Pharmacist declared batch " + saved.getBatchNumber() + " (" + medName + ", qty=" + saved.getQuantity() + ") expired");
        return toBatchDetailMap(saved, medName);
    }

    @Transactional
    public Map<String, Object> moveBatchToReturn(String batchNumber) {
        BatchEntity entity = batchRepository.findByBatchNumberIgnoreCase(batchNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Batch", batchNumber));

        if ("MOVED_TO_RETURN".equalsIgnoreCase(entity.getExpiryDisposition())) {
            throw new BusinessRuleException("Batch '" + entity.getBatchNumber() + "' is already moved to return.");
        }
        if (!"DECLARED_EXPIRED".equalsIgnoreCase(entity.getExpiryDisposition())) {
            throw new BusinessRuleException(
                    "Pharmacist must declare batch '" + entity.getBatchNumber() + "' expired before Admin can move it to return.");
        }

        String ts = LocalDateTime.now().format(TS_FORMAT);
        int qtyToReturn = entity.getQuantity();
        entity.setReturnedQuantity(qtyToReturn);
        entity.setQuantity(0);
        entity.setQuarantined(true);
        entity.setExpiryDisposition("MOVED_TO_RETURN");
        entity.setReturnedBy(currentUsername());
        entity.setReturnedAt(ts);
        BatchEntity saved = batchRepository.save(entity);

        if (qtyToReturn > 0) {
            String adjId = "ADJ-" + (1000 + stockAdjustmentRepository.count() + 1);
            StockAdjustmentEntity retAdj = new StockAdjustmentEntity(
                    adjId, saved.getBatchNumber(), saved.getMedicineId(), "RETURNED", -qtyToReturn,
                    "Admin moved pharmacist-declared expired batch to vendor return",
                    saved.getDeclaredExpiredBy() != null ? saved.getDeclaredExpiredBy() : "pharmacist",
                    "APPROVED", ts
            );
            retAdj.setApprovedBy(currentUsername());
            retAdj.setReviewedAt(ts);
            stockAdjustmentRepository.save(retAdj);
        }

        String medName = medicineRepository.findByIdIgnoreCase(saved.getMedicineId())
                .map(MedicineEntity::getName)
                .orElse(saved.getMedicineId());
        recordAuditAction("BATCH_MOVED_TO_RETURN", "BATCH", saved.getBatchNumber(),
                "Admin moved batch " + saved.getBatchNumber() + " (" + qtyToReturn + " units of " + medName + ") to vendor return");
        return toBatchDetailMap(saved, medName);
    }

    public List<Map<String, Object>> getAllPurchases() {
        return purchaseLogRepository.findAll().stream()
                .sorted((a, b) -> b.getPurchaseId().compareTo(a.getPurchaseId()))
                .map(this::toPurchaseMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> recordPurchase(PurchaseEntryRequest req) {
        MedicineEntity med = medicineRepository.findByIdIgnoreCase(req.getMedicineId().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", req.getMedicineId()));
        SupplierEntity sup = supplierRepository.findByIdIgnoreCase(req.getSupplierId().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", req.getSupplierId()));

        if (!med.isActive()) {
            throw new BusinessRuleException("Medicine '" + med.getName() + "' is deactivated and cannot receive new stock.");
        }
        if (!sup.isActive()) {
            throw new BusinessRuleException("Supplier '" + sup.getName() + "' is deactivated.");
        }
        if (req.getExpiryDate().isBefore(LocalDate.now())) {
            throw new ExpiredBatchException(req.getBatchNumber(), med.getId(), req.getExpiryDate());
        }
        if (batchRepository.findByBatchNumberIgnoreCase(req.getBatchNumber().trim()).isPresent()) {
            throw new BusinessRuleException("Batch number '" + req.getBatchNumber().trim() + "' already exists.");
        }

        boolean needsApproval = Boolean.TRUE.equals(req.getRequiresApproval()) || req.getQuantity() > 500;
        Batch batch = new Batch(req.getBatchNumber(), med.getId(), req.getExpiryDate(), req.getQuantity());
        batchRepository.save(new BatchEntity(
                batch.getBatchNumber(), batch.getMedicineId(), batch.getExpiryDate(), batch.getQuantity(), needsApproval));

        String purchaseId = "PUR-" + (1000 + purchaseLogRepository.count() + 1);
        String ts = LocalDateTime.now().format(TS_FORMAT);
        double unitCost = (req.getUnitCost() != null && req.getUnitCost() > 0)
                ? round2(req.getUnitCost())
                : 0.0;

        PurchaseLogEntity log = new PurchaseLogEntity(
                purchaseId, sup.getId(), sup.getName(), med.getId(), med.getName(),
                batch.getBatchNumber(), req.getQuantity(), req.getExpiryDate().toString(), ts);
        log.setUnitCost(unitCost);
        log.setApprovalStatus(needsApproval ? "PENDING_APPROVAL" : "APPROVED");
        log.setRecordedBy(currentUsername());
        if (!needsApproval) {
            log.setApprovedBy(currentUsername());
            log.setApprovedAt(ts);
        }
        PurchaseLogEntity savedLog = purchaseLogRepository.save(log);

        recordAuditAction("PURCHASE_RECORDED", "PURCHASE", purchaseId,
                "Recorded " + req.getQuantity() + " units of " + med.getName() + " (" + batch.getBatchNumber()
                        + "), status=" + savedLog.getApprovalStatus());
        return toPurchaseMap(savedLog);
    }

    @Transactional
    public Map<String, Object> approvePurchase(String purchaseId, boolean approved) {
        PurchaseLogEntity purchase = purchaseLogRepository.findById(purchaseId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Purchase", purchaseId));
        if (!"PENDING_APPROVAL".equalsIgnoreCase(purchase.getApprovalStatus())) {
            throw new BusinessRuleException("Purchase '" + purchaseId + "' is already " + purchase.getApprovalStatus());
        }
        String ts = LocalDateTime.now().format(TS_FORMAT);
        purchase.setApprovalStatus(approved ? "APPROVED" : "REJECTED");
        purchase.setApprovedBy(currentUsername());
        purchase.setApprovedAt(ts);
        PurchaseLogEntity saved = purchaseLogRepository.save(purchase);

        batchRepository.findByBatchNumberIgnoreCase(purchase.getBatchNumber()).ifPresent(batch -> {
            if (approved && !batch.isExpired()) {
                batch.setQuarantined(false);
            } else {
                batch.setQuarantined(true);
                if (!approved) {
                    batch.setQuantity(0);
                }
            }
            batchRepository.save(batch);
        });

        recordAuditAction(approved ? "PURCHASE_APPROVED" : "PURCHASE_REJECTED", "PURCHASE", saved.getPurchaseId(),
                (approved ? "Approved" : "Rejected") + " purchase batch " + saved.getBatchNumber());
        return toPurchaseMap(saved);
    }

    public List<Map<String, Object>> getAllPurchaseRequests() {
        return purchaseRequestRepository.findAll().stream()
                .sorted((a, b) -> b.getRequestId().compareTo(a.getRequestId()))
                .map(this::toPurchaseRequestMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> createPurchaseRequest(CreatePurchaseRequestDTO req) {
        MedicineEntity med = medicineRepository.findByIdIgnoreCase(req.getMedicineId().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", req.getMedicineId()));
        if (!med.isActive()) {
            throw new BusinessRuleException("Medicine '" + med.getName() + "' is deactivated.");
        }
        if (req.getQuantity() <= 0) {
            throw new BusinessRuleException("Requested quantity must be at least 1.");
        }

        String requestId = "REQ-" + (1000 + purchaseRequestRepository.count() + 1);
        while (purchaseRequestRepository.existsById(requestId)) {
            requestId = "REQ-" + (1000 + purchaseRequestRepository.count() + 2);
        }
        String ts = LocalDateTime.now().format(TS_FORMAT);
        String notes = (req.getReason() != null && !req.getReason().isBlank())
                ? req.getReason().trim()
                : "Requested by pharmacist";

        PurchaseRequestEntity entity = new PurchaseRequestEntity(
                requestId, med.getId(), med.getName(), req.getQuantity(), notes,
                currentUsername(), "PENDING_ORDER", ts
        );
        PurchaseRequestEntity saved = purchaseRequestRepository.save(entity);
        recordAuditAction("PURCHASE_REQUEST_CREATED", "PURCHASE_REQUEST", saved.getRequestId(),
                "Pharmacist requested " + saved.getRequestedQuantity() + " units of " + med.getName() + " from Admin");
        return toPurchaseRequestMap(saved);
    }

    @Transactional
    public Map<String, Object> rejectPurchaseRequest(String requestId, String reason) {
        PurchaseRequestEntity req = purchaseRequestRepository.findById(requestId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseRequest", requestId));
        if (!"PENDING_ORDER".equalsIgnoreCase(req.getStatus())) {
            throw new BusinessRuleException("Purchase request '" + requestId + "' is already " + req.getStatus());
        }
        String ts = LocalDateTime.now().format(TS_FORMAT);
        req.setStatus("REJECTED");
        req.setReviewedBy(currentUsername());
        req.setReviewedAt(ts);
        if (reason != null && !reason.isBlank()) {
            req.setReason(req.getReason() + " | Rejected: " + reason.trim());
        }
        PurchaseRequestEntity saved = purchaseRequestRepository.save(req);
        recordAuditAction("PURCHASE_REQUEST_REJECTED", "PURCHASE_REQUEST", saved.getRequestId(),
                "Admin rejected purchase request for " + saved.getMedicineName());
        return toPurchaseRequestMap(saved);
    }

    public List<Map<String, Object>> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll().stream()
                .sorted((a, b) -> b.getOrderId().compareTo(a.getOrderId()))
                .map(this::toPurchaseOrderMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> createPurchaseOrder(CreatePurchaseOrderRequest req) {
        SupplierEntity sup = supplierRepository.findByIdIgnoreCase(req.getSupplierId().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", req.getSupplierId()));
        if (!sup.isActive()) {
            throw new BusinessRuleException("Supplier '" + sup.getName() + "' is deactivated.");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new BusinessRuleException("Purchase order must include at least one medicine.");
        }

        String orderId = "PO-" + (1000 + purchaseOrderRepository.count() + 1);
        while (purchaseOrderRepository.existsById(orderId)) {
            orderId = "PO-" + (1000 + purchaseOrderRepository.count() + 2);
        }
        String ts = LocalDateTime.now().format(TS_FORMAT);
        PurchaseOrderEntity order = new PurchaseOrderEntity(
                orderId, sup.getId(), sup.getName(), currentUsername(), "WAITING", ts);

        for (CreatePurchaseOrderRequest.OrderLineItem line : req.getItems()) {
            MedicineEntity med = medicineRepository.findByIdIgnoreCase(line.getMedicineId().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine", line.getMedicineId()));
            if (!med.isActive()) {
                throw new BusinessRuleException("Medicine '" + med.getName() + "' is deactivated.");
            }
            if (line.getQuantity() <= 0) {
                throw new BusinessRuleException("Ordered quantity must be at least 1 for " + med.getName());
            }
            Double unitCost = (line.getUnitCost() != null && line.getUnitCost() > 0)
                    ? round2(line.getUnitCost())
                    : 0.0;
            order.addItem(new PurchaseOrderItemEntity(med.getId(), med.getName(), line.getQuantity(), unitCost));
        }

        PurchaseOrderEntity saved = purchaseOrderRepository.save(order);
        if (req.getRequestId() != null && !req.getRequestId().isBlank()) {
            PurchaseRequestEntity purReq = purchaseRequestRepository.findById(req.getRequestId().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("PurchaseRequest", req.getRequestId()));
            if (!"PENDING_ORDER".equalsIgnoreCase(purReq.getStatus())) {
                throw new BusinessRuleException("Purchase request '" + purReq.getRequestId() + "' is already " + purReq.getStatus());
            }
            purReq.setStatus("ORDERED");
            purReq.setOrderId(saved.getOrderId());
            purReq.setReviewedBy(currentUsername());
            purReq.setReviewedAt(ts);
            purchaseRequestRepository.save(purReq);
            recordAuditAction("PURCHASE_REQUEST_ORDERED", "PURCHASE_REQUEST", purReq.getRequestId(),
                    "Admin created supplier order " + saved.getOrderId() + " for request " + purReq.getRequestId());
        }
        recordAuditAction("PURCHASE_ORDER_CREATED", "PURCHASE_ORDER", saved.getOrderId(),
                "Admin created purchase order to " + sup.getName() + " with " + saved.getItems().size() + " medicine(s)");
        return toPurchaseOrderMap(saved);
    }

    @Transactional
    public Map<String, Object> togglePurchaseOrderItemReceipt(String orderId, Long itemId, ReceiveOrderItemRequest req) {
        PurchaseOrderEntity order = purchaseOrderRepository.findById(orderId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", orderId));
        PurchaseOrderItemEntity targetItem = order.getItems().stream()
                .filter(i -> Objects.equals(i.getId(), itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrderItem", String.valueOf(itemId)));

        String ts = LocalDateTime.now().format(TS_FORMAT);
        if (req.isReceived()) {
            if (!targetItem.isReceived()) {
                MedicineEntity med = medicineRepository.findByIdIgnoreCase(targetItem.getMedicineId())
                        .orElseThrow(() -> new ResourceNotFoundException("Medicine", targetItem.getMedicineId()));
                String rawBatch = req.getBatchNumber();
                String batchNumber = (rawBatch != null && !rawBatch.isBlank())
                        ? rawBatch.trim()
                        : ("B-" + order.getOrderId() + "-" + targetItem.getMedicineId() + "-" + targetItem.getId());
                LocalDate expiry = req.getExpiryDate() != null
                        ? req.getExpiryDate()
                        : LocalDate.now().plusMonths(12);
                if (expiry.isBefore(LocalDate.now())) {
                    throw new ExpiredBatchException(batchNumber, med.getId(), expiry);
                }

                Optional<BatchEntity> existingBatch = batchRepository.findByBatchNumberIgnoreCase(batchNumber);
                if (existingBatch.isPresent()) {
                    BatchEntity batch = existingBatch.get();
                    if (!batch.getMedicineId().equalsIgnoreCase(med.getId())) {
                        throw new BusinessRuleException("Batch number '" + batchNumber + "' belongs to another medicine.");
                    }
                    batch.setQuantity(batch.getQuantity() + targetItem.getOrderedQuantity());
                    batchRepository.save(batch);
                } else {
                    batchRepository.save(new BatchEntity(
                            batchNumber, med.getId(), expiry, targetItem.getOrderedQuantity(), false));
                }

                double unitCost = (req.getUnitCost() != null && req.getUnitCost() > 0)
                        ? round2(req.getUnitCost())
                        : (targetItem.getExpectedUnitCost() != null && targetItem.getExpectedUnitCost() > 0
                            ? round2(targetItem.getExpectedUnitCost())
                            : 0.0);
                if (unitCost == 0.0 && med.getUnitPrice() > 0) {
                    unitCost = round2(med.getUnitPrice() / (1.0 + med.getProfitPercentage() / 100.0));
                }

                String purchaseId = "PUR-" + (1000 + purchaseLogRepository.count() + 1);
                PurchaseLogEntity log = new PurchaseLogEntity(
                        purchaseId, order.getSupplierId(), order.getSupplierName(),
                        med.getId(), med.getName(), batchNumber,
                        targetItem.getOrderedQuantity(), expiry.toString(), ts);
                log.setUnitCost(unitCost);
                log.setProfitPercentage(med.getProfitPercentage());
                log.setApprovalStatus("APPROVED");
                log.setRecordedBy(currentUsername());
                log.setApprovedBy(order.getOrderedBy());
                log.setApprovedAt(ts);
                purchaseLogRepository.save(log);

                targetItem.setReceived(true);
                targetItem.setBatchNumber(batchNumber);
                targetItem.setExpiryDate(expiry.toString());
                targetItem.setReceivedBy(currentUsername());
                targetItem.setReceivedAt(ts);
            }
        } else {
            if (targetItem.isReceived()) {
                if (targetItem.getBatchNumber() != null) {
                    batchRepository.findByBatchNumberIgnoreCase(targetItem.getBatchNumber()).ifPresent(batch -> {
                        if (batch.getQuantity() < targetItem.getOrderedQuantity()) {
                            throw new BusinessRuleException(
                                    "Cannot uncheck received item: stock from batch '" + batch.getBatchNumber() + "' has already been dispensed.");
                        }
                        int remaining = batch.getQuantity() - targetItem.getOrderedQuantity();
                        if (remaining == 0) {
                            batchRepository.delete(batch);
                        } else {
                            batch.setQuantity(remaining);
                            batchRepository.save(batch);
                        }
                    });
                }
                targetItem.setReceived(false);
                targetItem.setBatchNumber(null);
                targetItem.setExpiryDate(null);
                targetItem.setReceivedBy(null);
                targetItem.setReceivedAt(null);
            }
        }

        // Remain WAITING until Pharmacist explicitly confirms order receipt after all checkboxes are checked
        order.setStatus("WAITING");
        order.setCompletedAt(null);

        PurchaseOrderEntity saved = purchaseOrderRepository.save(order);
        recordAuditAction(
                req.isReceived() ? "PURCHASE_ORDER_ITEM_RECEIVED" : "PURCHASE_ORDER_ITEM_UNCHECKED",
                "PURCHASE_ORDER",
                saved.getOrderId(),
                "Marked " + targetItem.getMedicineName() + " received=" + req.isReceived() + "; orderStatus=" + saved.getStatus());
        return toPurchaseOrderMap(saved);
    }

    @Transactional
    public Map<String, Object> confirmPurchaseOrderReceived(String orderId) {
        PurchaseOrderEntity order = purchaseOrderRepository.findById(orderId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", orderId));
        if (order.getItems().isEmpty()) {
            throw new BusinessRuleException("Purchase order '" + orderId + "' has no items.");
        }
        boolean allChecked = order.getItems().stream().allMatch(PurchaseOrderItemEntity::isReceived);
        if (!allChecked) {
            throw new BusinessRuleException("Please check all medicine items before confirming order receipt.");
        }
        if ("RECEIVED".equalsIgnoreCase(order.getStatus())) {
            return toPurchaseOrderMap(order);
        }

        String ts = LocalDateTime.now().format(TS_FORMAT);
        order.setStatus("RECEIVED");
        order.setCompletedAt(ts);
        PurchaseOrderEntity saved = purchaseOrderRepository.save(order);

        recordAuditAction("PURCHASE_ORDER_RECEIVED", "PURCHASE_ORDER", saved.getOrderId(),
                "Pharmacist confirmed receipt of all " + saved.getItems().size() + " medicine(s)");
        return toPurchaseOrderMap(saved);
    }

    public List<Map<String, Object>> getAllStockAdjustments() {
        return stockAdjustmentRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toAdjustmentMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> recordStockAdjustment(StockAdjustmentRequest req) {
        BatchEntity batch = batchRepository.findByBatchNumberIgnoreCase(req.getBatchNumber().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Batch", req.getBatchNumber()));
        String type = req.getAdjustmentType().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("RECONCILE", "DAMAGED", "RETURNED", "MANUAL_ADJUSTMENT").contains(type)) {
            throw new BusinessRuleException("Unsupported adjustment type: " + type);
        }
        int delta = req.getQuantityDelta();
        if (delta == 0) {
            throw new BusinessRuleException("Quantity adjustment delta cannot be 0.");
        }
        if ((type.equals("DAMAGED") || type.equals("RETURNED")) && delta > 0) {
            delta = -delta;
        }
        if (batch.getQuantity() + delta < 0) {
            throw new InsufficientStockException(batch.getMedicineId(), Math.abs(delta), batch.getQuantity());
        }

        boolean isAdmin = currentRole().equals("ADMIN");
        String ts = LocalDateTime.now().format(TS_FORMAT);
        String adjId = "ADJ-" + (1000 + stockAdjustmentRepository.count() + 1);
        StockAdjustmentEntity entity = new StockAdjustmentEntity(
                adjId, batch.getBatchNumber(), batch.getMedicineId(), type, delta,
                req.getReason().trim(), currentUsername(), isAdmin ? "APPROVED" : "PENDING", ts
        );

        if (isAdmin) {
            batch.setQuantity(batch.getQuantity() + delta);
            batchRepository.save(batch);
            entity.setApprovedBy(currentUsername());
            entity.setReviewedAt(ts);
        }

        StockAdjustmentEntity saved = stockAdjustmentRepository.save(entity);
        recordAuditAction("STOCK_ADJUSTMENT_" + saved.getStatus(), "BATCH", batch.getBatchNumber(),
                type + " delta " + delta + " (" + req.getReason().trim() + ")");
        return toAdjustmentMap(saved);
    }

    @Transactional
    public Map<String, Object> authorizeStockAdjustment(String adjustmentId, boolean approved) {
        StockAdjustmentEntity entity = stockAdjustmentRepository.findById(adjustmentId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("StockAdjustment", adjustmentId));
        if (!"PENDING".equalsIgnoreCase(entity.getStatus())) {
            throw new BusinessRuleException("Adjustment '" + adjustmentId + "' is already " + entity.getStatus());
        }
        String ts = LocalDateTime.now().format(TS_FORMAT);
        if (approved) {
            BatchEntity batch = batchRepository.findByBatchNumberIgnoreCase(entity.getBatchNumber())
                    .orElseThrow(() -> new ResourceNotFoundException("Batch", entity.getBatchNumber()));
            if (batch.getQuantity() + entity.getQuantityDelta() < 0) {
                throw new InsufficientStockException(batch.getMedicineId(),
                        Math.abs(entity.getQuantityDelta()), batch.getQuantity());
            }
            batch.setQuantity(batch.getQuantity() + entity.getQuantityDelta());
            batchRepository.save(batch);
            entity.setStatus("APPROVED");
        } else {
            entity.setStatus("REJECTED");
        }
        entity.setApprovedBy(currentUsername());
        entity.setReviewedAt(ts);
        StockAdjustmentEntity saved = stockAdjustmentRepository.save(entity);
        recordAuditAction(approved ? "STOCK_ADJUSTMENT_APPROVED" : "STOCK_ADJUSTMENT_REJECTED",
                "STOCK_ADJUSTMENT", saved.getAdjustmentId(),
                (approved ? "Applied" : "Rejected") + " delta " + saved.getQuantityDelta() + " on " + saved.getBatchNumber());
        return toAdjustmentMap(saved);
    }

    // -------------------------------------------------------------------------
    // POS Billing, GST, Invoices, Cancellation & Refunds
    // -------------------------------------------------------------------------

    private record BatchAllocation(String batchNumber, int quantity) {
    }

    @Transactional
    public Invoice createInvoice(CreateInvoiceRequest req) {
        if (req.getMedicineId() == null || req.getMedicineId().isBlank()) {
            throw new IllegalArgumentException("Medicine ID cannot be blank.");
        }
        if (req.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }

        MedicineEntity medEntity = medicineRepository.findByIdIgnoreCase(req.getMedicineId().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", req.getMedicineId()));
        if (!medEntity.isActive()) {
            throw new BusinessRuleException("Medicine '" + medEntity.getName() + "' is deactivated and cannot be billed.");
        }
        Medicine medicine = toMedicine(medEntity);

        if (medicine.isRequiresPrescription()) {
            if (req.getPrescriptionReference() == null || req.getPrescriptionReference().trim().isEmpty()) {
                throw new InvalidPrescriptionException(medicine.getId(), medicine.getName());
            }
        }

        List<BatchAllocation> allocations = allocateBatchAllocations(medicine, req.getQuantity(), req.getBatchNumber());
        String allocatedBatch = allocations.stream().map(BatchAllocation::batchNumber).reduce((a, b) -> a + "," + b).orElse("");

        BigDecimal totalBd = BigDecimal.valueOf(medicine.getUnitPrice())
                .multiply(BigDecimal.valueOf(req.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal gstPctBd = BigDecimal.valueOf(medEntity.getGstPercent()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gstBd = totalBd.multiply(gstPctBd)
                .divide(BigDecimal.valueOf(100).add(gstPctBd), 2, RoundingMode.HALF_UP);
        BigDecimal subtotalBd = totalBd.subtract(gstBd).setScale(2, RoundingMode.HALF_UP);

        String invoiceId = "INV-" + (1000 + invoiceRepository.count() + 1);
        String ts = LocalDateTime.now().format(TS_FORMAT);
        InvoiceEntity entity = new InvoiceEntity(invoiceId, medicine.getName(), req.getQuantity(), totalBd.doubleValue(), ts);
        entity.setMedicineId(medicine.getId());
        entity.setBatchNumber(allocatedBatch);
        entity.setSubtotalAmount(subtotalBd.doubleValue());
        entity.setGstAmount(gstBd.doubleValue());
        entity.setPaymentMethod("CASH");
        entity.setStatus("PAID");
        entity.setPrescriptionReference(req.getPrescriptionReference() != null ? req.getPrescriptionReference().trim() : null);
        entity.setBilledBy(currentUsername());
        entity.setItemsSummary(medicine.getName() + " x " + req.getQuantity() + " (" + allocatedBatch + ")");

        BigDecimal allocatedSubSum = BigDecimal.ZERO;
        BigDecimal allocatedGstSum = BigDecimal.ZERO;
        BigDecimal unitSellingPriceBd = BigDecimal.valueOf(medicine.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
        for (int i = 0; i < allocations.size(); i++) {
            BatchAllocation alloc = allocations.get(i);
            boolean isLast = (i == allocations.size() - 1);
            BigDecimal itemSub = isLast
                    ? subtotalBd.subtract(allocatedSubSum).setScale(2, RoundingMode.HALF_UP)
                    : subtotalBd.multiply(BigDecimal.valueOf(alloc.quantity()))
                            .divide(BigDecimal.valueOf(req.getQuantity()), 2, RoundingMode.HALF_UP);
            BigDecimal itemGst = isLast
                    ? gstBd.subtract(allocatedGstSum).setScale(2, RoundingMode.HALF_UP)
                    : gstBd.multiply(BigDecimal.valueOf(alloc.quantity()))
                            .divide(BigDecimal.valueOf(req.getQuantity()), 2, RoundingMode.HALF_UP);
            allocatedSubSum = allocatedSubSum.add(itemSub);
            allocatedGstSum = allocatedGstSum.add(itemGst);

            BigDecimal unitCost = resolveBatchUnitCost(alloc.batchNumber());
            entity.addItem(new InvoiceItemEntity(
                    medicine.getId(),
                    medicine.getName(),
                    medEntity.getCategory(),
                    alloc.batchNumber(),
                    alloc.quantity(),
                    unitSellingPriceBd,
                    gstPctBd,
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    itemSub,
                    itemGst,
                    unitCost,
                    unitCost == null
            ));
        }

        InvoiceEntity saved = invoiceRepository.save(entity);
        recordAuditAction("INVOICE_CREATED", "INVOICE", saved.getInvoiceId(),
                "Billed " + req.getQuantity() + " x " + medicine.getName() + " = Rs " + totalBd.doubleValue());
        return toInvoice(saved);
    }

    @Transactional
    public Map<String, Object> createCartInvoice(CartInvoiceRequest req) {
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new BusinessRuleException("Billing cart cannot be empty.");
        }

        BigDecimal subtotalBd = BigDecimal.ZERO;
        BigDecimal totalGstBd = BigDecimal.ZERO;
        int totalUnits = 0;
        List<String> summaryParts = new ArrayList<>();
        List<InvoiceItemEntity> lineEntities = new ArrayList<>();
        String firstMedId = null;
        String firstBatch = null;

        for (CartInvoiceRequest.CartLineItem item : req.getItems()) {
            MedicineEntity medEntity = medicineRepository.findByIdIgnoreCase(item.getMedicineId().trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine", item.getMedicineId()));
            if (!medEntity.isActive()) {
                throw new BusinessRuleException("Medicine '" + medEntity.getName() + "' is deactivated and cannot be billed.");
            }
            Medicine medicine = toMedicine(medEntity);

            if (medicine.isRequiresPrescription()
                    && (req.getPrescriptionReference() == null || req.getPrescriptionReference().isBlank())) {
                throw new InvalidPrescriptionException(medicine.getId(), medicine.getName());
            }

            List<BatchAllocation> allocations = allocateBatchAllocations(medicine, item.getQuantity(), item.getBatchNumber());
            String allocatedBatch = allocations.stream().map(BatchAllocation::batchNumber).reduce((a, b) -> a + "," + b).orElse("");
            BigDecimal unitPriceBd = BigDecimal.valueOf(medicine.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal gstPctBd = BigDecimal.valueOf(medEntity.getGstPercent()).setScale(2, RoundingMode.HALF_UP);

            for (BatchAllocation alloc : allocations) {
                BigDecimal allocSub = unitPriceBd.multiply(BigDecimal.valueOf(alloc.quantity())).setScale(2, RoundingMode.HALF_UP);
                BigDecimal allocGst = allocSub.multiply(gstPctBd)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                subtotalBd = subtotalBd.add(allocSub);
                totalGstBd = totalGstBd.add(allocGst);

                BigDecimal unitCost = resolveBatchUnitCost(alloc.batchNumber());
                lineEntities.add(new InvoiceItemEntity(
                        medicine.getId(),
                        medicine.getName(),
                        medEntity.getCategory(),
                        alloc.batchNumber(),
                        alloc.quantity(),
                        unitPriceBd,
                        gstPctBd,
                        BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                        allocSub,
                        allocGst,
                        unitCost,
                        unitCost == null
                ));
            }

            totalUnits += item.getQuantity();
            if (firstMedId == null) {
                firstMedId = medicine.getId();
                firstBatch = allocatedBatch;
            }
            summaryParts.add(medicine.getName() + " x " + item.getQuantity() + " [" + allocatedBatch + "]");
        }

        BigDecimal grandTotalBd = subtotalBd.add(totalGstBd).setScale(2, RoundingMode.HALF_UP);
        String displayName = summaryParts.size() == 1
                ? summaryParts.get(0).replaceAll("\\s*\\[.*]$", "").replaceAll("\\s+x\\s+\\d+$", "")
                : "Cart (" + summaryParts.size() + " items)";
        String paymentMethod = (req.getPaymentMethod() == null || req.getPaymentMethod().isBlank())
                ? "CASH"
                : req.getPaymentMethod().trim().toUpperCase(Locale.ROOT);

        String invoiceId = "INV-" + (1000 + invoiceRepository.count() + 1);
        String ts = LocalDateTime.now().format(TS_FORMAT);
        InvoiceEntity entity = new InvoiceEntity(invoiceId, displayName, totalUnits, grandTotalBd.doubleValue(), ts);
        entity.setMedicineId(firstMedId);
        entity.setBatchNumber(firstBatch);
        entity.setSubtotalAmount(subtotalBd.doubleValue());
        entity.setGstAmount(totalGstBd.doubleValue());
        entity.setPaymentMethod(paymentMethod);
        entity.setStatus("PAID");
        entity.setPrescriptionReference(req.getPrescriptionReference() != null ? req.getPrescriptionReference().trim() : null);
        entity.setBilledBy(currentUsername());
        entity.setItemsSummary(String.join("; ", summaryParts));
        for (InvoiceItemEntity lineEntity : lineEntities) {
            entity.addItem(lineEntity);
        }

        InvoiceEntity saved = invoiceRepository.save(entity);
        recordAuditAction("INVOICE_CREATED", "INVOICE", saved.getInvoiceId(),
                "Cart POS bill (" + paymentMethod + "): " + saved.getItemsSummary() + " | Total: Rs " + grandTotalBd.doubleValue());
        return toInvoiceDetailMap(saved);
    }

    private BigDecimal resolveBatchUnitCost(String batchNumber) {
        if (batchNumber == null || batchNumber.isBlank()) {
            return null;
        }
        List<PurchaseLogEntity> approvedReceipts = purchaseLogRepository
                .findByBatchNumberIgnoreCaseAndApprovalStatusIgnoreCase(batchNumber.trim(), "APPROVED");
        BigDecimal totalCost = BigDecimal.ZERO;
        long totalQty = 0;
        for (PurchaseLogEntity p : approvedReceipts) {
            if (p.getQuantity() > 0 && p.getUnitCost() > 0.0) {
                totalCost = totalCost.add(
                        BigDecimal.valueOf(p.getUnitCost()).multiply(BigDecimal.valueOf(p.getQuantity()))
                );
                totalQty += p.getQuantity();
            }
        }
        if (totalQty <= 0) {
            return null;
        }
        return totalCost.divide(BigDecimal.valueOf(totalQty), 4, RoundingMode.HALF_UP);
    }

    private PurchaseLogEntity buildSeedPurchase(
            String purchaseId,
            String supplierId,
            String supplierName,
            String medicineId,
            String medicineName,
            String batchNumber,
            int quantity,
            double unitCost,
            String expiryDate,
            String ts
    ) {
        PurchaseLogEntity log = new PurchaseLogEntity(
                purchaseId, supplierId, supplierName, medicineId, medicineName, batchNumber, quantity, expiryDate, ts
        );
        log.setUnitCost(unitCost);
        log.setApprovalStatus("APPROVED");
        log.setRecordedBy("pharmacist");
        log.setApprovedBy("admin");
        return log;
    }

    private void backfillSeedBatchPurchaseLogsIfMissing() {
        record SeedCostSpec(String batchNumber, String medicineId, String medicineName,
                            String supplierId, String supplierName, int defaultQty, double unitCost) {
        }
        List<SeedCostSpec> specs = List.of(
                new SeedCostSpec("B2026-A", "M101", "Paracetamol 500mg", "S101", "Apex Pharma Dist", 150, 10.50),
                new SeedCostSpec("B2025-X", "M101", "Paracetamol 500mg", "S101", "Apex Pharma Dist", 50, 10.50),
                new SeedCostSpec("B2026-B", "M102", "Amoxicillin 250mg", "S102", "Med Life Logistics", 200, 31.50),
                new SeedCostSpec("B2024-EXP", "M103", "Cetirizine 10mg", "S102", "Med Life Logistics", 30, 8.40),
                new SeedCostSpec("B2026-M", "M104", "Morphine Sulfate 10mg", "S101", "Apex Pharma Dist", 80, 84.00)
        );
        String ts = LocalDateTime.now().minusDays(2).format(TS_FORMAT);
        for (SeedCostSpec spec : specs) {
            Optional<BatchEntity> batchOpt = batchRepository.findByBatchNumberIgnoreCase(spec.batchNumber());
            if (batchOpt.isEmpty()) {
                continue;
            }
            if (resolveBatchUnitCost(spec.batchNumber()) != null) {
                continue;
            }
            String purId = "PUR-" + (1000 + purchaseLogRepository.count() + 1);
            while (purchaseLogRepository.existsById(purId)) {
                purId = "PUR-" + (1000 + purchaseLogRepository.count() + 2);
            }
            BatchEntity batch = batchOpt.get();
            int qty = Math.max(batch.getQuantity(), spec.defaultQty());
            purchaseLogRepository.save(buildSeedPurchase(
                    purId, spec.supplierId(), spec.supplierName(), spec.medicineId(), spec.medicineName(),
                    batch.getBatchNumber(), qty, spec.unitCost(), batch.getExpiryDate().toString(), ts
            ));
        }
    }

    private BigDecimal resolveLegacyInvoiceBatchCost(String batchNumber) {
        if (batchNumber == null || batchNumber.isBlank()) {
            return null;
        }
        String[] parts = batchNumber.split(",");
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (String part : parts) {
            BigDecimal cost = resolveBatchUnitCost(part.trim());
            if (cost == null) {
                return null;
            }
            sum = sum.add(cost);
            count++;
        }
        if (count == 0) {
            return null;
        }
        return sum.divide(BigDecimal.valueOf(count), 4, RoundingMode.HALF_UP);
    }

    private List<BatchAllocation> allocateBatchAllocations(Medicine medicine, int requestedQty, String preferredBatch) {
        if (preferredBatch != null && !preferredBatch.trim().isEmpty()) {
            BatchEntity targetBatch = batchRepository.findByBatchNumberIgnoreCase(preferredBatch.trim())
                    .orElseThrow(() -> new ResourceNotFoundException("Batch", preferredBatch));

            if (targetBatch.isExpired() || targetBatch.isQuarantined()) {
                throw new ExpiredBatchException(targetBatch.getBatchNumber(), medicine.getId(), targetBatch.getExpiryDate());
            }
            if (targetBatch.getQuantity() < requestedQty) {
                throw new InsufficientStockException(medicine.getId(), requestedQty, targetBatch.getQuantity());
            }
            targetBatch.setQuantity(targetBatch.getQuantity() - requestedQty);
            batchRepository.save(targetBatch);
            return List.of(new BatchAllocation(targetBatch.getBatchNumber(), requestedQty));
        }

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
            throw new InsufficientStockException(medicine.getId(), requestedQty, 0);
        }
        if (totalEligible < requestedQty) {
            throw new InsufficientStockException(medicine.getId(), requestedQty, totalEligible);
        }

        int remaining = requestedQty;
        List<BatchEntity> updated = new ArrayList<>();
        List<BatchAllocation> allocations = new ArrayList<>();
        for (BatchEntity b : eligibleBatches) {
            int take = Math.min(b.getQuantity(), remaining);
            b.setQuantity(b.getQuantity() - take);
            updated.add(b);
            allocations.add(new BatchAllocation(b.getBatchNumber(), take));
            remaining -= take;
            if (remaining == 0) {
                break;
            }
        }
        batchRepository.saveAll(updated);
        return allocations;
    }

    @Transactional
    public Map<String, Object> cancelOrRefundInvoice(String invoiceId, String targetStatus, String reason) {
        InvoiceEntity entity = invoiceRepository.findByInvoiceIdIgnoreCase(invoiceId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));
        if (!"PAID".equalsIgnoreCase(entity.getStatus())
                && !"PARTIALLY_REFUNDED".equalsIgnoreCase(entity.getStatus())) {
            throw new BusinessRuleException("Invoice '" + entity.getInvoiceId() + "' is already " + entity.getStatus() + ".");
        }
        entity.setStatus(targetStatus);
        entity.setRefundedAmount(entity.getTotalAmount());

        if (!entity.getItems().isEmpty()) {
            int totalReturned = 0;
            for (InvoiceItemEntity item : entity.getItems()) {
                int unreturned = item.getNetSoldQuantity();
                if (unreturned > 0) {
                    batchRepository.findByBatchNumberIgnoreCase(item.getBatchNumber()).ifPresent(batch -> {
                        batch.setQuantity(batch.getQuantity() + unreturned);
                        batchRepository.save(batch);
                    });
                    item.setReturnedQuantity(item.getQuantity());
                }
                item.setRefundedSubtotal(item.getNetSubtotal());
                totalReturned += item.getQuantity();
            }
            entity.setReturnedQuantity(totalReturned);
        } else {
            int unreturned = Math.max(0, entity.getQuantity() - entity.getReturnedQuantity());
            if (unreturned > 0 && entity.getBatchNumber() != null && !entity.getBatchNumber().contains(",")) {
                batchRepository.findByBatchNumberIgnoreCase(entity.getBatchNumber()).ifPresent(batch -> {
                    batch.setQuantity(batch.getQuantity() + unreturned);
                    batchRepository.save(batch);
                });
            }
            entity.setReturnedQuantity(entity.getQuantity());
        }

        InvoiceEntity saved = invoiceRepository.save(entity);
        recordAuditAction("INVOICE_" + targetStatus, "INVOICE", saved.getInvoiceId(),
                targetStatus + " invoice (Rs " + saved.getTotalAmount() + ") - "
                        + (reason == null || reason.isBlank() ? "Authorized by Admin" : reason.trim()));
        return toInvoiceDetailMap(saved);
    }

    @Transactional
    public Map<String, Object> partialRefundInvoice(String invoiceId, PartialRefundRequest req) {
        InvoiceEntity entity = invoiceRepository.findByInvoiceIdIgnoreCase(invoiceId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));
        if (!"PAID".equalsIgnoreCase(entity.getStatus())
                && !"PARTIALLY_REFUNDED".equalsIgnoreCase(entity.getStatus())) {
            throw new BusinessRuleException("Invoice '" + entity.getInvoiceId() + "' is already " + entity.getStatus() + ".");
        }
        if (entity.getItems().isEmpty()) {
            throw new BusinessRuleException("Partial item refund is not supported for legacy invoices without item breakdown.");
        }

        BigDecimal totalRefundedGross = BigDecimal.ZERO;
        int returnedQtyDelta = 0;

        for (PartialRefundRequest.ReturnLine line : req.getItems()) {
            InvoiceItemEntity target = findMatchingInvoiceItem(entity, line);
            int availableToReturn = target.getNetSoldQuantity();
            if (line.getReturnQuantity() > availableToReturn) {
                throw new BusinessRuleException(
                        "Cannot return " + line.getReturnQuantity() + " units of '" + target.getMedicineName()
                                + "': only " + availableToReturn + " unit(s) remain unreturned.");
            }

            BigDecimal origQtyBd = BigDecimal.valueOf(target.getQuantity());
            BigDecimal retQtyBd = BigDecimal.valueOf(line.getReturnQuantity());
            BigDecimal refundNet = target.getNetSubtotal()
                    .multiply(retQtyBd)
                    .divide(origQtyBd, 2, RoundingMode.HALF_UP);
            BigDecimal refundGst = target.getGstAmount()
                    .multiply(retQtyBd)
                    .divide(origQtyBd, 2, RoundingMode.HALF_UP);

            BigDecimal remainingSub = target.getNetSubtotal().subtract(target.getRefundedSubtotal());
            if (refundNet.compareTo(remainingSub) > 0) {
                refundNet = remainingSub;
            }

            target.setRefundedSubtotal(target.getRefundedSubtotal().add(refundNet).setScale(2, RoundingMode.HALF_UP));

            if (req.isRestockReturned()) {
                batchRepository.findByBatchNumberIgnoreCase(target.getBatchNumber()).ifPresent(batch -> {
                    batch.setQuantity(batch.getQuantity() + line.getReturnQuantity());
                    batchRepository.save(batch);
                });
                target.setReturnedQuantity(target.getReturnedQuantity() + line.getReturnQuantity());
                returnedQtyDelta += line.getReturnQuantity();
            }

            totalRefundedGross = totalRefundedGross.add(refundNet).add(refundGst);
        }

        entity.setRefundedAmount(
                BigDecimal.valueOf(entity.getRefundedAmount())
                        .add(totalRefundedGross)
                        .setScale(2, RoundingMode.HALF_UP)
                        .doubleValue()
        );
        entity.setReturnedQuantity(entity.getReturnedQuantity() + returnedQtyDelta);

        boolean allReturnedOrRefunded = entity.getItems().stream()
                .allMatch(i -> i.getNetSoldQuantity() == 0
                        || i.getRefundedSubtotal().compareTo(i.getNetSubtotal()) >= 0);
        entity.setStatus(allReturnedOrRefunded ? "REFUNDED" : "PARTIALLY_REFUNDED");

        InvoiceEntity saved = invoiceRepository.save(entity);
        recordAuditAction("INVOICE_PARTIAL_REFUND", "INVOICE", saved.getInvoiceId(),
                "Partial refund Rs " + totalRefundedGross + " (returnedQty=" + returnedQtyDelta
                        + ", restocked=" + req.isRestockReturned() + ") - "
                        + (req.getReason() == null || req.getReason().isBlank() ? "Authorized by Admin" : req.getReason().trim()));
        return toInvoiceDetailMap(saved);
    }

    private InvoiceItemEntity findMatchingInvoiceItem(InvoiceEntity entity, PartialRefundRequest.ReturnLine line) {
        if (line.getItemId() != null) {
            return entity.getItems().stream()
                    .filter(i -> Objects.equals(i.getId(), line.getItemId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("InvoiceItem", String.valueOf(line.getItemId())));
        }
        return entity.getItems().stream()
                .filter(i -> (line.getMedicineId() == null || i.getMedicineId().equalsIgnoreCase(line.getMedicineId().trim()))
                        && (line.getBatchNumber() == null || i.getBatchNumber().equalsIgnoreCase(line.getBatchNumber().trim()))
                        && i.getNetSoldQuantity() > 0)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("InvoiceItem",
                        (line.getMedicineId() != null ? line.getMedicineId() : "") + "/" + (line.getBatchNumber() != null ? line.getBatchNumber() : "")));
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(this::toInvoice)
                .toList();
    }

    public List<Map<String, Object>> getAllInvoiceDetails() {
        return invoiceRepository.findAll().stream()
                .sorted((a, b) -> b.getInvoiceId().compareTo(a.getInvoiceId()))
                .map(this::toInvoiceDetailMap)
                .toList();
    }

    public Page<Map<String, Object>> getInvoiceDetailsPaged(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)));
        return invoiceRepository.findAllByOrderByInvoiceIdDesc(pageable)
                .map(this::toInvoiceDetailMap);
    }

    public Invoice getInvoiceById(String id) {
        InvoiceEntity entity = invoiceRepository.findByInvoiceIdIgnoreCase(id.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
        return toInvoice(entity);
    }

    // -------------------------------------------------------------------------
    // Role Dashboards & Comprehensive Reports
    // -------------------------------------------------------------------------

    public AdminDashboardDTO getAdminDashboard() {
        AdminDashboardDTO dto = new AdminDashboardDTO();
        List<MedicineEntity> allMedicines = medicineRepository.findAll();
        List<BatchEntity> allBatches = batchRepository.findAll();
        List<InvoiceEntity> allInvoices = invoiceRepository.findAll();
        List<PurchaseLogEntity> allPurchases = purchaseLogRepository.findAll();

        dto.setTotalActiveMedicines(allMedicines.stream().filter(MedicineEntity::isActive).count());
        dto.setTotalSuppliers(supplierRepository.findAll().stream().filter(SupplierEntity::isActive).count());

        Map<String, Double> medPrices = new HashMap<>();
        long lowStockCount = 0;
        for (MedicineEntity m : allMedicines) {
            medPrices.put(m.getId().toUpperCase(Locale.ROOT), m.getUnitPrice());
            if (m.isActive() && getSaleableStock(m.getId()) <= m.getReorderLevel()) {
                lowStockCount++;
            }
        }
        dto.setLowStockMedicineCount(lowStockCount);

        long availableUnits = 0;
        double valuation = 0.0;
        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        long expiringCount = 0;

        for (BatchEntity b : allBatches) {
            if (!b.isQuarantined() && !b.isExpired()
                    && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition())) {
                availableUnits += b.getQuantity();
                valuation += b.getQuantity() * medPrices.getOrDefault(b.getMedicineId().toUpperCase(Locale.ROOT), 0.0);
                if (!b.getExpiryDate().isAfter(in30Days)) {
                    expiringCount++;
                }
            }
        }
        dto.setTotalAvailableStock(availableUnits);
        dto.setStockValuation(round2(valuation));
        dto.setStockUnitMeasure("Units (Tablets / Bottles)");
        dto.setMedicinesExpiringWithin30Days(expiringCount);

        long pendingPurchases = allPurchases.stream()
                .filter(p -> "PENDING_APPROVAL".equalsIgnoreCase(p.getApprovalStatus()))
                .count();
        long pendingAdjustments = stockAdjustmentRepository.findAll().stream()
                .filter(a -> "PENDING".equalsIgnoreCase(a.getStatus()))
                .count();
        dto.setPendingApprovalsCount(pendingPurchases + pendingAdjustments);

        String todayPrefix = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        List<InvoiceEntity> todayInvoices = allInvoices.stream()
                .filter(inv -> "PAID".equalsIgnoreCase(inv.getStatus()))
                .filter(inv -> inv.getTimestamp() != null && inv.getTimestamp().startsWith(todayPrefix))
                .toList();

        dto.setTodaySalesTotal(round2(todayInvoices.stream().mapToDouble(InvoiceEntity::getTotalAmount).sum()));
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
        dto.setQuickActions(List.of("Manage Medicines", "Manage Suppliers", "Manage Staff", "View Reports & Audit"));
        return dto;
    }

    public PharmacistDashboardDTO getPharmacistDashboard(int lowStockThreshold) {
        PharmacistDashboardDTO dto = new PharmacistDashboardDTO();
        List<MedicineEntity> allMedicines = medicineRepository.findAll();
        List<BatchEntity> allBatches = batchRepository.findAll();
        List<PurchaseLogEntity> allPurchases = purchaseLogRepository.findAll();

        dto.setTotalCatalogMedicines(allMedicines.stream().filter(MedicineEntity::isActive).count());
        dto.setLowStockThreshold(lowStockThreshold);

        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);

        List<Map<String, Object>> lowStockList = new ArrayList<>();
        List<Map<String, Object>> reorderSuggestions = new ArrayList<>();
        List<Map<String, Object>> catalogSnapshot = new ArrayList<>();
        Map<String, String> activeMedNames = new HashMap<>();
        for (MedicineEntity m : allMedicines) {
            if (!m.isActive()) continue;
            activeMedNames.put(m.getId().toUpperCase(Locale.ROOT), m.getName());
            int saleableStock = getSaleableStock(m.getId());
            int effectiveReorder = Math.max(lowStockThreshold, m.getReorderLevel());
            String stockStatus = saleableStock == 0
                    ? "OUT_OF_STOCK"
                    : saleableStock <= lowStockThreshold
                        ? "LOW_STOCK"
                        : "IN_STOCK";
            int suggestedQty = Math.max(50, effectiveReorder * 2 - saleableStock);

            Map<String, Object> snap = new LinkedHashMap<>();
            snap.put("medicineId", m.getId());
            snap.put("medicineName", m.getName());
            snap.put("category", m.getCategory());
            snap.put("unitPrice", m.getUnitPrice());
            snap.put("saleableStock", saleableStock);
            snap.put("reorderLevel", effectiveReorder);
            snap.put("suggestedOrderQty", suggestedQty);
            snap.put("status", stockStatus);
            catalogSnapshot.add(snap);

            if (saleableStock <= lowStockThreshold) {
                Map<String, Object> item = new HashMap<>();
                item.put("medicineId", m.getId());
                item.put("medicineName", m.getName());
                item.put("category", m.getCategory());
                item.put("unitPrice", m.getUnitPrice());
                item.put("saleableStock", saleableStock);
                item.put("status", stockStatus);
                lowStockList.add(item);

                Map<String, Object> suggestion = new LinkedHashMap<>();
                suggestion.put("medicineId", m.getId());
                suggestion.put("medicineName", m.getName());
                suggestion.put("currentStock", saleableStock);
                suggestion.put("targetThreshold", effectiveReorder);
                suggestion.put("suggestedOrderQty", suggestedQty);
                reorderSuggestions.add(suggestion);
            }
        }
        catalogSnapshot.sort(Comparator.comparingInt(m -> ((Number) m.get("saleableStock")).intValue()));
        dto.setLowStockMedicines(lowStockList);
        dto.setReorderSuggestions(reorderSuggestions);
        dto.setCatalogStockSnapshot(catalogSnapshot);

        List<Batch> expiringBatches = allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired() && !b.getExpiryDate().isAfter(in30Days) && b.getQuantity() > 0)
                .sorted(Comparator.comparing(BatchEntity::getExpiryDate))
                .map(this::toBatch)
                .toList();
        dto.setBatchesExpiringWithin30Days(expiringBatches);

        List<Batch> expiredBatches = allBatches.stream()
                .filter(b -> b.isExpired() && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition()))
                .map(this::toBatch)
                .toList();
        dto.setExpiredBatchesRequiringAttention(expiredBatches);

        dto.setQuarantinedBatches(allBatches.stream()
                .filter(b -> b.isQuarantined() && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition()))
                .map(this::toBatch)
                .toList());

        dto.setTotalSaleableStock(allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired()
                        && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition()))
                .mapToLong(BatchEntity::getQuantity)
                .sum());
        dto.setTotalQuarantinedExpiredStock(allBatches.stream()
                .filter(b -> (b.isExpired() || b.isQuarantined())
                        && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition()))
                .mapToLong(BatchEntity::getQuantity)
                .sum());
        dto.setRecentPurchases(allPurchases.stream()
                .sorted((a, b) -> b.getPurchaseId().compareTo(a.getPurchaseId()))
                .limit(5)
                .map(this::toPurchaseMap)
                .toList());
        dto.setActiveFefoBatches(allBatches.stream()
                .filter(b -> !b.isQuarantined() && !b.isExpired()
                        && !"MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition())
                        && b.getQuantity() > 0)
                .sorted(Comparator.comparing(BatchEntity::getExpiryDate))
                .limit(10)
                .map(b -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("batchNumber", b.getBatchNumber());
                    row.put("medicineId", b.getMedicineId());
                    row.put("medicineName", activeMedNames.getOrDefault(b.getMedicineId().toUpperCase(Locale.ROOT), b.getMedicineId()));
                    row.put("expiryDate", b.getExpiryDate().toString());
                    row.put("quantity", b.getQuantity());
                    row.put("daysToExpiry", java.time.temporal.ChronoUnit.DAYS.between(today, b.getExpiryDate()));
                    return row;
                })
                .toList());
        List<Map<String, Object>> allOrderMaps = purchaseOrderRepository.findAll().stream()
                .sorted((a, b) -> b.getOrderId().compareTo(a.getOrderId()))
                .map(this::toPurchaseOrderMap)
                .toList();
        dto.setWaitingPurchaseOrders(allOrderMaps.stream()
                .filter(po -> !"RECEIVED".equalsIgnoreCase(String.valueOf(po.get("status"))))
                .toList());
        dto.setRecentPurchaseOrders(allOrderMaps.stream().limit(6).toList());
        dto.setPendingPurchaseRequestsCount(purchaseRequestRepository.findAll().stream()
                .filter(r -> "PENDING_ORDER".equalsIgnoreCase(r.getStatus()))
                .count());
        dto.setQuickActions(List.of("Request Medicine to Admin", "Verify Purchase Orders", "Manage Expiry & Quarantine"));
        return dto;
    }

    public CashierDashboardDTO getCashierDashboard() {
        CashierDashboardDTO dto = new CashierDashboardDTO();
        LocalDate today = LocalDate.now();
        String todayPrefix = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        List<InvoiceEntity> allInvoices = invoiceRepository.findAll();

        List<InvoiceEntity> todayInvoices = allInvoices.stream()
                .filter(inv -> "PAID".equalsIgnoreCase(inv.getStatus()))
                .filter(inv -> inv.getTimestamp() != null && inv.getTimestamp().startsWith(todayPrefix))
                .toList();

        dto.setTodaySalesTotal(round2(todayInvoices.stream().mapToDouble(InvoiceEntity::getTotalAmount).sum()));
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
        return getSalesAndInventoryReport(null, null, null, null);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getSalesAndInventoryReport(
            String startDate,
            String endDate,
            String categoryFilter,
            String medicineIdFilter
    ) {
        List<MedicineEntity> allMedicines = medicineRepository.findAll();
        List<BatchEntity> allBatches = batchRepository.findAll();
        List<InvoiceEntity> allInvoices = invoiceRepository.findAll();
        List<PurchaseLogEntity> allPurchases = purchaseLogRepository.findAll();

        Map<String, String> categoryByMedId = new HashMap<>();
        Map<String, String> nameByMedId = new HashMap<>();
        Map<String, Double> priceByMedId = new HashMap<>();
        for (MedicineEntity m : allMedicines) {
            String key = m.getId().toUpperCase(Locale.ROOT);
            categoryByMedId.put(key, m.getCategory());
            nameByMedId.put(key, m.getName());
            priceByMedId.put(key, m.getUnitPrice());
        }

        Map<String, Integer> categoryStock = new TreeMap<>();
        Map<String, Double> categoryValuation = new TreeMap<>();
        for (MedicineEntity m : allMedicines) {
            categoryStock.putIfAbsent(m.getCategory(), 0);
            categoryValuation.putIfAbsent(m.getCategory(), 0.0);
        }
        double stockValuation = 0.0;
        long saleableUnits = 0;
        long expiredUnits = 0;
        long quarantinedUnits = 0;
        long returnedUnits = 0;
        for (BatchEntity b : allBatches) {
            boolean movedToReturn = "MOVED_TO_RETURN".equalsIgnoreCase(b.getExpiryDisposition());
            if (movedToReturn) {
                returnedUnits += (b.getReturnedQuantity() != null ? b.getReturnedQuantity() : 0);
            } else if (!b.isQuarantined() && !b.isExpired() && b.getQuantity() > 0) {
                String key = b.getMedicineId().toUpperCase(Locale.ROOT);
                String cat = categoryByMedId.getOrDefault(key, "Uncategorized");
                double lineValue = round2(b.getQuantity() * priceByMedId.getOrDefault(key, 0.0));
                categoryStock.merge(cat, b.getQuantity(), Integer::sum);
                categoryValuation.merge(cat, lineValue, (a, c) -> round2(a + c));
                saleableUnits += b.getQuantity();
                stockValuation = round2(stockValuation + lineValue);
            } else if (b.isQuarantined()) {
                quarantinedUnits += b.getQuantity();
            } else if (b.isExpired()) {
                expiredUnits += b.getQuantity();
            }
        }

        String normStart = (startDate != null && !startDate.isBlank()) ? startDate.trim() : null;
        String normEnd = (endDate != null && !endDate.isBlank()) ? endDate.trim() : null;
        String normCat = (categoryFilter != null && !categoryFilter.isBlank() && !"ALL".equalsIgnoreCase(categoryFilter.trim()))
                ? categoryFilter.trim() : null;
        String normMed = (medicineIdFilter != null && !medicineIdFilter.isBlank() && !"ALL".equalsIgnoreCase(medicineIdFilter.trim()))
                ? medicineIdFilter.trim() : null;

        List<InvoiceEntity> dateFilteredInvoices = allInvoices.stream()
                .filter(inv -> {
                    String invDate = extractDatePart(inv.getTimestamp());
                    if (normStart != null && (invDate == null || invDate.compareTo(normStart) < 0)) {
                        return false;
                    }
                    if (normEnd != null && (invDate == null || invDate.compareTo(normEnd) > 0)) {
                        return false;
                    }
                    return true;
                })
                .toList();

        List<InvoiceEntity> settledInvoices = dateFilteredInvoices.stream()
                .filter(inv -> "PAID".equalsIgnoreCase(inv.getStatus())
                        || "PARTIALLY_REFUNDED".equalsIgnoreCase(inv.getStatus()))
                .toList();
        List<InvoiceEntity> voidedInvoices = dateFilteredInvoices.stream()
                .filter(inv -> "CANCELLED".equalsIgnoreCase(inv.getStatus())
                        || "REFUNDED".equalsIgnoreCase(inv.getStatus()))
                .toList();

        BigDecimal totalNetSalesBd = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalCogsBd = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalGstBd = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalGrossRevenueBd = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        long missingCostRecordsCount = 0;

        Map<String, ProfitAccumulator> byMedicine = new TreeMap<>();
        Map<String, ProfitAccumulator> byCategory = new TreeMap<>();
        Map<String, ProfitAccumulator> byDay = new TreeMap<>();
        Map<String, ProfitAccumulator> byMonth = new TreeMap<>();

        Map<String, Double> paymentBreakdown = new LinkedHashMap<>();

        for (InvoiceEntity inv : settledInvoices) {
            String invDate = extractDatePart(inv.getTimestamp());
            String invMonth = (invDate != null && invDate.length() >= 7) ? invDate.substring(0, 7) : "Unknown";
            String dayKey = invDate != null ? invDate : "Unknown";

            if (!inv.getItems().isEmpty()) {
                BigDecimal invIncludedGross = BigDecimal.ZERO;
                for (InvoiceItemEntity item : inv.getItems()) {
                    if (normCat != null && !normCat.equalsIgnoreCase(item.getCategory())) {
                        continue;
                    }
                    if (normMed != null && !normMed.equalsIgnoreCase(item.getMedicineId())) {
                        continue;
                    }
                    int netQty = item.getNetSoldQuantity();
                    BigDecimal netRev = item.getNetSubtotal()
                            .subtract(item.getRefundedSubtotal())
                            .max(BigDecimal.ZERO)
                            .setScale(2, RoundingMode.HALF_UP);

                    BigDecimal netGst;
                    if (item.getNetSubtotal().compareTo(BigDecimal.ZERO) > 0) {
                        netGst = item.getGstAmount()
                                .multiply(netRev)
                                .divide(item.getNetSubtotal(), 2, RoundingMode.HALF_UP);
                    } else {
                        netGst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                    }

                    BigDecimal itemCogs;
                    boolean costMissing = item.isCostMissing();
                    if (costMissing) {
                        missingCostRecordsCount++;
                        itemCogs = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                    } else {
                        itemCogs = item.getUnitCostAtSale()
                                .multiply(BigDecimal.valueOf(netQty))
                                .setScale(2, RoundingMode.HALF_UP);
                    }

                    totalNetSalesBd = totalNetSalesBd.add(netRev);
                    totalCogsBd = totalCogsBd.add(itemCogs);
                    totalGstBd = totalGstBd.add(netGst);
                    invIncludedGross = invIncludedGross.add(netRev).add(netGst);

                    String medKey = item.getMedicineId().toUpperCase(Locale.ROOT);
                    byMedicine.computeIfAbsent(medKey,
                                    k -> new ProfitAccumulator(item.getMedicineId(), item.getMedicineName(), item.getCategory()))
                            .add(netQty, netRev, itemCogs, costMissing);
                    byCategory.computeIfAbsent(item.getCategory(),
                                    k -> new ProfitAccumulator(null, item.getCategory(), item.getCategory()))
                            .add(netQty, netRev, itemCogs, costMissing);
                    byDay.computeIfAbsent(dayKey, k -> new ProfitAccumulator(null, dayKey, null))
                            .add(netQty, netRev, itemCogs, costMissing);
                    byMonth.computeIfAbsent(invMonth, k -> new ProfitAccumulator(null, invMonth, null))
                            .add(netQty, netRev, itemCogs, costMissing);
                }
                if (invIncludedGross.compareTo(BigDecimal.ZERO) > 0) {
                    totalGrossRevenueBd = totalGrossRevenueBd.add(invIncludedGross);
                    String method = inv.getPaymentMethod() != null ? inv.getPaymentMethod() : "CASH";
                    paymentBreakdown.merge(method, invIncludedGross.setScale(2, RoundingMode.HALF_UP).doubleValue(),
                            (a, b) -> round2(a + b));
                }
            } else {
                String medId = inv.getMedicineId() != null ? inv.getMedicineId() : "UNKNOWN";
                String medKey = medId.toUpperCase(Locale.ROOT);
                String cat = categoryByMedId.getOrDefault(medKey, "Uncategorized");
                String medName = nameByMedId.getOrDefault(medKey, inv.getMedicineName());
                if (normCat != null && !normCat.equalsIgnoreCase(cat)) {
                    continue;
                }
                if (normMed != null && !normMed.equalsIgnoreCase(medId)) {
                    continue;
                }

                int netQty = Math.max(0, inv.getQuantity() - inv.getReturnedQuantity());
                BigDecimal netRev = BigDecimal.valueOf(inv.getSubtotalAmount())
                        .subtract(BigDecimal.valueOf(inv.getRefundedAmount()))
                        .max(BigDecimal.ZERO)
                        .setScale(2, RoundingMode.HALF_UP);
                BigDecimal netGst = BigDecimal.valueOf(inv.getGstAmount()).setScale(2, RoundingMode.HALF_UP);

                BigDecimal unitCost = resolveLegacyInvoiceBatchCost(inv.getBatchNumber());
                boolean costMissing = (unitCost == null);
                BigDecimal itemCogs;
                if (costMissing) {
                    missingCostRecordsCount++;
                    itemCogs = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                } else {
                    itemCogs = unitCost.multiply(BigDecimal.valueOf(netQty)).setScale(2, RoundingMode.HALF_UP);
                }

                totalNetSalesBd = totalNetSalesBd.add(netRev);
                totalCogsBd = totalCogsBd.add(itemCogs);
                totalGstBd = totalGstBd.add(netGst);
                BigDecimal grossLine = netRev.add(netGst);
                totalGrossRevenueBd = totalGrossRevenueBd.add(grossLine);

                String method = inv.getPaymentMethod() != null ? inv.getPaymentMethod() : "CASH";
                paymentBreakdown.merge(method, grossLine.setScale(2, RoundingMode.HALF_UP).doubleValue(),
                        (a, b) -> round2(a + b));

                byMedicine.computeIfAbsent(medKey, k -> new ProfitAccumulator(medId, medName, cat))
                        .add(netQty, netRev, itemCogs, costMissing);
                byCategory.computeIfAbsent(cat, k -> new ProfitAccumulator(null, cat, cat))
                        .add(netQty, netRev, itemCogs, costMissing);
                byDay.computeIfAbsent(dayKey, k -> new ProfitAccumulator(null, dayKey, null))
                        .add(netQty, netRev, itemCogs, costMissing);
                byMonth.computeIfAbsent(invMonth, k -> new ProfitAccumulator(null, invMonth, null))
                        .add(netQty, netRev, itemCogs, costMissing);
            }
        }

        BigDecimal grossProfitBd = totalNetSalesBd.subtract(totalCogsBd).setScale(2, RoundingMode.HALF_UP);
        BigDecimal grossMarginPctBd = computeMarginPercentage(grossProfitBd, totalNetSalesBd);

        double cancelledOrRefundedTotal = round2(voidedInvoices.stream()
                .mapToDouble(InvoiceEntity::getTotalAmount).sum()
                + settledInvoices.stream()
                .filter(inv -> "PARTIALLY_REFUNDED".equalsIgnoreCase(inv.getStatus()))
                .mapToDouble(InvoiceEntity::getRefundedAmount).sum());

        List<PurchaseLogEntity> approvedPurchases = allPurchases.stream()
                .filter(p -> "APPROVED".equalsIgnoreCase(p.getApprovalStatus()))
                .toList();
        long pendingPurchasesCount = allPurchases.stream()
                .filter(p -> "PENDING_APPROVAL".equalsIgnoreCase(p.getApprovalStatus()))
                .count();
        long rejectedPurchasesCount = allPurchases.stream()
                .filter(p -> "REJECTED".equalsIgnoreCase(p.getApprovalStatus()))
                .count();
        BigDecimal totalPurchaseSpendBd = approvedPurchases.stream()
                .map(p -> BigDecimal.valueOf(p.getUnitCost())
                        .multiply(BigDecimal.valueOf(p.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<Map<String, Object>> medicineProfitList = byMedicine.values().stream()
                .sorted(Comparator.comparing(ProfitAccumulator::getGrossProfit).reversed())
                .map(ProfitAccumulator::toMedicineMap)
                .toList();
        List<Map<String, Object>> categoryProfitList = byCategory.values().stream()
                .sorted(Comparator.comparing(ProfitAccumulator::getGrossProfit).reversed())
                .map(ProfitAccumulator::toCategoryMap)
                .toList();
        List<Map<String, Object>> dailyProfitList = byDay.values().stream()
                .map(a -> a.toPeriodMap("date"))
                .toList();
        List<Map<String, Object>> monthlyProfitList = byMonth.values().stream()
                .map(a -> a.toPeriodMap("month"))
                .toList();

        Map<String, Object> report = new LinkedHashMap<>();
        // Required Gross Profit & COGS fields (BigDecimal)
        report.put("totalNetSales", totalNetSalesBd.setScale(2, RoundingMode.HALF_UP));
        report.put("totalCOGS", totalCogsBd.setScale(2, RoundingMode.HALF_UP));
        report.put("grossProfit", grossProfitBd);
        report.put("grossMarginPercentage", grossMarginPctBd);
        report.put("totalGstCollected", totalGstBd.setScale(2, RoundingMode.HALF_UP));
        report.put("totalPurchaseSpend", totalPurchaseSpendBd);
        report.put("stockValuation", BigDecimal.valueOf(stockValuation).setScale(2, RoundingMode.HALF_UP));
        report.put("categoryProfit", categoryProfitList);
        report.put("medicineProfit", medicineProfitList);
        report.put("dailyProfit", dailyProfitList);
        report.put("monthlyProfit", monthlyProfitList);
        report.put("missingCostRecordsCount", missingCostRecordsCount);

        // Existing backward-compatible fields
        report.put("totalRevenue", totalGrossRevenueBd.setScale(2, RoundingMode.HALF_UP).doubleValue());
        report.put("totalSubtotalRevenue", totalNetSalesBd.setScale(2, RoundingMode.HALF_UP).doubleValue());
        report.put("cancelledOrRefundedTotal", cancelledOrRefundedTotal);
        report.put("totalInvoices", dateFilteredInvoices.size());
        report.put("paidInvoicesCount", settledInvoices.size());
        report.put("cancelledOrRefundedCount", voidedInvoices.size());
        report.put("totalPurchases", allPurchases.size());
        report.put("approvedPurchasesCount", approvedPurchases.size());
        report.put("pendingPurchasesCount", pendingPurchasesCount);
        report.put("rejectedPurchasesCount", rejectedPurchasesCount);
        report.put("totalMedicines", allMedicines.stream().filter(MedicineEntity::isActive).count());
        report.put("totalSuppliers", supplierRepository.findAll().stream().filter(SupplierEntity::isActive).count());
        report.put("saleableUnits", saleableUnits);
        report.put("expiredUnits", expiredUnits);
        report.put("quarantinedUnits", quarantinedUnits);
        report.put("returnedUnits", returnedUnits);
        report.put("totalAuditLogs", auditLogRepository.count());
        report.put("categoryStock", categoryStock);
        report.put("categoryValuation", categoryValuation);
        report.put("paymentMethodBreakdown", paymentBreakdown);
        report.put("availableCategories", allMedicines.stream().map(MedicineEntity::getCategory).distinct().sorted().toList());
        report.put("availableMedicines", allMedicines.stream().filter(MedicineEntity::isActive)
                .map(m -> Map.<String, Object>of("id", m.getId(), "name", m.getName(), "category", m.getCategory()))
                .toList());
        report.put("recentInvoices", dateFilteredInvoices.stream()
                .sorted((a, b) -> b.getInvoiceId().compareTo(a.getInvoiceId()))
                .map(this::toInvoiceDetailMap)
                .toList());
        report.put("recentPurchases", allPurchases.stream()
                .sorted((a, b) -> b.getPurchaseId().compareTo(a.getPurchaseId()))
                .map(this::toPurchaseMap)
                .toList());
        return report;
    }

    private String extractDatePart(String timestamp) {
        if (timestamp == null || timestamp.length() < 10) {
            return null;
        }
        return timestamp.substring(0, 10);
    }

    private static BigDecimal computeMarginPercentage(BigDecimal grossProfit, BigDecimal netSales) {
        if (netSales == null || netSales.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return grossProfit.multiply(BigDecimal.valueOf(100))
                .divide(netSales, 2, RoundingMode.HALF_UP);
    }

    private static class ProfitAccumulator {
        private final String id;
        private final String label;
        private final String category;
        private int soldQuantity = 0;
        private BigDecimal netSales = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        private BigDecimal cogs = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        private long missingCostCount = 0;

        ProfitAccumulator(String id, String label, String category) {
            this.id = id;
            this.label = label;
            this.category = category;
        }

        void add(int qty, BigDecimal rev, BigDecimal itemCogs, boolean costMissing) {
            this.soldQuantity += qty;
            this.netSales = this.netSales.add(rev).setScale(2, RoundingMode.HALF_UP);
            this.cogs = this.cogs.add(itemCogs).setScale(2, RoundingMode.HALF_UP);
            if (costMissing) {
                this.missingCostCount++;
            }
        }

        BigDecimal getGrossProfit() {
            return netSales.subtract(cogs).setScale(2, RoundingMode.HALF_UP);
        }

        Map<String, Object> toMedicineMap() {
            BigDecimal gp = getGrossProfit();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("medicineId", id);
            m.put("medicineName", label);
            m.put("category", category);
            m.put("soldQuantity", soldQuantity);
            m.put("netSales", netSales);
            m.put("cogs", cogs);
            m.put("grossProfit", gp);
            m.put("grossMarginPercentage", computeMarginPercentage(gp, netSales));
            m.put("missingCostCount", missingCostCount);
            m.put("costMissing", missingCostCount > 0);
            return m;
        }

        Map<String, Object> toCategoryMap() {
            BigDecimal gp = getGrossProfit();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("category", label);
            m.put("soldQuantity", soldQuantity);
            m.put("netSales", netSales);
            m.put("cogs", cogs);
            m.put("grossProfit", gp);
            m.put("grossMarginPercentage", computeMarginPercentage(gp, netSales));
            m.put("missingCostCount", missingCostCount);
            return m;
        }

        Map<String, Object> toPeriodMap(String periodKey) {
            BigDecimal gp = getGrossProfit();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put(periodKey, label);
            m.put("soldQuantity", soldQuantity);
            m.put("netSales", netSales);
            m.put("cogs", cogs);
            m.put("grossProfit", gp);
            m.put("grossMarginPercentage", computeMarginPercentage(gp, netSales));
            m.put("missingCostCount", missingCostCount);
            return m;
        }
    }

    // -------------------------------------------------------------------------
    // Helpers & Mappers
    // -------------------------------------------------------------------------

    private Set<String> permissionsForRole(String role) {
        return switch (role.toUpperCase(Locale.ROOT)) {
            case "ADMIN" -> Set.of(
                    "MEDICINE_MANAGE", "SUPPLIER_MANAGE", "STAFF_MANAGE",
                    "REPORTS_VIEW", "AUDIT_VIEW", "BILLING_ACCESS", "INVOICE_CANCEL_REFUND"
            );
            case "PHARMACIST" -> Set.of(
                    "MEDICINE_VIEW", "MEDICINE_ADD_EDIT", "SUPPLIER_VIEW",
                    "PURCHASE_RECORD", "INVENTORY_VIEW", "EXPIRY_MANAGE", "BILLING_ACCESS"
            );
            default -> Set.of("MEDICINE_SEARCH", "BILLING_ACCESS", "INVOICE_VIEW");
        };
    }

    private String normalizeRole(String role) {
        String r = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_ROLES.contains(r)) {
            throw new BusinessRuleException("Invalid role '" + role + "'. Allowed roles: ADMIN, PHARMACIST, CASHIER.");
        }
        return r;
    }

    private String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated() && auth.getName() != null) ? auth.getName() : "system";
    }

    private String currentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return "SYSTEM";
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            String name = authority.getAuthority();
            if (name != null && name.startsWith("ROLE_")) {
                return name.substring(5);
            }
        }
        return "SYSTEM";
    }

    private void recordAuditAction(String action, String targetType, String targetId, String details) {
        recordAudit(currentUsername(), currentRole(), action, targetType, targetId, details);
    }

    private void recordAudit(String username, String role, String action, String targetType, String targetId, String details) {
        String ts = LocalDateTime.now().format(TS_FORMAT);
        auditLogRepository.save(new AuditLogEntity(username, role, action, targetType, targetId, details, ts));
    }

    private double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private UserAccount toUserAccount(UserAccountEntity entity) {
        return new UserAccount(
                entity.getUsername(),
                entity.getPasswordHash(),
                entity.getRole(),
                entity.getFullName(),
                entity.getPermissions(),
                entity.isActive()
        );
    }

    private Map<String, Object> toStaffMap(UserAccountEntity entity) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("username", entity.getUsername());
        map.put("fullName", entity.getFullName());
        map.put("role", entity.getRole());
        map.put("active", entity.isActive());
        map.put("permissions", entity.getPermissions());
        map.put("createdAt", entity.getCreatedAt());
        return map;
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

    private Map<String, Object> toMedicineDetailMap(MedicineEntity entity) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", entity.getId());
        map.put("name", entity.getName());
        map.put("category", entity.getCategory());
        map.put("unitPrice", entity.getUnitPrice());
        map.put("requiresPrescription", entity.isRequiresPrescription());
        map.put("active", entity.isActive());
        map.put("gstPercent", entity.getGstPercent());
        map.put("profitPercentage", entity.getProfitPercentage());
        map.put("latestPurchaseCost", resolveLatestMedicineUnitCost(entity.getId()));
        map.put("reorderLevel", entity.getReorderLevel());
        map.put("saleableStock", getSaleableStock(entity.getId()));
        return map;
    }

    private Supplier toSupplier(SupplierEntity entity) {
        return new Supplier(entity.getId(), entity.getName(), entity.getContactPerson(), entity.getPhone());
    }

    private Map<String, Object> toSupplierDetailMap(SupplierEntity entity) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", entity.getId());
        map.put("name", entity.getName());
        map.put("contactPerson", entity.getContactPerson());
        map.put("phone", entity.getPhone());
        map.put("active", entity.isActive());
        return map;
    }

    private Batch toBatch(BatchEntity entity) {
        return new Batch(entity.getBatchNumber(), entity.getMedicineId(), entity.getExpiryDate(), entity.getQuantity());
    }

    private Map<String, Object> toBatchDetailMap(BatchEntity entity, String medicineName) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("batchNumber", entity.getBatchNumber());
        map.put("medicineId", entity.getMedicineId());
        map.put("medicineName", medicineName);
        map.put("expiryDate", entity.getExpiryDate().toString());
        map.put("quantity", entity.getQuantity());
        map.put("quarantined", entity.isQuarantined());
        map.put("expired", entity.isExpired());
        map.put("expiryDisposition", entity.getExpiryDisposition());
        map.put("declaredExpiredBy", entity.getDeclaredExpiredBy());
        map.put("declaredExpiredAt", entity.getDeclaredExpiredAt());
        map.put("returnedBy", entity.getReturnedBy());
        map.put("returnedAt", entity.getReturnedAt());
        map.put("returnedQuantity", entity.getReturnedQuantity());
        return map;
    }

    private Invoice toInvoice(InvoiceEntity entity) {
        return new Invoice(entity.getInvoiceId(), entity.getMedicineName(), entity.getQuantity(), entity.getTotalAmount());
    }

    private Map<String, Object> toInvoiceDetailMap(InvoiceEntity entity) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("invoiceId", entity.getInvoiceId());
        map.put("medicineId", entity.getMedicineId());
        map.put("medicineName", entity.getMedicineName());
        map.put("batchNumber", entity.getBatchNumber());
        map.put("quantity", entity.getQuantity());
        map.put("subtotalAmount", entity.getSubtotalAmount());
        map.put("gstAmount", entity.getGstAmount());
        map.put("totalAmount", entity.getTotalAmount());
        map.put("paymentMethod", entity.getPaymentMethod());
        map.put("status", entity.getStatus());
        map.put("prescriptionReference", entity.getPrescriptionReference());
        map.put("billedBy", entity.getBilledBy());
        map.put("itemsSummary", entity.getItemsSummary());
        map.put("refundedAmount", entity.getRefundedAmount());
        map.put("returnedQuantity", entity.getReturnedQuantity());
        map.put("timestamp", entity.getTimestamp());
        return map;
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
        map.put("unitCost", entity.getUnitCost());
        map.put("profitPercentage", entity.getProfitPercentage());
        map.put("totalCost", round2(entity.getQuantity() * entity.getUnitCost()));
        map.put("expiryDate", entity.getExpiryDate());
        map.put("approvalStatus", entity.getApprovalStatus());
        map.put("recordedBy", entity.getRecordedBy());
        map.put("approvedBy", entity.getApprovedBy());
        map.put("timestamp", entity.getTimestamp());
        return map;
    }

    private Map<String, Object> toPurchaseRequestMap(PurchaseRequestEntity req) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("requestId", req.getRequestId());
        map.put("medicineId", req.getMedicineId());
        map.put("medicineName", req.getMedicineName());
        map.put("requestedQuantity", req.getRequestedQuantity());
        map.put("reason", req.getReason());
        map.put("requestedBy", req.getRequestedBy());
        map.put("status", req.getStatus());
        map.put("orderId", req.getOrderId());
        map.put("reviewedBy", req.getReviewedBy());
        map.put("createdAt", req.getCreatedAt());
        map.put("reviewedAt", req.getReviewedAt());
        return map;
    }

    private Map<String, Object> toPurchaseOrderMap(PurchaseOrderEntity order) {
        Map<String, Object> map = new LinkedHashMap<>();
        long receivedCount = order.getItems().stream().filter(PurchaseOrderItemEntity::isReceived).count();
        map.put("orderId", order.getOrderId());
        map.put("supplierId", order.getSupplierId());
        map.put("supplierName", order.getSupplierName());
        map.put("orderedBy", order.getOrderedBy());
        map.put("status", order.getStatus());
        map.put("createdAt", order.getCreatedAt());
        map.put("completedAt", order.getCompletedAt());
        map.put("totalItems", order.getItems().size());
        map.put("receivedCount", (int) receivedCount);
        map.put("allItemsChecked", !order.getItems().isEmpty() && receivedCount == order.getItems().size());
        map.put("items", order.getItems().stream().map(item -> {
            Map<String, Object> itemMap = new LinkedHashMap<>();
            itemMap.put("itemId", item.getId());
            itemMap.put("medicineId", item.getMedicineId());
            itemMap.put("medicineName", item.getMedicineName());
            itemMap.put("orderedQuantity", item.getOrderedQuantity());
            itemMap.put("expectedUnitCost", item.getExpectedUnitCost());
            itemMap.put("profitPercentage", item.getProfitPercentage());
            itemMap.put("received", item.isReceived());
            itemMap.put("batchNumber", item.getBatchNumber());
            itemMap.put("expiryDate", item.getExpiryDate());
            itemMap.put("receivedBy", item.getReceivedBy());
            itemMap.put("receivedAt", item.getReceivedAt());
            return itemMap;
        }).toList());
        return map;
    }

    private Map<String, Object> toAdjustmentMap(StockAdjustmentEntity entity) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("adjustmentId", entity.getAdjustmentId());
        map.put("batchNumber", entity.getBatchNumber());
        map.put("medicineId", entity.getMedicineId());
        map.put("adjustmentType", entity.getAdjustmentType());
        map.put("quantityDelta", entity.getQuantityDelta());
        map.put("reason", entity.getReason());
        map.put("requestedBy", entity.getRequestedBy());
        map.put("status", entity.getStatus());
        map.put("approvedBy", entity.getApprovedBy());
        map.put("createdAt", entity.getCreatedAt());
        map.put("reviewedAt", entity.getReviewedAt());
        return map;
    }

    private Map<String, Object> toAuditMap(AuditLogEntity entity) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", entity.getId());
        map.put("username", entity.getUsername());
        map.put("role", entity.getRole());
        map.put("action", entity.getAction());
        map.put("targetType", entity.getTargetType());
        map.put("targetId", entity.getTargetId());
        map.put("details", entity.getDetails());
        map.put("timestamp", entity.getTimestamp());
        return map;
    }
}
