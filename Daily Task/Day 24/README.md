# Day 24: A2 SQL Practical — Pharmacy Store Management System (`pharmacy_a2_db`)

Complete 100-mark A2 SQL practical aligned with the **Pharmacy Store Management System** domain ([Project/pharmacy-web](../../Project/pharmacy-web)), normalized to **3NF**, seeded with realistic project data, and verified against 10 business questions, reporting views, index `EXPLAIN` plans, multi-table transactions, and AI-generated SQL validation.

---

## Files

- [sql/01_schema_and_seed.sql](sql/01_schema_and_seed.sql): Normalized 3NF DDL (9 tables) with PKs, FKs (`ON DELETE CASCADE` / `RESTRICT`, `ON UPDATE CASCADE`), `UNIQUE`, `CHECK`, `DECIMAL(10,2)`, `DATE`, `DATETIME`, and seed data.
- [sql/02_crud_views_indexes_and_10_queries.sql](sql/02_crud_views_indexes_and_10_queries.sql): Reporting view `vw_pharmacy_inventory_health`, 2 justified indexes (`idx_batches_fefo`, `idx_invoices_status_billed`), 10 business queries (including `INNER`, `LEFT`, `RIGHT`, and `FULL JOIN` emulated with `UNION`), `EXPLAIN` verification, and `INSERT`/`UPDATE`/`DELETE` CRUD.
- [sql/03_transactions_and_ai_validation.sql](sql/03_transactions_and_ai_validation.sql): Multi-table `COMMIT` & `ROLLBACK` FEFO billing transaction + wrong AI/Copilot SQL vs. corrected SQL comparison.
- [VERIFICATION_OUTPUT.txt](VERIFICATION_OUTPUT.txt): Full captured execution log verifying every query, index plan, transaction, and constraint.

---

## Criterion 1: Schema Design & Normalisation (1NF -> 2NF -> 3NF)

Compared directly to the project's JPA entities in [pharmacy-web/entity](../../Project/pharmacy-web/src/main/java/com/pharmacy/web/entity):

1. **First Normal Form (1NF — Atomic Values, No Repeating Groups):**
   - `UserAccountEntity` stored `permissionsCsv` as a comma-separated string. In SQL, permissions are split into `roles` and `role_permissions(role_code, permission_name)` so every column holds a single atomic value.
   - Multi-item billing is separated into `invoices` and `invoice_items`.
2. **Second Normal Form (2NF — No Partial Key Dependencies):**
   - Every table with a composite key (`role_permissions(role_code, permission_name)`) contains zero non-key attributes depending on only part of the key.
   - `invoice_items` links via surrogate `item_id` and foreign keys (`invoice_id`, `batch_number`, `medicine_id`).
3. **Third Normal Form (3NF — No Transitive Dependencies):**
   - `PurchaseLogEntity` previously duplicated `supplierName`, `medicineName`, and `expiryDate`. In `purchase_logs`, those redundant text columns are removed—`supplier_id`, `medicine_id`, and `batch_number` reference `suppliers`, `medicines`, and `batches` cleanly.
   - Monetary values use `DECIMAL(10,2)` (exact fixed-point arithmetic instead of binary floating-point `double`), expiry dates use `DATE`, and audit timestamps use `DATETIME`.

---

## Criterion 2: Constraints & Referential Integrity

- **Cascade vs. Restrict Foreign Keys:**
  - `fk_role_perm_role` and `fk_ii_invoice` use `ON DELETE CASCADE ON UPDATE CASCADE` (deleting a role removes its permission rows; deleting an invoice removes its child line items).
  - `fk_batch_medicine`, `fk_pur_supplier`, `fk_pur_medicine`, `fk_pur_batch`, `fk_ii_batch`, and `fk_ii_medicine` use `ON DELETE RESTRICT ON UPDATE CASCADE` to prevent deleting medicines, batches, or suppliers with active stock or financial history.
- **`UNIQUE` & `CHECK` Protection:**
  - `uq_med_name`, `uq_sup_name`, `uq_sup_phone`, `uq_purchase_batch`.
  - `chk_med_unit_price` (`> 0`), `chk_batch_quantity` (`>= 0`, verified rejecting `-10`), `chk_pur_qty` (`> 0`), `chk_pur_cost` (`> 0`), `chk_inv_status` (`IN ('PAID','CANCELLED','REFUNDED')`, verified rejecting `'UNKNOWN'`), `chk_inv_total` (`>= 0`), `chk_ii_qty` (`> 0`), `chk_ii_price` (`> 0`).

---

## Criteria 3–6: 10 Business Questions, Views & Indexes (`EXPLAIN`)

| # | Requirement Focus | Verified Output Summary |
|---|---|---|
| Q1 | `WHERE` + `LIKE` + `ORDER BY` (Rx Antibiotic/Analgesic `>= 40.00`) | `3` rows (`M104` `120.00`, `M105` `68.00`, `M102` `45.00`) |
| Q2 | `IN` + `BETWEEN` + `ORDER BY` + `LIMIT` (Top 5 FEFO batches) | `4` batches ordered earliest expiry first (`B2025-X` `2027-02-12` first) |
| Q3 | `INNER JOIN` (`PAID` invoice audit trail) | `4` billed line items (`INV-1001`..`INV-1004`; excludes `CANCELLED` `INV-1005`) |
| Q4 | `LEFT JOIN` (Catalog medicines with zero `PAID` sales) | `3` medicines (`M103`, `M105`, `M106`) |
| Q5 | `RIGHT JOIN` (All suppliers including unpurchased) | `5` rows (`S103 CureWell Imports` shown as `NO_PURCHASES_YET`) |
| Q6 | `FULL JOIN` via `LEFT JOIN ... UNION ... RIGHT JOIN` | `6` rows across `OPENING_STOCK_SOLD` (`B2025-X`), `PURCHASED_NOT_SOLD` (`B2026-AZ`), and `PURCHASED_AND_SOLD` |
| Q7 | `GROUP BY` + `COUNT` + `SUM` + `AVG` (Category sales metrics) | `3` categories (`Narcotic/Analgesic` `600.00`, `Antibiotic` `450.00`, `Analgesic` `310.00`) |
| Q8 | `GROUP BY` + `HAVING` (Revenue `> 300.00` & units `>= 10`) | `2` categories (`Antibiotic` `450.00` / `10`, `Analgesic` `310.00` / `20`) |
| Q9 | `VIEW vw_pharmacy_inventory_health` (Saleable vs expired stock) | `6` medicines (`M103` & `M106` flagged `CRITICAL_OUT_OF_STOCK`, `M105` `REORDER_NEEDED`) |
| Q10 | `EXPLAIN` plan comparison & `INSERT`/`UPDATE`/`DELETE` CRUD | `batches` shifted to `idx_batches_fefo`; `invoices` shifted from `tableScan` to `idx_invoices_status_billed` |

### `EXPLAIN` Justification
- **`idx_batches_fefo (medicine_id, quarantined, expiry_date)`:** Before creation, FEFO lookup scanned `fk_batch_medicine_INDEX_E` on `medicine_id` alone; after creation, the optimizer used `idx_batches_fefo` across all 3 predicate columns (`medicine_id = 'M101' AND quarantined = FALSE AND expiry_date >= '2026-12-12'`).
- **`idx_invoices_status_billed (status, billed_at)`:** Before creation, `EXPLAIN` showed `public.invoices.tableScan`; after creation, `EXPLAIN` switched to `idx_invoices_status_billed` (`status = 'PAID' AND billed_at >= '2026-12-08 00:00:00'`).

---

## Criterion 7: Multi-Table Transactions, ACID & Isolation Levels

- **`COMMIT` Demo (`INV-1006`):** Inside `START TRANSACTION`, decremented batch `B2025-X` (`40 -> 30`), inserted invoice `INV-1006` (`155.00`), and inserted line item into `invoice_items`, then executed `COMMIT`.
- **`ROLLBACK` Demo (`INV-1007`):** Inserted `INV-1007` inside `START TRANSACTION` and aborted via `ROLLBACK` before an over-debit (`chk_batch_quantity`)—`orphan_inv_1007_count = 0` and `B2025-X` stayed `30`.
- **ACID Properties:**
  - **Atomicity:** Stock deduction, invoice creation, and line-item insert succeed or fail together.
  - **Consistency:** Constraints (`chk_batch_quantity >= 0`, FKs) ensure no negative stock or orphaned line items ever commit.
  - **Isolation:** Concurrent POS billing sessions remain protected from dirty reads and lost updates (`SELECT ... FOR UPDATE`).
  - **Durability:** Once `COMMIT` succeeds, stock and financial records survive restarts.
- **SQL Isolation Levels:**
  - `READ UNCOMMITTED`: Allows dirty reads (unsafe for billing).
  - `READ COMMITTED`: Prevents dirty reads; non-repeatable reads can occur between statements unless locked with `FOR UPDATE`.
  - `REPEATABLE READ` (MySQL InnoDB default): Snapshot reads stay consistent within the transaction; gap/next-key locks prevent phantom anomalies on write locks.
  - `SERIALIZABLE`: Strictest isolation; converts plain `SELECT`s into shared locks, maximizing safety at the cost of concurrency.

---

## Criterion 9: AI-Generated SQL Validation

- **Task:** List medicines whose non-expired, non-quarantined saleable stock (`2026-12-12`) is `< reorder_level`.
- **Wrong Copilot SQL (`INNER JOIN batches` without expiry/quarantine filters):** Returned only `2` rows (`M103` inflated to `30` from expired batch `B2024-EXP`, and zero-batch `M106` dropped completely).
- **Corrected SQL (`LEFT JOIN batches` + `b.quarantined = FALSE AND b.expiry_date >= '2026-12-12'`):** Returned all `3` reorder alerts (`M103 = 0 < 50`, `M105 = 45 < 60`, `M106 = 0 < 25`).

---

## Run in MySQL

```powershell
cd "Daily Task\Day 24"
Get-Content "sql\01_schema_and_seed.sql", "sql\02_crud_views_indexes_and_10_queries.sql", "sql\03_transactions_and_ai_validation.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -t
```
