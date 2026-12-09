USE ecommerce_analytics_db;

-- Q1 (LEFT JOIN + IS NULL): Find customers who have placed no orders at all.
SELECT c.customer_id, c.full_name, c.email, c.city, c.signup_date
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id ASC;

-- Q2 (LEFT JOIN + GROUP BY): Calculate total revenue and units sold per category (excluding CANCELLED orders).
SELECT c.category_id,
       c.category_name,
       COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN oi.quantity ELSE 0 END), 0) AS units_sold,
       COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN oi.quantity * oi.unit_price ELSE 0.00 END), 0.00) AS total_revenue
FROM categories c
LEFT JOIN products p ON c.category_id = p.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
LEFT JOIN orders o ON oi.order_id = o.order_id
GROUP BY c.category_id, c.category_name
ORDER BY total_revenue DESC, c.category_id ASC;

-- Q3 (GROUP BY + HAVING): Find categories whose average order spend is greater than X = 5000.00.
SELECT c.category_id,
       c.category_name,
       COUNT(DISTINCT o.order_id) AS order_count,
       SUM(oi.quantity * oi.unit_price) AS category_revenue,
       ROUND(SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id), 2) AS avg_order_value
FROM categories c
JOIN products p ON c.category_id = p.category_id
JOIN order_items oi ON p.product_id = oi.product_id
JOIN orders o ON oi.order_id = o.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY c.category_id, c.category_name
HAVING ROUND(SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id), 2) > 5000.00
ORDER BY avg_order_value DESC;

-- Q4 (SELF JOIN): List employee-manager reporting pairs (including top-level executives with no manager).
SELECT e.emp_id AS employee_id,
       e.full_name AS employee_name,
       e.role_title AS employee_role,
       e.department,
       m.emp_id AS manager_id,
       COALESCE(m.full_name, 'None (Top Executive)') AS manager_name,
       COALESCE(m.role_title, 'N/A') AS manager_role
FROM employees e
LEFT JOIN employees m ON e.manager_id = m.emp_id
ORDER BY e.emp_id ASC;

-- Q5 (UNION): Produce a unified directory of all products and suppliers.
SELECT 'PRODUCT' AS entity_type,
       p.product_id AS entity_id,
       p.product_name AS entity_name,
       c.category_name AS detail
FROM products p
JOIN categories c ON p.category_id = c.category_id
UNION
SELECT 'SUPPLIER' AS entity_type,
       s.supplier_id AS entity_id,
       s.supplier_name AS entity_name,
       s.city AS detail
FROM suppliers s
ORDER BY entity_type ASC, entity_name ASC;

-- Q6 (Multi-table JOIN + ORDER BY + LIMIT): Top 5 best-selling products by net revenue.
SELECT p.product_id,
       p.product_name,
       c.category_name,
       s.supplier_name,
       SUM(oi.quantity) AS units_sold,
       SUM(oi.quantity * oi.unit_price) AS net_revenue
FROM order_items oi
JOIN orders o ON oi.order_id = o.order_id
JOIN products p ON oi.product_id = p.product_id
JOIN categories c ON p.category_id = c.category_id
JOIN suppliers s ON p.supplier_id = s.supplier_id
WHERE o.status <> 'CANCELLED'
GROUP BY p.product_id, p.product_name, c.category_name, s.supplier_name
ORDER BY net_revenue DESC, p.product_id ASC
LIMIT 5;

-- Q7 (LEFT JOIN + COALESCE + GROUP BY): Customer Lifetime Value (CLV) for all customers.
SELECT c.customer_id,
       c.full_name,
       c.city,
       COUNT(CASE WHEN o.status <> 'CANCELLED' THEN o.order_id ELSE NULL END) AS active_orders,
       COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' THEN o.total_amount ELSE 0.00 END), 0.00) AS lifetime_spend
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.full_name, c.city
ORDER BY lifetime_spend DESC, c.customer_id ASC;

-- Q8 (JOIN + GROUP BY + HAVING): Suppliers with net revenue >= 10000.00 across at least 2 distinct orders.
SELECT s.supplier_id,
       s.supplier_name,
       COUNT(DISTINCT o.order_id) AS fulfilled_orders,
       SUM(oi.quantity * oi.unit_price) AS supplier_revenue
FROM suppliers s
JOIN products p ON s.supplier_id = p.supplier_id
JOIN order_items oi ON p.product_id = oi.product_id
JOIN orders o ON oi.order_id = o.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY s.supplier_id, s.supplier_name
HAVING SUM(oi.quantity * oi.unit_price) >= 10000.00
   AND COUNT(DISTINCT o.order_id) >= 2
ORDER BY supplier_revenue DESC;

-- Q9 (LEFT JOIN + IS NULL): Identify unsold (dead-stock) products that have never appeared in any order.
SELECT p.product_id,
       p.product_name,
       c.category_name,
       p.unit_price,
       p.stock_qty
FROM products p
JOIN categories c ON p.category_id = c.category_id
LEFT JOIN order_items oi ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL
ORDER BY p.product_id ASC;

-- Q10 (Date Aggregation + GROUP BY): Monthly active order count and net revenue trend.
SELECT YEAR(o.order_date) AS order_year,
       MONTH(o.order_date) AS order_month,
       COUNT(o.order_id) AS total_orders,
       SUM(o.total_amount) AS monthly_revenue,
       ROUND(AVG(o.total_amount), 2) AS avg_order_value
FROM orders o
WHERE o.status <> 'CANCELLED'
GROUP BY YEAR(o.order_date), MONTH(o.order_date)
ORDER BY order_year ASC, order_month ASC;
