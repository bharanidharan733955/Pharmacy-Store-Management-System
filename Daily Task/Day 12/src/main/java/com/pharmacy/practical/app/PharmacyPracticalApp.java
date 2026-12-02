package com.pharmacy.practical.app;

import com.pharmacy.practical.exception.EntityNotFoundException;
import com.pharmacy.practical.exception.ExpiredBatchException;
import com.pharmacy.practical.exception.InsufficientStockException;
import com.pharmacy.practical.exception.InvalidPrescriptionException;
import com.pharmacy.practical.exception.PharmacyBusinessException;
import com.pharmacy.practical.model.AuditRecord;
import com.pharmacy.practical.model.Batch;
import com.pharmacy.practical.model.CartItem;
import com.pharmacy.practical.model.Invoice;
import com.pharmacy.practical.model.Medicine;
import com.pharmacy.practical.model.PurchaseOrder;
import com.pharmacy.practical.model.Supplier;
import com.pharmacy.practical.service.AuditLogService;
import com.pharmacy.practical.service.InventoryService;
import com.pharmacy.practical.service.PosBillingService;
import com.pharmacy.practical.strategy.BulkPurchaseDiscountStrategy;
import com.pharmacy.practical.strategy.DiscountStrategy;
import com.pharmacy.practical.strategy.NoDiscountStrategy;
import com.pharmacy.practical.strategy.SeniorCitizenDiscountStrategy;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Plain Java Console Application implementing 2 Core Flows of the Pharmacy Store Management System:
 *   Flow 1: Supplier Purchase Intake & FEFO Batch Inventory Management (with Expiry Quarantine)
 *   Flow 2: POS Billing, Prescription Verification & Atomic FEFO Stock Dispatch
 *
 * Pass "--demo" as a CLI argument to execute a non-interactive end-to-end walkthrough.
 */
public class PharmacyPracticalApp {

    private final AuditLogService auditLogService;
    private final InventoryService inventoryService;
    private final PosBillingService posBillingService;

    public PharmacyPracticalApp() {
        this.auditLogService = new AuditLogService();
        this.inventoryService = new InventoryService(auditLogService);
        this.posBillingService = new PosBillingService(inventoryService, auditLogService);
        seedInitialData();
    }

    public static void main(String[] args) {
        PharmacyPracticalApp app = new PharmacyPracticalApp();
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            app.runAutomatedWalkthrough();
            return;
        }
        app.runInteractiveConsole();
    }

    private void seedInitialData() {
        // Seed Medicines (OTC + Scheduled Rx)
        inventoryService.registerMedicine(new Medicine("M101", "Paracetamol 500mg", "Analgesic", 15.00, false));
        inventoryService.registerMedicine(new Medicine("M102", "Amoxicillin 250mg", "Antibiotic", 45.00, true));
        inventoryService.registerMedicine(new Medicine("M103", "Cetirizine 10mg", "Antihistamine", 12.00, false));
        inventoryService.registerMedicine(new Medicine("M104", "Atorvastatin 20mg", "Cardiology", 60.00, true));

        // Seed Suppliers
        inventoryService.registerSupplier(new Supplier("S101", "Apex Pharma Dist", "Rajesh Kumar", "+91-9876543210"));
        inventoryService.registerSupplier(new Supplier("S102", "MedLife Logistics", "Anitha Rao", "+91-9123456789"));

        LocalDate today = inventoryService.today();
        // Seed Batches: multiple expiries for FEFO splitting + 1 expired batch for quarantine demo
        inventoryService.seedBatch(new Batch("BAT-101A", "M101", "S101", today.plusDays(20), 8, 9.50));
        inventoryService.seedBatch(new Batch("BAT-101B", "M101", "S102", today.plusMonths(6), 40, 9.00));
        inventoryService.seedBatch(new Batch("BAT-102A", "M102", "S101", today.plusMonths(8), 25, 30.00));
        inventoryService.seedBatch(new Batch("BAT-103X", "M103", "S102", today.minusDays(5), 15, 7.00));
        inventoryService.seedBatch(new Batch("BAT-104A", "M104", "S101", today.plusDays(12), 10, 40.00));
    }

    public void runInteractiveConsole() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        printHeader();
        while (running) {
            printMenu();
            int choice = readInt(scanner, "Select an option (1-8): ", 1, 8);
            switch (choice) {
                case 1 -> displayCatalogAndInventory();
                case 2 -> handleRegisterMedicineOrSupplier(scanner);
                case 3 -> handlePurchaseIntakeFlow(scanner);
                case 4 -> handleExpiryQuarantineFlow();
                case 5 -> handlePosBillingFlow(scanner);
                case 6 -> displaySalesAndAuditReports();
                case 7 -> runAutomatedWalkthrough();
                case 8 -> {
                    System.out.println("\nExiting Pharmacy Store Console. Goodbye!");
                    running = false;
                }
            }
        }
    }

    private void printHeader() {
        System.out.println("====================================================================================");
        System.out.println("      PHARMACY STORE MANAGEMENT SYSTEM - A1 CORE JAVA PRACTICAL (PLAIN JAVA)        ");
        System.out.println("   Core Flow 1: Purchase Intake & FEFO Inventory | Core Flow 2: POS & Rx Billing    ");
        System.out.println("====================================================================================");
    }

    private void printMenu() {
        System.out.println("\n----------------------------------- MAIN MENU --------------------------------------");
        System.out.println("1. View Medicine Catalog, Suppliers & FEFO Batch Inventory");
        System.out.println("2. [Setup] Register New Medicine or Supplier");
        System.out.println("3. [Core Flow 1] Record Supplier Purchase Intake (Add Stock Batch)");
        System.out.println("4. [Core Flow 1] Inspect Expiring-Soon & Quarantine Expired Batches");
        System.out.println("5. [Core Flow 2] POS Billing & Prescription-Aware FEFO Checkout");
        System.out.println("6. View Sales Invoices, Category Summary & Audit Trail");
        System.out.println("7. Run End-to-End Automated Walkthrough (Both Core Flows)");
        System.out.println("8. Exit");
        System.out.println("------------------------------------------------------------------------------------");
    }

    private void displayCatalogAndInventory() {
        System.out.println("\n=== REGISTERED MEDICINES ===");
        inventoryService.getAllMedicines().forEach(m ->
                System.out.printf("  %s | Saleable Stock: %d%n", m, inventoryService.getEligibleSaleableStock(m.getId())));

        System.out.println("\n=== REGISTERED SUPPLIERS ===");
        inventoryService.getAllSuppliers().forEach(s -> System.out.println("  " + s));

        System.out.println("\n=== ACTIVE BATCHES (FEFO ORDER: EARLIEST EXPIRY FIRST) ===");
        List<Batch> active = inventoryService.getAllActiveBatches();
        if (active.isEmpty()) {
            System.out.println("  No active batches in inventory.");
        } else {
            active.forEach(b -> System.out.println("  " + b));
        }

        System.out.println("\n=== CATEGORY SALEABLE STOCK SUMMARY (TreeMap) ===");
        for (Map.Entry<String, Integer> entry : inventoryService.getCategorySaleableStockReport().entrySet()) {
            System.out.printf("  %-16s : %d units%n", entry.getKey(), entry.getValue());
        }
    }

    private void handleRegisterMedicineOrSupplier(Scanner scanner) {
        System.out.println("\n1. Register Medicine");
        System.out.println("2. Register Supplier");
        int sub = readInt(scanner, "Choose (1-2): ", 1, 2);
        try {
            if (sub == 1) {
                String id = readOptionalText(scanner, "Medicine ID (blank to auto-generate): ");
                String name = readRequiredText(scanner, "Medicine Name: ");
                String category = readRequiredText(scanner, "Category (e.g., Analgesic): ");
                double price = readPositiveDouble(scanner, "Unit Price (Rs.): ");
                boolean rx = readYesNo(scanner, "Requires Prescription? (y/n): ");
                Medicine created = inventoryService.registerMedicine(new Medicine(id, name, category, price, rx));
                System.out.println("[SUCCESS] Registered Medicine: " + created);
            } else {
                String id = readOptionalText(scanner, "Supplier ID (blank to auto-generate): ");
                String company = readRequiredText(scanner, "Company Name: ");
                String contact = readRequiredText(scanner, "Contact Person: ");
                String phone = readRequiredText(scanner, "Phone Number: ");
                Supplier created = inventoryService.registerSupplier(new Supplier(id, company, contact, phone));
                System.out.println("[SUCCESS] Registered Supplier: " + created);
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("[VALIDATION ERROR] " + ex.getMessage());
        }
    }

    private void handlePurchaseIntakeFlow(Scanner scanner) {
        System.out.println("\n=== [CORE FLOW 1] SUPPLIER PURCHASE INTAKE ===");
        inventoryService.getAllSuppliers().forEach(s -> System.out.println("  " + s));
        String supplierId = readRequiredText(scanner, "Supplier ID (e.g., S101): ");

        inventoryService.getAllMedicines().forEach(m -> System.out.println("  " + m));
        String medicineId = readRequiredText(scanner, "Medicine ID (e.g., M101): ");

        String batchNum = readOptionalText(scanner, "Batch Number (blank to auto-generate): ");
        int qty = readPositiveInt(scanner, "Quantity Received: ");
        double unitCost = readNonNegativeDouble(scanner, "Purchase Unit Cost (Rs.): ");
        LocalDate expiry = readDate(scanner, "Expiry Date (YYYY-MM-DD): ");

        try {
            PurchaseOrder po = inventoryService.recordPurchaseIntake(
                    supplierId, medicineId, batchNum, qty, unitCost, expiry);
            System.out.println("[SUCCESS] Purchase Intake Recorded!");
            System.out.println("  " + po);
            System.out.println("  Updated FEFO Batches for " + medicineId.toUpperCase() + ":");
            inventoryService.getBatchesByFEFO(medicineId).forEach(b -> System.out.println("    -> " + b));
        } catch (ExpiredBatchException ex) {
            System.out.println("[BUSINESS RULE REJECTED - " + ex.getErrorCode() + "] " + ex.getMessage());
        } catch (EntityNotFoundException | IllegalArgumentException ex) {
            System.out.println("[INPUT ERROR] " + ex.getMessage());
        }
    }

    private void handleExpiryQuarantineFlow() {
        System.out.println("\n=== [CORE FLOW 1] EXPIRY MONITORING & QUARANTINE ===");
        List<Batch> soon = inventoryService.getExpiringSoonBatches(30);
        System.out.println("Expiring Within 30 Days (" + soon.size() + "):");
        if (soon.isEmpty()) {
            System.out.println("  None.");
        } else {
            soon.forEach(b -> System.out.println("  [ALERT] " + b));
        }

        List<Batch> quarantinedNow = inventoryService.quarantineExpiredBatches();
        System.out.println("\nNewly Quarantined Expired Batches (" + quarantinedNow.size() + "):");
        if (quarantinedNow.isEmpty()) {
            System.out.println("  No expired batches found in active stock.");
        } else {
            quarantinedNow.forEach(b -> System.out.println("  [QUARANTINED] " + b));
        }
        System.out.println("Total Quarantined Batches Awaiting Supplier Return: "
                + inventoryService.getQuarantinedBatches().size());
    }

    private void handlePosBillingFlow(Scanner scanner) {
        System.out.println("\n=== [CORE FLOW 2] POS BILLING & FEFO CHECKOUT ===");
        inventoryService.getAllMedicines().forEach(m ->
                System.out.printf("  %s | Eligible Stock: %d%n",
                        m, inventoryService.getEligibleSaleableStock(m.getId())));

        String customer = readOptionalText(scanner, "\nCustomer Name (blank for Walk-In): ");
        List<CartItem> cart = new ArrayList<>();
        boolean adding = true;
        while (adding) {
            String medId = readRequiredText(scanner, "Enter Medicine ID to add to cart: ");
            int qty = readPositiveInt(scanner, "Enter Quantity: ");
            cart.add(new CartItem(medId, qty));
            adding = readYesNo(scanner, "Add another item to cart? (y/n): ");
        }

        String rxRef = readOptionalText(scanner, "Prescription Reference (required if any Rx medicine is in cart): ");
        DiscountStrategy strategy = chooseDiscountStrategy(scanner);

        try {
            Invoice invoice = posBillingService.processCheckout(customer, cart, rxRef, strategy);
            System.out.println("\n[SUCCESS] Checkout Completed!");
            System.out.println(invoice.formatDetailedReceipt());
        } catch (InvalidPrescriptionException | ExpiredBatchException | InsufficientStockException ex) {
            System.out.println("\n[CHECKOUT REJECTED - " + ex.getErrorCode() + "] " + ex.getMessage());
            System.out.println("  (Atomic rollback enforced: no stock was deducted and no invoice was created.)");
        } catch (PharmacyBusinessException | EntityNotFoundException | IllegalArgumentException ex) {
            System.out.println("\n[CHECKOUT ERROR] " + ex.getMessage());
        }
    }

    private DiscountStrategy chooseDiscountStrategy(Scanner scanner) {
        System.out.println("Select Discount Policy:");
        System.out.println("  1. Standard Retail (0%)");
        System.out.println("  2. Senior Citizen (10%)");
        System.out.println("  3. Bulk Purchase (12% when total units >= 10)");
        int choice = readInt(scanner, "Choice (1-3): ", 1, 3);
        return switch (choice) {
            case 2 -> new SeniorCitizenDiscountStrategy();
            case 3 -> new BulkPurchaseDiscountStrategy();
            default -> new NoDiscountStrategy();
        };
    }

    private void displaySalesAndAuditReports() {
        System.out.println("\n=== SALES INVOICES ===");
        List<Invoice> allInvoices = posBillingService.getAllInvoices();
        if (allInvoices.isEmpty()) {
            System.out.println("  No invoices generated yet.");
        } else {
            allInvoices.forEach(inv -> System.out.println("  " + inv));
            System.out.printf("  Cumulative Net Revenue: Rs.%.2f%n", posBillingService.getTotalRevenue());
        }

        System.out.println("\n=== UNITS SOLD BY MEDICINE (TreeMap) ===");
        Map<String, Integer> unitsSold = posBillingService.getUnitsSoldByMedicineReport();
        if (unitsSold.isEmpty()) {
            System.out.println("  No sales recorded yet.");
        } else {
            unitsSold.forEach((med, qty) -> System.out.printf("  %-22s : %d units%n", med, qty));
        }

        System.out.println("\n=== GUARANTEED AUDIT LOG TRAIL ===");
        List<AuditRecord> logs = auditLogService.getAllRecords();
        if (logs.isEmpty()) {
            System.out.println("  No audit events recorded yet.");
        } else {
            logs.forEach(log -> System.out.println("  " + log));
        }
    }

    /**
     * Runs an automated end-to-end demonstration of both Core Flows and business rule checks.
     */
    public void runAutomatedWalkthrough() {
        printHeader();
        System.out.println("\n>>> RUNNING AUTOMATED WALKTHROUGH OF CORE FLOW 1 & CORE FLOW 2 <<<\n");

        LocalDate today = inventoryService.today();

        // CORE FLOW 1A: Valid Purchase Intake
        System.out.println("[FLOW 1.1] Recording valid supplier purchase intake for M103 (Cetirizine 10mg)...");
        try {
            PurchaseOrder po = inventoryService.recordPurchaseIntake(
                    "S102", "M103", "BAT-103N", 30, 7.50, today.plusMonths(9));
            System.out.println("  OK -> " + po);
        } catch (PharmacyBusinessException ex) {
            System.out.println("  Unexpected error: " + ex.getMessage());
        }

        // CORE FLOW 1B: Expired Purchase Intake Rejection
        System.out.println("\n[FLOW 1.2] Attempting purchase intake with an already-expired date (expected rejection)...");
        try {
            inventoryService.recordPurchaseIntake("S101", "M101", "BAT-BAD", 20, 8.00, today.minusDays(2));
        } catch (ExpiredBatchException ex) {
            System.out.println("  BLOCKED [" + ex.getErrorCode() + "] -> " + ex.getMessage());
        }

        // CORE FLOW 1C: Quarantine Expired Stock safely
        System.out.println("\n[FLOW 1.3] Sweeping and quarantining expired batches via Iterator.remove()...");
        List<Batch> quarantined = inventoryService.quarantineExpiredBatches();
        quarantined.forEach(b -> System.out.println("  QUARANTINED -> " + b));

        // CORE FLOW 2A: POS Rejection for Scheduled Rx Medicine without Prescription
        System.out.println("\n[FLOW 2.1] Attempting POS checkout for Rx medicine M102 without prescription...");
        try {
            posBillingService.processCheckout(
                    "Anita Sharma",
                    List.of(new CartItem("M101", 5), new CartItem("M102", 2)),
                    "",
                    new NoDiscountStrategy());
        } catch (PharmacyBusinessException ex) {
            System.out.println("  BLOCKED [" + ex.getErrorCode() + "] -> " + ex.getMessage());
            System.out.println("  Verify M101 stock untouched (atomic rollback): "
                    + inventoryService.getEligibleSaleableStock("M101") + " units");
        }

        // CORE FLOW 2B: Successful Multi-Item POS Checkout splitting across FEFO batches + Bulk Discount
        System.out.println("\n[FLOW 2.2] Processing valid multi-item POS checkout (M101 x12 splits BAT-101A(8) + BAT-101B(4), plus M102 x3 with Rx)...");
        try {
            Invoice invoice = posBillingService.processCheckout(
                    "Anita Sharma",
                    List.of(new CartItem("M101", 12), new CartItem("M102", 3)),
                    "RX-2026-8841",
                    new BulkPurchaseDiscountStrategy());
            System.out.println(invoice.formatDetailedReceipt());
        } catch (PharmacyBusinessException ex) {
            System.out.println("  Unexpected error: " + ex.getMessage());
        }

        displaySalesAndAuditReports();
    }

    // =========================================================================
    // Resilient Console Input Helpers
    // =========================================================================

    private int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(raw);
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf("[INPUT] Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("[INPUT] Invalid integer. Please try again.");
            }
        }
    }

    private int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(raw);
                if (val > 0) {
                    return val;
                }
                System.out.println("[INPUT] Value must be greater than 0.");
            } catch (NumberFormatException ex) {
                System.out.println("[INPUT] Invalid whole number. Please try again.");
            }
        }
    }

    private double readPositiveDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(raw);
                if (val > 0) {
                    return val;
                }
                System.out.println("[INPUT] Value must be greater than 0.");
            } catch (NumberFormatException ex) {
                System.out.println("[INPUT] Invalid decimal number. Please try again.");
            }
        }
    }

    private double readNonNegativeDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(raw);
                if (val >= 0) {
                    return val;
                }
                System.out.println("[INPUT] Value cannot be negative.");
            } catch (NumberFormatException ex) {
                System.out.println("[INPUT] Invalid decimal number. Please try again.");
            }
        }
    }

    private String readRequiredText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            if (!raw.isEmpty()) {
                return raw;
            }
            System.out.println("[INPUT] This field cannot be empty.");
        }
    }

    private String readOptionalText(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim().toLowerCase();
            if ("y".equals(raw) || "yes".equals(raw)) {
                return true;
            }
            if ("n".equals(raw) || "no".equals(raw)) {
                return false;
            }
            System.out.println("[INPUT] Please enter 'y' or 'n'.");
        }
    }

    private LocalDate readDate(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return LocalDate.parse(raw);
            } catch (DateTimeParseException ex) {
                System.out.println("[INPUT] Invalid date format. Use YYYY-MM-DD (e.g., 2027-06-30).");
            }
        }
    }
}

