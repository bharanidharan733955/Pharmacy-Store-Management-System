# Assignment 4 — Pharmacy Store Management System (Maven + JUnit 5 + Debugging)

Maven-based Core Java 21 implementation of the Pharmacy Store Management System FEFO billing and expiry workflow.

## Submission Files

- [`pom.xml`](pom.xml) — Maven build configuration (Java 21, JUnit 5.10.2, Surefire 3.5.4, Exec plugin).
- `src/main/java/com/pharmacy/` — Models (`Medicine`, `Batch`, `Invoice`), exceptions (`ExpiredBatchException`, `InsufficientStockException`, `InvalidPrescriptionException`), service (`PharmacyInventoryService`), and runner (`PharmacyApp`).
- `src/test/java/com/pharmacy/service/PharmacyInventoryServiceTest.java` — 6 JUnit 5 unit tests covering FEFO splitting, today-expiry boundary, atomic insufficient-stock checks, Rx enforcement, and expired-batch purging.
- [`TEST_OUTPUT.txt`](TEST_OUTPUT.txt) — Full `mvn test` console output (`Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`).
- [`DEBUGGING_REPORT.md`](DEBUGGING_REPORT.md) — Short debugging report detailing 3 defects found and fixed.

## Build, Test & Run

```powershell
# Run JUnit 5 tests via Maven
mvn test

# Run the console demo
mvn exec:java
```
