-- Day 23: Initial Copilot-Generated SQL Drafts (CONTAINING DELIBERATE ERRORS CAUGHT BY TESTS)
USE day23_verification_db;

-- [BUGGY SQL 1] All customers + completed spend:
-- Bug: Filtering o.status = 'COMPLETED' in WHERE turns LEFT JOIN into INNER JOIN,
--      dropping dormant customers (104, 105) and cancelled-only customer (103)!
SELECT c.customer_id,
       c.full_name,
       COUNT(o.order_id) AS completed_orders,
       COALESCE(SUM(o.total_amount), 0.00) AS total_spend
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.status = 'COMPLETED'
GROUP BY c.customer_id, c.full_name
ORDER BY c.customer_id;

-- [BUGGY SQL 2] Categories whose average active order spend > 1000.00:
-- Bug: Uses AVG(oi.quantity * oi.unit_price) (line-item average = 750, 600)
--      instead of per-order category spend SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id) (1500, 1200)!
SELECT m.category,
       ROUND(AVG(oi.quantity * oi.unit_price), 2) AS avg_order_spend
FROM order_items oi
JOIN orders o    ON oi.order_id    = o.order_id
JOIN medicines m ON oi.medicine_id = m.medicine_id
WHERE o.status <> 'CANCELLED'
GROUP BY m.category
HAVING AVG(oi.quantity * oi.unit_price) > 1000.00
ORDER BY avg_order_spend DESC;

-- [BUGGY SQL 3] Medicines needing reorder (saleable stock on 2026-12-11 < reorder_level):
-- Bug: Uses INNER JOIN (drops M104 with 0 batches) AND fails to exclude expired batch B2 (M102 = 40 > 20)!
SELECT m.medicine_id,
       m.medicine_name,
       COALESCE(SUM(b.qty), 0) AS saleable_stock,
       m.reorder_level
FROM medicines m
INNER JOIN batches b ON m.medicine_id = b.medicine_id
GROUP BY m.medicine_id, m.medicine_name, m.reorder_level
HAVING COALESCE(SUM(b.qty), 0) < m.reorder_level
ORDER BY m.medicine_id;
