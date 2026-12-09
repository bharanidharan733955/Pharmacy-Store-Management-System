# Day 20: E-Commerce Reporting SQL Queries (Joins, Aggregations, HAVING, Self Join, UNION)

MySQL e-commerce analytics database (`ecommerce_analytics_db`) and 10 SQL reporting queries covering `LEFT JOIN + IS NULL`, category revenue aggregations, `GROUP BY ... HAVING`, employee–manager `SELF JOIN`, `UNION`, multi-table joins, dead-stock detection, and monthly revenue trends.

---

## Files

- [sql/01_schema_and_seed.sql](sql/01_schema_and_seed.sql): Creates `ecommerce_analytics_db` with 7 normalized tables (`categories`, `suppliers`, `products`, `customers`, `orders`, `order_items`, `employees`) and seeds sample e-commerce data (5 categories, 5 suppliers, 12 products, 8 customers, 10 orders including 1 cancelled order, 17 order items, and 8 employees).
- [sql/02_reporting_queries.sql](sql/02_reporting_queries.sql): Answers all 10 e-commerce reporting questions.

---

## 10 Reporting Questions & Verified Results

| # | Question Focus | Key SQL Technique | Observed Rows |
|---|---|---|---:|
| Q1 | Customers with no orders | `LEFT JOIN ... WHERE o.order_id IS NULL` | 2 (`Vikramaditya Rao`, `Meera Krishnan`) |
| Q2 | Total revenue & units sold per category | `LEFT JOIN` + `SUM(CASE ...)` + `GROUP BY` | 5 (`Electronics` `33300.00` down to `Sports & Fitness` `0.00`) |
| Q3 | Categories with avg order spend `> 5000.00` | `GROUP BY` + `HAVING` | 2 (`Electronics` `8325.00`, `Home & Kitchen` `6100.00`) |
| Q4 | Employee–manager reporting pairs | `SELF JOIN` (`employees e LEFT JOIN employees m`) | 8 (top executive `Nandini Verma` + 7 reporting pairs) |
| Q5 | Unified list of all products and suppliers | `UNION` + `ORDER BY` | 17 (`12 PRODUCT` + `5 SUPPLIER`) |
| Q6 | Top 5 best-selling products by net revenue | Multi-table `JOIN` + `ORDER BY ... LIMIT 5` | 5 (`Stainless Steel Air Fryer` `15600.00` top) |
| Q7 | Customer Lifetime Value (CLV) for all customers | `LEFT JOIN` + `COALESCE` + `GROUP BY` | 8 (`Aarav Nair` `25800.00` top; `0.00` for dormant users) |
| Q8 | Suppliers with revenue `>= 10000.00` & `>= 2` orders | `JOIN` + `GROUP BY` + `HAVING` | 2 (`TechNova Wholesale` `33300.00`, `HomeCraft Traders` `18300.00`) |
| Q9 | Unsold / dead-stock products never ordered | `LEFT JOIN ... WHERE oi.order_item_id IS NULL` | 2 (`Adjustable Dumbbell Pair 20kg`, `TPE Yoga Mat 8mm`) |
| Q10 | Monthly order count and net revenue trend | `YEAR()` + `MONTH()` + `GROUP BY` | 3 (`Sep` `15700.00`, `Oct` `33650.00`, `Nov` `11650.00`) |

---

## How to Run in MySQL

```bash
mysql -u root -p < "sql/01_schema_and_seed.sql"
mysql -u root -p < "sql/02_reporting_queries.sql"
```
