# Day 23: Verifying AI-Generated Stream Pipelines & SQL Reports Against Known Datasets

Workflow for validating 3 Copilot-generated Java Stream pipelines and 3 SQL reports against deterministic datasets with known expected answers, logging every defect caught, and documenting the corrected implementations.

---

## Files

- [src/StreamPipelines.java](src/StreamPipelines.java): Initial (buggy) and corrected Java Stream implementations for all 3 written requirements.
- [sql/01_test_schema_and_known_data.sql](sql/01_test_schema_and_known_data.sql): Deterministic SQL test dataset (`customers`, `medicines`, `batches`, `orders`, `order_items`) with hand-calculated answers.
- [sql/02_buggy_copilot_sql.sql](sql/02_buggy_copilot_sql.sql): Initial SQL drafts showing the defects caught during verification.
- [sql/03_corrected_sql_reports.sql](sql/03_corrected_sql_reports.sql): Verified, corrected SQL reports.
- [src/Day23VerificationRunner.java](src/Day23VerificationRunner.java): Automated test runner executing both initial and corrected versions in Java + H2 (`MODE=MySQL`).
- [VERIFICATION_LOG.txt](VERIFICATION_LOG.txt): Captured output proving each defect was caught and each corrected implementation passed.

---

## Written Requirements, Errors Logged & Corrected Versions

### Part 1: 3 Java Stream Pipelines

| # | Written Requirement | Error in Initial Draft | Observed Failure vs Expected | Correction Applied |
|---|---|---|---|---|
| **Stream 1** | Compute net revenue (`quantity * unitPrice`) grouped by category, excluding `CANCELLED` orders. | Omitted `.filter(l -> !"CANCELLED".equalsIgnoreCase(l.status()))`. | `Analgesic` returned `2700.0` (expected `1800.0`) and `Vitamin` appeared (`600.0`). | Added `!"CANCELLED".equalsIgnoreCase(...)` filter before `Collectors.groupingBy(...)`. |
| **Stream 2** | List distinct medicine names with `quantity > 0` expiring between `refDate` (`2026-12-11`) and `refDate + 30 days` inclusive, sorted A–Z. | Used strict `isAfter`/`isBefore` (dropped boundary dates) and missed `quantity > 0`. | Returned `[Vitamin C]` (0 stock) instead of `[Azithromycin, Cetirizine]`. | Checked `quantity > 0` and `!isBefore(refDate) && !isAfter(refDate.plusDays(30))`. |
| **Stream 3** | Return Top `N` medicines by average `COMPLETED` line value (`quantity * unitPrice`), breaking ties A–Z. | Averaged `unitPrice` instead of `lineTotal`, ignored `COMPLETED` filter, and omitted tie-breaker. | Returned `[Cefixime, Vitamin D3]` instead of `[Cefixime, Paracetamol]`. | Filtered `"COMPLETED"`, used `averagingDouble(SaleLine::lineTotal)`, added `.thenComparing(Map.Entry.comparingByKey())`. |

---

### Part 2: 3 SQL Reports

| # | Written Requirement | Error in Initial Draft | Observed Failure vs Expected | Correction Applied |
|---|---|---|---|---|
| **SQL 1** | List all customers with completed order count and net spend (`0.00` if none). | Placed `WHERE o.status = 'COMPLETED'` after `LEFT JOIN`. | Returned only `2` rows (`101`, `102`), silently dropping `103`, `104`, `105`. | Moved `AND o.status = 'COMPLETED'` into the `LEFT JOIN ... ON` clause (`5` rows, `103`–`105` = `0.00`). |
| **SQL 2** | Categories whose average active (`<> 'CANCELLED'`) order spend exceeds `1000.00`. | Computed `AVG(oi.quantity * oi.unit_price)` (line-item average = `750`, `600`) instead of per-order category spend. | Returned `[]` (0 rows) instead of `[Analgesic\|1500.00, Antihistamine\|1200.00]`. | Replaced numerator/denominator with `SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id)` in `SELECT` and `HAVING`. |
| **SQL 3** | Medicines whose non-expired saleable stock on `2026-12-11` is below `reorder_level`. | Used `INNER JOIN batches` (dropped zero-batch `M104`) and ignored `expiry_date >= '2026-12-11'` (expired `M102` counted as `40`). | Returned only `[M103]` instead of `[M102\|0\|20, M103\|10\|25, M104\|0\|15]`. | Used `LEFT JOIN batches` with `AND b.expiry_date >= '2026-12-11' AND b.qty > 0` and `COALESCE(SUM(b.qty), 0)`. |

---

## Run Verification Harness

```powershell
cd "Daily Task\Day 23"
javac --release 21 -d out src\StreamPipelines.java src\Day23VerificationRunner.java
java -cp "out;C:\Users\bhara\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar" Day23VerificationRunner
```
