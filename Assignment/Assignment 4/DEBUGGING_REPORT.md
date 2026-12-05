# Debugging Report — Pharmacy Store Management System (Assignment 4)

## Overview
During development and unit testing of `PharmacyInventoryService` and `Batch`, three defects were isolated using conditional breakpoints, variable watches, and JUnit 5 test assertions.

---

## Issue 1: Off-by-One Expiry Boundary (`Batch.isExpired`)

- **Symptom**: A batch expiring on the current date (`2026-12-05`) was excluded from `getEligibleStock("M101")` and rejected during POS billing.
- **Debugger Inspection**:
  - Breakpoint placed inside `Batch.isExpired(LocalDate referenceDate)`.
  - Watch expression `expiryDate.compareTo(referenceDate)` evaluated to `0`, yet the method returned `true` because the condition used `!expiryDate.isAfter(referenceDate)`.
- **Root Cause**: `!expiryDate.isAfter(today)` treats `expiryDate == today` as already expired, violating the rule that batches remain saleable through the end of their expiry date.
- **Fix Applied (`Batch.java`)**:
  ```java
  public boolean isExpired(LocalDate referenceDate) {
      return expiryDate.isBefore(referenceDate);
  }
  ```
- **Verification**: `fefoIncludesTodayExpiryAndSplitsAcrossBatches` passes with `BAT-TODAY` (`5` units) included in eligible stock (`30` total).

---

## Issue 2: Partial Batch Deduction Before Stock Shortage Failure (`billMedicine`)

- **Symptom**: Requesting `35` units of `M101` when only `30` non-expired units existed (`BAT-TODAY`: `5`, `BAT-LATER`: `25`) threw `InsufficientStockException`, but `BAT-TODAY` had already been decremented to `0`.
- **Debugger Inspection**:
  - Conditional breakpoint set at `batch.deduct(take)` when `requestedQty > 30`.
  - Stepping through the loop showed `BAT-TODAY.quantity` dropping from `5` to `0` on iteration 1 before the loop ran out of batches and threw `InsufficientStockException`.
- **Root Cause**: Stock deduction started before verifying cumulative eligible stock across all non-expired FEFO batches.
- **Fix Applied (`PharmacyInventoryService.java`)**:
  - Sum `totalEligible` across `getEligibleBatchesFefo(...)` first and throw `ExpiredBatchException` or `InsufficientStockException` *before* polling `PriorityQueue<Batch>` and calling `batch.deduct(take)`.
- **Verification**: `insufficientStockDoesNotPartiallyDeduct` confirms `getEligibleStock("M101")` remains `30` and `BAT-TODAY` remains `5` after `InsufficientStockException`.

---

## Issue 3: Whitespace-Only Prescription Reference Accepted (`billMedicine`)

- **Symptom**: Passing `"   "` as `prescriptionRef` for scheduled Rx medicine `M102` (`Amoxicillin 250mg`) bypassed validation and generated an invoice.
- **Debugger Inspection**:
  - Watch on `prescriptionRef` showed `"   "` (`length() == 3`), passing a naive `prescriptionRef == null || prescriptionRef.isEmpty()` check.
- **Root Cause**: `.isEmpty()` does not treat whitespace-only strings as missing.
- **Fix Applied (`PharmacyInventoryService.java`)**:
  - Changed the guard to `prescriptionRef == null || prescriptionRef.isBlank()` and normalized stored references via `prescriptionRef.strip()`.
- **Verification**: `scheduledMedicineRequiresNonBlankPrescription` confirms both `null` and `"   "` throw `InvalidPrescriptionException`, while `" RX-908 "` trims cleanly to `"RX-908"`.

---

## Final Test Status
Executed `mvn test` (`maven-surefire-plugin:3.5.4` / JUnit 5.10.2) after all fixes:
- **Tests run**: `6`, **Failures**: `0`, **Errors**: `0`, **Skipped**: `0` (`BUILD SUCCESS`).
- Full Maven test log saved in [`TEST_OUTPUT.txt`](TEST_OUTPUT.txt).
