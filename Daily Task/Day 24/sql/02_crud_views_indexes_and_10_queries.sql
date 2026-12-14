USE pharmacy_a2_db;

-- ============================================================================
-- CRITERION 6 SETUP: REPORTING VIEW + 2 JUSTIFIED INDEXES
-- ============================================================================

CREATE OR REPLACE VIEW vw_pharmacy_inventory_health AS
SELECT m.id AS medicine_id,
       m.name AS medicine_name,
       m.category,
       m.unit_price,
       m.reorder_level,
       COALESCE(SUM(CASE WHEN b.quarantined = FALSE AND b.expiry_date >= '2026-12-12' THEN b.quantity ELSE 0 END), 0) AS saleable_units,
       COALESCE(SUM(CASE WHEN b.quarantined = TRUE  OR  b.expiry_date <  '2026-12-12' THEN b.quantity ELSE 0 END), 0) AS expired_or_quarantined_units
FROM medicines m
LEFT JOIN batches b ON m.id = b.medicine_id
GROUP BY m.id, m.name, m.category, m.unit_price, m.reorder_level;

-- Justified Index 1: Accelerates FEFO batch selection filtered by (medicine_id, quarantined, expiry_date)
CREATE INDEX idx_batches_fefo
    ON batches (medicine_id, quarantined, expiry_date);

-- Justified Index 2: Accelerates billing dashboard queries filtered by (status, billed_at)
CREATE INDEX idx_invoices_status_billed
    ON invoices (status, billed_at);

-- ============================================================================
-- 10 TRAINER-GIVEN BUSINESS QUESTIONS (Criteria 3, 4, 5, 6, 8)
-- ============================================================================

-- Q1 [WHERE + LIKE + ORDER BY]: Find prescription-only medicines matching '%Antibiotic%'
--    or '%Analgesic%' categories whose unit_price >= 40.00, sorted by unit_price DESC.
SELECT m.id,
       m.name,
       m.category,
       m.unit_price,
       m.requires_prescription
FROM medicines m
WHERE m.requires_prescription = TRUE
  AND (m.category LIKE '%Antibiotic%' OR m.category LIKE '%Analgesic%')
  AND m.unit_price >= 40.00
ORDER BY m.unit_price DESC;

-- Q2 [IN + BETWEEN + ORDER BY + LIMIT]: Top 5 FEFO saleable batches expiring between
--    '2026-12-12' and '2027-12-31' for categories IN ('Analgesic', 'Antibiotic', 'Narcotic/Analgesic').
SELECT b.batch_number,
       m.name AS medicine_name,
       m.category,
       b.expiry_date,
       b.quantity
FROM batches b
INNER JOIN medicines m ON b.medicine_id = m.id
WHERE b.quarantined = FALSE
  AND b.expiry_date BETWEEN '2026-12-12' AND '2027-12-31'
  AND m.category IN ('Analgesic', 'Antibiotic', 'Narcotic/Analgesic')
ORDER BY b.expiry_date ASC, b.quantity DESC
LIMIT 5;

-- Q3 [INNER JOIN]: Audit all PAID invoices with cashier/pharmacist name, batch, medicine, and line total.
SELECT i.invoice_id,
       i.billed_at,
       u.full_name AS billed_by_staff,
       m.name AS medicine_name,
       ii.batch_number,
       ii.quantity,
       ii.unit_price,
       (ii.quantity * ii.unit_price) AS line_total
FROM invoices i
INNER JOIN users u         ON i.billed_by   = u.username
INNER JOIN invoice_items ii ON i.invoice_id  = ii.invoice_id
INNER JOIN medicines m     ON ii.medicine_id = m.id
WHERE i.status = 'PAID'
ORDER BY i.billed_at ASC, i.invoice_id ASC;

-- Q4 [LEFT JOIN + IS NULL]: Identify catalog medicines that have zero PAID invoice line sales.
SELECT m.id,
       m.name,
       m.category,
       m.unit_price
FROM medicines m
LEFT JOIN invoice_items ii ON m.id = ii.medicine_id
LEFT JOIN invoices i       ON ii.invoice_id = i.invoice_id AND i.status = 'PAID'
GROUP BY m.id, m.name, m.category, m.unit_price
HAVING COUNT(i.invoice_id) = 0
ORDER BY m.id ASC;

-- Q5 [RIGHT JOIN]: Audit all registered suppliers and any incoming purchase orders
--    (ensures inactive/unpurchased supplier S103 still appears).
SELECT s.id AS supplier_id,
       s.name AS supplier_name,
       s.contact_person,
       COALESCE(p.purchase_id, 'NO_PURCHASES_YET') AS purchase_id,
       p.batch_number,
       COALESCE(p.quantity, 0) AS received_qty
FROM purchase_logs p
RIGHT JOIN suppliers s ON p.supplier_id = s.id
ORDER BY s.id ASC, p.purchase_id ASC;

-- Q6 [FULL JOIN emulated with UNION in MySQL]: Reconcile purchased batches vs billed batches
--    across purchase_logs and invoice_items (shows both-side matches, purchased-only, and opening-stock-sold).
SELECT p.batch_number,
       p.purchase_id,
       ii.invoice_id,
       CASE
           WHEN p.purchase_id IS NOT NULL AND ii.invoice_id IS NOT NULL THEN 'PURCHASED_AND_SOLD'
           WHEN p.purchase_id IS NOT NULL THEN 'PURCHASED_NOT_SOLD'
           ELSE 'OPENING_STOCK_SOLD'
       END AS batch_lifecycle_state
FROM purchase_logs p
LEFT JOIN invoice_items ii ON p.batch_number = ii.batch_number
UNION
SELECT ii.batch_number,
       p.purchase_id,
       ii.invoice_id,
       CASE
           WHEN p.purchase_id IS NOT NULL AND ii.invoice_id IS NOT NULL THEN 'PURCHASED_AND_SOLD'
           WHEN p.purchase_id IS NOT NULL THEN 'PURCHASED_NOT_SOLD'
           ELSE 'OPENING_STOCK_SOLD'
       END AS batch_lifecycle_state
FROM purchase_logs p
RIGHT JOIN invoice_items ii ON p.batch_number = ii.batch_number
ORDER BY batch_number ASC, invoice_id ASC;

-- Q7 [GROUP BY + COUNT + SUM + AVG]: Category-wise PAID sales metrics.
SELECT m.category,
       COUNT(ii.item_id) AS line_count,
       SUM(ii.quantity) AS units_sold,
       SUM(ii.quantity * ii.unit_price) AS total_revenue,
       ROUND(AVG(ii.quantity * ii.unit_price), 2) AS avg_line_value
FROM invoice_items ii
INNER JOIN invoices i  ON ii.invoice_id  = i.invoice_id
INNER JOIN medicines m ON ii.medicine_id = m.id
WHERE i.status = 'PAID'
GROUP BY m.category
ORDER BY total_revenue DESC, m.category ASC;

-- Q8 [GROUP BY + HAVING]: Categories generating > 300.00 PAID revenue with at least 10 units sold.
SELECT m.category,
       SUM(ii.quantity) AS units_sold,
       SUM(ii.quantity * ii.unit_price) AS total_revenue
FROM invoice_items ii
INNER JOIN invoices i  ON ii.invoice_id  = i.invoice_id
INNER JOIN medicines m ON ii.medicine_id = m.id
WHERE i.status = 'PAID'
GROUP BY m.category
HAVING SUM(ii.quantity * ii.unit_price) > 300.00
   AND SUM(ii.quantity) >= 10
ORDER BY total_revenue DESC;

-- Q9 [REPORTING VIEW]: Query vw_pharmacy_inventory_health to flag low-stock or expired items.
SELECT medicine_id,
       medicine_name,
       category,
       saleable_units,
       expired_or_quarantined_units,
       reorder_level,
       CASE
           WHEN saleable_units = 0 THEN 'CRITICAL_OUT_OF_STOCK'
           WHEN saleable_units < reorder_level THEN 'REORDER_NEEDED'
           ELSE 'HEALTHY'
       END AS stock_status
FROM vw_pharmacy_inventory_health
ORDER BY medicine_id ASC;

-- Q10 [EXPLAIN JUSTIFICATION FOR INDEXES]: Inspect optimizer plans for both indexes.
EXPLAIN
SELECT batch_number, expiry_date, quantity
FROM batches
WHERE medicine_id = 'M101'
  AND quarantined = FALSE
  AND expiry_date >= '2026-12-12'
ORDER BY expiry_date ASC;

EXPLAIN
SELECT invoice_id, billed_by, total_amount, billed_at
FROM invoices
WHERE status = 'PAID'
  AND billed_at >= '2026-12-08 00:00:00';

-- CRUD DEMO (Criterion 3: INSERT, UPDATE, DELETE on a temporary batch)
INSERT INTO batches (batch_number, medicine_id, expiry_date, quantity, quarantined)
VALUES ('B2026-TEMP', 'M106', '2027-09-01', 20, FALSE);

UPDATE batches
SET quantity = 25
WHERE batch_number = 'B2026-TEMP';

DELETE FROM batches
WHERE batch_number = 'B2026-TEMP';
