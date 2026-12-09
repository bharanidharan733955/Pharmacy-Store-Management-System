# Day 21: Constraints, Composite Index (`EXPLAIN`), Reporting Views & Cascading Deletes

Extends yesterday's **Day 20** (`ecommerce_analytics_db`) database with strict domain/integrity constraints, negative data proofs, a composite index with before/after `EXPLAIN` plan comparison, reporting views, and transactional `ON DELETE CASCADE` testing.

---

## Files

- [sql/01_constraints_index_view.sql](sql/01_constraints_index_view.sql): Alters yesterday's schema to add 6 new named constraints (`CHECK` and `UNIQUE`), upgrades `fk_oi_order` to `ON DELETE CASCADE`, creates composite index `idx_orders_status_date (status, order_date)`, and defines reporting views `vw_category_sales_report` and `vw_order_line_details`.
- [sql/02_verify_constraints_explain_view_cascade.sql](sql/02_verify_constraints_explain_view_cascade.sql): Verification script containing the 10 negative constraint test cases, `EXPLAIN` plan query, view `SELECT` queries, and transactional cascading-delete verification (`START TRANSACTION ... DELETE ... ROLLBACK`).

---

## 1. Constraints Added & Proven Rejections (10/10 Rejected)

| # | Constraint | Rule Enforced | Bad Data Tested | Observed Result |
|---|---|---|---|---|
| 1 | `chk_orders_status` | `status IN ('PENDING','SHIPPED','DELIVERED','COMPLETED','CANCELLED')` | `status = 'REFUNDED'` | Rejected (`Check constraint violation`) |
| 2 | `chk_customers_email` | `email LIKE '%_@_%._%'` | `'not-an-email'` | Rejected (`Check constraint violation`) |
| 3 | `chk_suppliers_email` | `contact_email LIKE '%_@_%._%'` | `'invalid_mail'` | Rejected (`Check constraint violation`) |
| 4 | `chk_customers_signup_date` | `signup_date >= '2020-01-01'` | `'2015-05-01'` | Rejected (`Check constraint violation`) |
| 5 | `chk_employees_not_self_mgr` | `manager_id IS NULL OR manager_id <> emp_id` | `emp_id = 502, manager_id = 502` | Rejected (`Check constraint violation`) |
| 6 | `uq_order_items_order_prod` | `UNIQUE (order_id, product_id)` | Duplicate `(3001, 101)` | Rejected (`Unique index violation`) |
| 7 | `products` price check | `unit_price > 0` | `-50.00` | Rejected (`Check constraint violation`) |
| 8 | `order_items` qty check | `quantity > 0` | `0` | Rejected (`Check constraint violation`) |
| 9 | `fk_order_cust` | `FOREIGN KEY (customer_id)` | Non-existent `customer_id = 999` | Rejected (`Referential integrity violation`) |
| 10 | `customers.email` unique | `UNIQUE (email)` | Duplicate `'aarav.nair@shopmail.in'` | Rejected (`Unique index violation`) |

---

## 2. Composite Index & `EXPLAIN` Comparison

**Index Created:**
```sql
CREATE INDEX idx_orders_status_date ON orders (status, order_date);
```

**Target Query:**
```sql
EXPLAIN
SELECT order_id, customer_id, order_date, total_amount
FROM orders
WHERE status = 'DELIVERED'
  AND order_date >= '2026-10-01'
ORDER BY order_date DESC;
```

- **Before (`idx_orders_status_date` absent):** `/* public.orders.tableScan */` (full table scan over `orders`)
- **After (`idx_orders_status_date` created):** `/* public.idx_orders_status_date: status = 'DELIVERED' AND order_date >= DATE '2026-10-01' */` (composite index range scan matching leading equality column `status` + range column `order_date`)

---

## 3. Reporting Views (`vw_category_sales_report` & `vw_order_line_details`)

- `vw_category_sales_report`: Aggregates active orders (`status <> 'CANCELLED'`), units sold, total revenue, and average order value across all 5 categories (`Electronics` `33300.00` / `8325.00`, `Home & Kitchen` `18300.00` / `6100.00`, `Apparel` `6650.00` / `3325.00`, `Books` `2750.00` / `1375.00`, `Sports & Fitness` `0.00` / `0.00`).
- `vw_order_line_details`: Flattens order headers, customers, line items, products, categories, and suppliers (`16` active line items).

---

## 4. Cascading Delete Verification

1. **Before `ON DELETE CASCADE`:** `DELETE FROM orders WHERE order_id = 3001` failed with `Referential integrity constraint violation` on `fk_oi_order`.
2. **After upgrading `fk_oi_order` to `ON DELETE CASCADE`:**
   - Before delete: `orders(3001) = 1`, `order_items(3001) = 2`.
   - Executed `DELETE FROM orders WHERE order_id = 3001;` inside a transaction (`Deleted parent rows: 1`).
   - After cascade: `orders(3001) = 0`, `order_items(3001) = 0`.
   - Deleting a customer with orders (`customer_id = 202`) remained blocked by `fk_order_cust` (`RESTRICT`).
   - Executed `ROLLBACK;` to restore seed totals (`10` orders, `17` order items).

---

## How to Run in MySQL

```bash
mysql -u root -p < "../Day 20/sql/01_schema_and_seed.sql"
mysql -u root -p < "sql/01_constraints_index_view.sql"
mysql -u root -p < "sql/02_verify_constraints_explain_view_cascade.sql"
```
