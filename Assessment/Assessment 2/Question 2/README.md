# Assessment 2 — Question 2: Online Course Enrollment and Analytics Management System

SQL schema, sample dataset, analytical queries, view, index optimization, and ACID transaction scripts for `online_course_db`.

---

## Folder Structure

```text
Question 2/
├── README.md
├── QUERY_OUTPUT.txt
└── sql/
    ├── 01_schema_and_seed.sql
    ├── 02_queries_views_indexes.sql
    └── 03_transactions_and_crud.sql
```

---

## Criteria & Task Mapping (50 Marks)

| Evaluation Criteria | Marks | Implementation Details |
|---|---:|---|
| Table creation and database design | 8 | [01_schema_and_seed.sql](sql/01_schema_and_seed.sql): `Student`, `Course`, `Enrollment`, and `Payment` tables matching all specified columns/types with PKs, FKs (`fk_enroll_student`, `fk_enroll_course`, `fk_payment_enrollment`), `UNIQUE`, and `CHECK` constraints |
| Data insertion and CRUD operations | 7 | `12` students, `6` courses, `17` enrollments, `15` payments seeded; `INSERT` and `UPDATE` CRUD demonstrated in [03_transactions_and_crud.sql](sql/03_transactions_and_crud.sql) |
| Joins and subqueries | 10 | [02_queries_views_indexes.sql](sql/02_queries_views_indexes.sql): `INNER JOIN` + `IN (SELECT ... HAVING COUNT(*) > 1)` for multi-course students (`15` rows across `7` students); `LEFT JOIN` preserving all `12` students (`20` rows); unpaid enrollments check (`4` rows) |
| Aggregation and grouping | 8 | Course-wise report via `GROUP BY` + `COUNT()` (`6` courses), `HAVING COUNT(e.enrollment_id) > 3` (`2` courses), and `SUM(amount)` for successful payments (`13` payments = `203000.00`) |
| Views, indexes and constraints | 7 | `CREATE OR REPLACE VIEW vw_enrollment_payment_overview`; `CREATE INDEX idx_enrollment_status_date ON Enrollment (status, enrollment_date)` changing `EXPLAIN` from `tableScan` to `idx_enrollment_status_date`; `UNIQUE` & `CHECK` rules |
| Transactions and ACID implementation awareness | 5 | [03_transactions_and_crud.sql](sql/03_transactions_and_crud.sql): `ROLLBACK` restores `17` enrollments / `15` payments on failed enrollment; `COMMIT` persists `1019` + `5017` (`18` enrollments, updated revenue `212500.00`) |
| Query correctness and output | 5 | Verified end-to-end against H2 `MODE=MySQL` in [QUERY_OUTPUT.txt](QUERY_OUTPUT.txt) |

---

## Run in MySQL

```powershell
cd "Assessment\Assessment 2\Question 2"
mysql -u root -p < "sql\01_schema_and_seed.sql"
mysql -u root -p < "sql\02_queries_views_indexes.sql"
mysql -u root -p < "sql\03_transactions_and_crud.sql"
```
