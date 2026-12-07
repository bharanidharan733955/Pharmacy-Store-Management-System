# Day 19: MySQL Employees & Departments Queries + Safe Transactions

MySQL database script set covering `departments` (5 rows) and `employees` (30 rows), 12 filtering/sorting queries, and transaction-safe updates (`SQL_SAFE_UPDATES = 1`, `START TRANSACTION`, `SAVEPOINT`, `ROLLBACK`, `COMMIT`).

---

## Files

- `sql/01_schema_and_seed.sql`: Creates `company_hr_db`, `departments`, and `employees` with foreign keys and inserts 5 departments and 30 employees.
- `sql/02_filtering_and_sorting_queries.sql`: Answers 12 filtering and sorting questions.
- `sql/03_safe_transactions.sql`: Practises safe updates inside explicit transactions with `SELECT` previews, `ROLLBACK`, `SAVEPOINT`, `ROLLBACK TO SAVEPOINT`, and `COMMIT`.

---

## 12 Filtering & Sorting Questions Summary

| # | Question Focus | Observed Rows |
|---|---|---:|
| Q1 | Salary `BETWEEN 60000 AND 100000`, `ORDER BY salary DESC` | 15 |
| Q2 | `first_name LIKE 'A%'`, `ORDER BY first_name, last_name` | 9 |
| Q3 | `dept_id IN ('ENG', 'QA', 'PHARM')`, `ORDER BY dept_id, salary DESC` | 21 |
| Q4 | Top-level heads (`manager_id IS NULL`), `ORDER BY hire_date ASC` | 5 |
| Q5 | `(dept_id = 'FIN' OR dept_id = 'LOG') AND status = 'ACTIVE' AND salary >= 75000` | 5 |
| Q6 | `status <> 'INACTIVE' AND dept_id NOT IN ('LOG')`, `ORDER BY hire_date DESC` | 25 |
| Q7 | `hire_date BETWEEN '2022-01-01' AND '2024-12-31'`, `ORDER BY hire_date ASC` | 17 |
| Q8 | `job_title LIKE '%Lead%' OR job_title LIKE '%Manager%'` | 5 |
| Q9 | Top 5 active earners (`ORDER BY salary DESC, emp_id ASC LIMIT 5`) | 5 |
| Q10 | Salary rank 6–10 pagination (`LIMIT 5 OFFSET 5`) | 5 |
| Q11 | `JOIN departments` for `Engineering` with location sorted by `last_name, first_name` | 8 |
| Q12 | Projected 10% bonus for active staff earning `< 70000` | 6 |

---

## Safe Transactions Practised (`03_safe_transactions.sql`)

1. **Full `ROLLBACK` Drill**:
   - Enables `SET SQL_SAFE_UPDATES = 1;` so updates without key constraints are blocked.
   - Previews active `QA` staff with `SELECT` before modifying, applies a 15% raise by `emp_id`, inspects inside the transaction, and runs `ROLLBACK;` to restore original salaries (`135000.00`, `99000.00`, `81000.00`, `76000.00`, `55000.00`).
2. **`SAVEPOINT` & Selective `ROLLBACK TO SAVEPOINT`**:
   - Applies a 5% merit raise to `emp_id IN (1008, 1009)` (`86000 -> 90300`, `82000 -> 86100`) and creates `SAVEPOINT after_eng_merit_raise`.
   - Applies an accidental transfer/cut to `emp_id = 1028`, reverts only that change with `ROLLBACK TO SAVEPOINT after_eng_merit_raise` (restoring `1028` to `LOG` / `91000.00`), reactivates `emp_id = 1030`, verifies final state, and executes `COMMIT;`.

---

## How to Run in MySQL

```bash
mysql -u root -p < "sql/01_schema_and_seed.sql"
mysql -u root -p < "sql/02_filtering_and_sorting_queries.sql"
mysql -u root -p < "sql/03_safe_transactions.sql"
```
