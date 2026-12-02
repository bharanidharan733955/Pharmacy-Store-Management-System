# Day 6: Order Processor & Exception Handling Lab

Core Java order processor demonstrating checked vs. unchecked exceptions, chained root causes, Java 7+ multi-catch blocks, and audit logging inside `finally`.

## Exception Hierarchy

- **Checked (`InsufficientStockException extends Exception`)**: Recoverable stock shortage; callers handle by restocking or substituting items.
- **Unchecked (`InvalidQuantityException extends RuntimeException`)**: Invalid input (`quantity <= 0`).
- **Chained Cause (`InventorySyncException`)**: Low-level warehouse/DB timeout wrapped inside `InsufficientStockException` via `super(message, cause)`.

## Package Layout

```text
Day 6/
├── pom.xml
├── README.md
├── COPILOT_CHAT_ANALYSIS.md
└── src/
    ├── main/java/com/pharmacy/order/
    │   ├── app/OrderProcessorApp.java
    │   ├── exception/
    │   │   ├── InsufficientStockException.java
    │   │   ├── InvalidQuantityException.java
    │   │   ├── InventorySyncException.java
    │   │   └── OrderProcessingException.java
    │   ├── model/
    │   │   ├── AuditRecord.java
    │   │   ├── Medicine.java
    │   │   ├── Order.java
    │   │   ├── OrderItem.java
    │   │   └── OrderStatus.java
    │   └── service/
    │       ├── AuditService.java
    │       ├── InventoryService.java
    │       └── OrderProcessor.java
    └── test/java/com/pharmacy/order/
        ├── TestRunner.java
        └── service/OrderProcessorTest.java
```

## Scenarios Covered

1. **Happy Path (`ORD-001`)**: Confirms order, deducts stock, logs `CONFIRMED` in `finally`.
2. **Invalid Quantity (`ORD-002`)**: Negative quantity throws unchecked `InvalidQuantityException`; status set to `REJECTED`.
3. **Stock Shortage (`ORD-003`)**: Insufficient units throw checked `InsufficientStockException`; status set to `FAILED`.
4. **Chained Cause (`ORD-004`)**: Simulates timeout (`ERR_SYNC_105`) wrapped in `InsufficientStockException` while preserving `getCause()`.

## Build, Run & Test

```powershell
# Run app
mvn exec:java

# Run tests with javac/java
javac -d bin -sourcepath src/main/java src/main/java/com/pharmacy/order/app/OrderProcessorApp.java
java -cp bin com.pharmacy.order.app.OrderProcessorApp
```
