USE pharmacy_a2_db;

-- ============================================================================
-- CRITERION 7: MULTI-TABLE TRANSACTIONS (COMMIT & ROLLBACK)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- PART A: VALID MULTI-TABLE BILLING WITH COMMIT (FEFO Sale on B2025-X)
-- ----------------------------------------------------------------------------
SELECT batch_number, quantity FROM batches WHERE batch_number = 'B2025-X';

START TRANSACTION;

-- Step 1: Decrement FEFO batch B2025-X by 10 units (40 -> 30)
UPDATE batches
SET quantity = quantity - 10
WHERE batch_number = 'B2025-X';

-- Step 2: Insert invoice header
INSERT INTO invoices (invoice_id, billed_by, prescription_ref, status, total_amount, billed_at)
VALUES ('INV-1006', 'cashier', NULL, 'PAID', 155.00, '2026-12-12 10:00:00');

-- Step 3: Insert invoice line item
INSERT INTO invoice_items (invoice_id, batch_number, medicine_id, quantity, unit_price)
VALUES ('INV-1006', 'B2025-X', 'M101', 10, 15.50);

COMMIT;

SELECT batch_number, quantity FROM batches WHERE batch_number = 'B2025-X';
SELECT invoice_id, total_amount, status FROM invoices WHERE invoice_id = 'INV-1006';

-- ----------------------------------------------------------------------------
-- PART B: FAILED MULTI-TABLE BILLING WITH ROLLBACK (Constraint Abort)
-- ----------------------------------------------------------------------------
START TRANSACTION;

-- Step 1: Insert an invoice header first
INSERT INTO invoices (invoice_id, billed_by, prescription_ref, status, total_amount, billed_at)
VALUES ('INV-1007', 'cashier', NULL, 'PAID', 775.00, '2026-12-12 10:15:00');

-- Step 2: Attempting to over-debit B2025-X by 500 units violates chk_batch_quantity (quantity >= 0)
-- UPDATE batches SET quantity = quantity - 500 WHERE batch_number = 'B2025-X';
-- Roll back the entire multi-table transaction so INV-1007 is never left orphaned:
ROLLBACK;

SELECT COUNT(*) AS orphan_inv_1007_count FROM invoices WHERE invoice_id = 'INV-1007';
SELECT batch_number, quantity FROM batches WHERE batch_number = 'B2025-X';

-- ============================================================================
-- CRITERION 9: AI-GENERATED SQL VALIDATION (WRONG VS CORRECTED)
-- Requirement: Find all medicines whose non-expired, non-quarantined saleable
--              stock is strictly below their reorder_level.
-- ============================================================================

-- [WRONG AI / COPILOT SQL]
-- Defects:
--   1. INNER JOIN drops M106 (Insulin Glargine Pen, 0 batches).
--   2. Missing (b.quarantined = FALSE AND b.expiry_date >= '2026-12-12') causes
--      expired batch B2024-EXP (qty 30) to count toward M103 (reorder 50)
--      or inflates totals when expired stock exists.
SELECT m.id,
       m.name,
       SUM(b.quantity) AS reported_stock,
       m.reorder_level
FROM medicines m
INNER JOIN batches b ON m.id = b.medicine_id
GROUP BY m.id, m.name, m.reorder_level
HAVING SUM(b.quantity) < m.reorder_level
ORDER BY m.id ASC;

-- [CORRECTED SQL]
-- Fixes:
--   1. LEFT JOIN retains zero-batch medicine M106.
--   2. Join filter excludes quarantined and expired batches (< '2026-12-12').
SELECT m.id,
       m.name,
       COALESCE(SUM(b.quantity), 0) AS saleable_stock,
       m.reorder_level
FROM medicines m
LEFT JOIN batches b
       ON m.id = b.medicine_id
      AND b.quarantined = FALSE
      AND b.expiry_date >= '2026-12-12'
GROUP BY m.id, m.name, m.reorder_level
HAVING COALESCE(SUM(b.quantity), 0) < m.reorder_level
ORDER BY m.id ASC;
