# Day 12: A1 Core Java Practical — Pharmacy Store Management System (Plain Java Console App)

A standalone, **plain Core Java (JDK standard library only)** console application implementing **2 core business flows** of the **Pharmacy Store Management System** per the **A1 Core Java** practical rubric.

---

## 1. Two Core Flows Implemented

### Core Flow 1: Supplier Purchase Intake & FEFO Batch Inventory Management
- **Catalog & Supplier Lookup**: `LinkedHashMap<String, Medicine>` and `LinkedHashMap<String, Supplier>` for $O(1)$ ID lookup while preserving registration order.
- **Purchase Intake Validation**: `InventoryService.recordPurchaseIntake(...)` verifies supplier & medicine existence, positive quantity, non-negative cost, duplicate batch prevention, and rejects already-expired incoming stock (`ExpiredBatchException`).
- **Natural FEFO Ordering**: `Batch implements Comparable<Batch>` sorts batches strictly by **earliest `expiryDate` ascending** (with `batchNumber` tie-breaking).
- **Safe Expired-Stock Quarantine**: `InventoryService.quarantineExpiredBatches()` uses `Iterator.remove()` to purge expired batches from active stock into a quarantine list for supplier returns without `ConcurrentModificationException`.
- **Category Stock Analytics**: `TreeMap<String, Integer>` + `Map.merge()` produces an alphabetically ordered category-wise saleable stock summary.

### Core Flow 2: POS Billing, Prescription Enforcement & Atomic FEFO Dispatch
- **Multi-Item Cart Consolidation**: Merges duplicate medicine lines via `Map.merge()` before validating stock.
- **Business Rule 1 (Expired Stock Quarantine)**: Excludes expired batches (`expiryDate < today`); dispatches eligible batches in strict FEFO order via a `PriorityQueue<Batch>` min-heap, splitting across multiple batches automatically when needed.
- **Business Rule 2 (Scheduled Rx Enforcement)**: Throws `InvalidPrescriptionException` if any scheduled medicine (`requiresPrescription == true`) is billed without a non-blank prescription reference.
- **Atomic Transaction Guarantee**: Two-phase validate-and-plan before mutation ensures that if any item in a multi-item cart fails validation, zero stock is deducted and no invoice is emitted.
- **Polymorphic Discount Strategy**: `DiscountStrategy` interface with `NoDiscountStrategy` (0%), `SeniorCitizenDiscountStrategy` (10%), and `BulkPurchaseDiscountStrategy` (12% for `>= 10` total units).
- **Guaranteed Audit Trail**: Every purchase intake, quarantine sweep, and POS billing attempt logs an immutable `AuditRecord` inside a `finally` block.

---

## 2. Package Structure

```text
Day 12/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/pharmacy/practical/
    │   ├── app/PharmacyPracticalApp.java          # Interactive Scanner CLI + --demo walkthrough
    │   ├── exception/
    │   │   ├── EntityNotFoundException.java       # Unchecked lookup exception
    │   │   ├── ExpiredBatchException.java         # Checked BR-1 exception
    │   │   ├── InsufficientStockException.java    # Checked stock shortage exception
    │   │   ├── InvalidPrescriptionException.java  # Checked BR-2 exception
    │   │   └── PharmacyBusinessException.java     # Base checked exception
    │   ├── model/
    │   │   ├── AuditRecord.java
    │   │   ├── BaseEntity.java                    # Abstract superclass (id, createdAt, equals/hashCode)
    │   │   ├── Batch.java                         # Comparable<Batch> FEFO natural order
    │   │   ├── BatchAllocation.java
    │   │   ├── CartItem.java
    │   │   ├── Invoice.java
    │   │   ├── InvoiceLineItem.java
    │   │   ├── Medicine.java                      # 3-level constructor chaining + static counter
    │   │   ├── PurchaseOrder.java
    │   │   └── Supplier.java
    │   ├── service/
    │   │   ├── AuditLogService.java
    │   │   ├── InventoryService.java              # Core Flow 1
    │   │   └── PosBillingService.java             # Core Flow 2
    │   └── strategy/
    │       ├── BulkPurchaseDiscountStrategy.java
    │       ├── DiscountStrategy.java
    │       ├── NoDiscountStrategy.java
    │       └── SeniorCitizenDiscountStrategy.java
    └── test/java/com/pharmacy/practical/
        ├── TestRunner.java
        └── service/PharmacyPracticalTest.java     # 13 JUnit 5 unit tests (3 nested groups)
```

---

## 3. How to Build, Run & Test

### Direct `javac` / `java` (Zero external runtime dependencies)
From `Daily Task/Day 12`:

```powershell
# 1. Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# 2. Run Interactive Console App
java -cp bin com.pharmacy.practical.app.PharmacyPracticalApp

# 3. Run Non-Interactive End-to-End Walkthrough (--demo)
java -cp bin com.pharmacy.practical.app.PharmacyPracticalApp --demo

# 4. Compile & Run Unit Tests (13 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.pharmacy.practical.TestRunner
```

