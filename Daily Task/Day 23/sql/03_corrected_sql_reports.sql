-- Day 23: Corrected SQL Reports (Verified against Known Expected Answers)
USE day23_verification_db;

-- [CORRECTED SQL 1] All customers + completed order count & net spend (preserves 0-spend customers)
SELECT c.customer_id,
       c.full_name,
       COUNT(o.order_id) AS completed_orders,
       COALESCE(SUM(o.total_amount), 0.00) AS total_spend
FROM customers c
LEFT JOIN orders o
       ON c.customer_id = o.customer_id
      AND o.status = 'COMPLETED'
GROUP BY c.customer_id, c.full_name
ORDER BY c.customer_id ASC;

-- [CORRECTED SQL 2] Categories whose average active order spend > 1000.00
SELECT m.category,
       ROUND(SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id), 2) AS avg_order_spend
FROM order_items oi
JOIN orders o    ON oi.order_id    = o.order_id
JOIN medicines m ON oi.medicine_id = m.medicine_id
WHERE o.status <> 'CANCELLED'
GROUP BY m.category
HAVING (SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id)) > 1000.00
ORDER BY avg_order_spend DESC, m.category ASC;

-- [CORRECTED SQL 3] Medicines with non-expired saleable stock (as of 2026-12-11) < reorder_level
SELECT m.medicine_id,
       m.medicine_name,
       COALESCE(SUM(b.qty), 0) AS saleable_stock,
       m.reorder_level
FROM medicines m
LEFT JOIN batches b
       ON m.medicine_id = b.medicine_id
      AND b.expiry_date >= '2026-12-11'
      AND b.qty > 0
GROUP BY m.medicine_id, m.medicine_name, m.reorder_level
HAVING COALESCE(SUM(b.qty), 0) < m.reorder_level
ORDER BY m.medicine_id ASC;
