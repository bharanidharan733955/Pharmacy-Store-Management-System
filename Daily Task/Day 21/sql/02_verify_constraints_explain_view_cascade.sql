USE ecommerce_analytics_db;

-- ============================================================================
-- PART A: CONSTRAINT PROOFS (BAD DATA THAT EACH CONSTRAINT MUST REJECT)
-- Note: Run each negative statement individually or via client test harness;
--       every statement below is expected to fail with a constraint violation.
-- ============================================================================

-- 1. Violates chk_orders_status (invalid status 'REFUNDED')
-- INSERT INTO orders (order_id, customer_id, order_date, status, total_amount)
-- VALUES (3991, 201, '2026-12-01', 'REFUNDED', 500.00);

-- 2. Violates chk_customers_email (malformed email missing '@domain.tld')
-- INSERT INTO customers (customer_id, full_name, email, city, signup_date)
-- VALUES (299, 'Bad Email User', 'not-an-email', 'Pune', '2026-12-01');

-- 3. Violates chk_suppliers_email (malformed contact_email)
-- INSERT INTO suppliers (supplier_id, supplier_name, city, contact_email)
-- VALUES (99, 'Bad Mail Supply', 'Delhi', 'invalid_mail');

-- 4. Violates chk_customers_signup_date (date before '2020-01-01')
-- INSERT INTO customers (customer_id, full_name, email, city, signup_date)
-- VALUES (298, 'Ancient User', 'ancient@shopmail.in', 'Delhi', '2015-05-01');

-- 5. Violates chk_employees_not_self_mgr (employee assigned as own manager)
-- UPDATE employees SET manager_id = 502 WHERE emp_id = 502;

-- 6. Violates uq_order_items_order_prod (duplicate product 101 in order 3001)
-- INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price)
-- VALUES (99, 3001, 101, 1, 4500.00);

-- 7. Violates products CHECK (unit_price > 0)
-- INSERT INTO products (product_id, product_name, category_id, supplier_id, unit_price, stock_qty)
-- VALUES (199, 'Negative Price Item', 1, 1, -50.00, 10);

-- 8. Violates order_items CHECK (quantity > 0)
-- INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price)
-- VALUES (98, 3009, 102, 0, 1500.00);

-- 9. Violates fk_order_cust (non-existent customer_id 999)
-- INSERT INTO orders (order_id, customer_id, order_date, status, total_amount)
-- VALUES (3992, 999, '2026-12-01', 'PENDING', 1200.00);

-- 10. Violates UNIQUE on customers.email
-- INSERT INTO customers (customer_id, full_name, email, city, signup_date)
-- VALUES (297, 'Duplicate Email', 'aarav.nair@shopmail.in', 'Chennai', '2026-12-01');

-- ============================================================================
-- PART B: EXPLAIN COMPARISON (RUN QUERY BEFORE & AFTER idx_orders_status_date)
-- ============================================================================

EXPLAIN
SELECT order_id, customer_id, order_date, total_amount
FROM orders
WHERE status = 'DELIVERED'
  AND order_date >= '2026-10-01'
ORDER BY order_date DESC;

-- ============================================================================
-- PART C: REPORTING VIEW QUERIES
-- ============================================================================

SELECT category_id, category_name, active_orders, units_sold, total_revenue, avg_order_value
FROM vw_category_sales_report
ORDER BY total_revenue DESC, category_id ASC;

SELECT order_id, order_date, status, customer_name, product_name, category_name, quantity, line_total
FROM vw_order_line_details
WHERE status <> 'CANCELLED'
ORDER BY order_id ASC, product_id ASC;

-- ============================================================================
-- PART D: CASCADING DELETE TEST (SAFE TRANSACTION)
-- ============================================================================

START TRANSACTION;

-- Inspect parent order and child order_items before delete
SELECT order_id, customer_id, status, total_amount FROM orders WHERE order_id = 3001;
SELECT order_item_id, order_id, product_id, quantity, unit_price FROM order_items WHERE order_id = 3001;

-- Deleting parent order 3001 automatically cascades and deletes order_items 1 and 2
DELETE FROM orders WHERE order_id = 3001;

-- Verify 0 rows remain in both orders and order_items for order_id = 3001
SELECT COUNT(*) AS remaining_orders FROM orders WHERE order_id = 3001;
SELECT COUNT(*) AS remaining_order_items FROM order_items WHERE order_id = 3001;

-- Roll back so sample seed data remains intact
ROLLBACK;
