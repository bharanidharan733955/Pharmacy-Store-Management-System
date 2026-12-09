USE ecommerce_analytics_db;

-- ============================================================================
-- 1. ADD CONSTRAINTS TO YESTERDAY'S (DAY 20) DATABASE
-- ============================================================================

-- Enforce allowed order lifecycle statuses
ALTER TABLE orders
    ADD CONSTRAINT chk_orders_status
    CHECK (status IN ('PENDING', 'SHIPPED', 'DELIVERED', 'COMPLETED', 'CANCELLED'));

-- Enforce basic email structure on customers and suppliers
ALTER TABLE customers
    ADD CONSTRAINT chk_customers_email
    CHECK (email LIKE '%_@_%._%');

ALTER TABLE suppliers
    ADD CONSTRAINT chk_suppliers_email
    CHECK (contact_email LIKE '%_@_%._%');

-- Prevent unrealistic historical signup dates
ALTER TABLE customers
    ADD CONSTRAINT chk_customers_signup_date
    CHECK (signup_date >= '2020-01-01');

-- Prevent an employee from being assigned as their own manager
ALTER TABLE employees
    ADD CONSTRAINT chk_employees_not_self_mgr
    CHECK (manager_id IS NULL OR manager_id <> emp_id);

-- Prevent duplicate product lines within the same order
ALTER TABLE order_items
    ADD CONSTRAINT uq_order_items_order_prod
    UNIQUE (order_id, product_id);

-- Upgrade order_items -> orders FK to ON DELETE CASCADE
ALTER TABLE order_items
    DROP FOREIGN KEY fk_oi_order;

ALTER TABLE order_items
    ADD CONSTRAINT fk_oi_order
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
    ON DELETE CASCADE;

-- ============================================================================
-- 2. COMPOSITE INDEX FOR ORDER STATUS + DATE RANGE REPORTING
-- ============================================================================

CREATE INDEX idx_orders_status_date
    ON orders (status, order_date);

-- ============================================================================
-- 3. REPORTING VIEWS
-- ============================================================================

CREATE OR REPLACE VIEW vw_category_sales_report AS
SELECT c.category_id,
       c.category_name,
       COUNT(DISTINCT CASE WHEN o.status <> 'CANCELLED' THEN o.order_id ELSE NULL END) AS active_orders,
       COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN oi.quantity ELSE 0 END), 0) AS units_sold,
       COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN oi.quantity * oi.unit_price ELSE 0.00 END), 0.00) AS total_revenue,
       COALESCE(
           ROUND(
               SUM(CASE WHEN o.status <> 'CANCELLED' THEN oi.quantity * oi.unit_price ELSE 0.00 END) /
               NULLIF(COUNT(DISTINCT CASE WHEN o.status <> 'CANCELLED' THEN o.order_id ELSE NULL END), 0),
               2
           ),
           0.00
       ) AS avg_order_value
FROM categories c
LEFT JOIN products p ON c.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id
GROUP BY c.category_id, c.category_name;

CREATE OR REPLACE VIEW vw_order_line_details AS
SELECT o.order_id,
       o.order_date,
       o.status,
       cust.customer_id,
       cust.full_name AS customer_name,
       cust.city AS customer_city,
       p.product_id,
       p.product_name,
       cat.category_name,
       sup.supplier_name,
       oi.quantity,
       oi.unit_price,
       (oi.quantity * oi.unit_price) AS line_total
FROM orders o
JOIN customers cust ON o.customer_id = cust.customer_id
JOIN order_items oi ON o.order_id = oi.order_id
JOIN products p ON oi.product_id = p.product_id
JOIN categories cat ON p.category_id = cat.category_id
JOIN suppliers sup ON p.supplier_id = sup.supplier_id;
