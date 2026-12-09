# Assignment 5 — SQL and Database

SQL schema design, seed data, filtering/join/aggregation queries, and `COMMIT`/`ROLLBACK` transaction demonstrations for `assignment5_student_db`.

---

## Files

- [sql/01_schema_and_seed.sql](sql/01_schema_and_seed.sql): Creates `Student`, `Course`, and `Enrollment` tables with primary keys, foreign keys (`fk_enroll_student`, `fk_enroll_course`), `CHECK`, and `UNIQUE` constraints, and inserts `12` students, `6` courses, and `18` enrollments.
- [sql/02_queries_and_reports.sql](sql/02_queries_and_reports.sql): Runs `WHERE`, `IN`, `BETWEEN`, and `LIKE` queries, `INNER JOIN` and `LEFT JOIN` student–course queries, and `GROUP BY` + `HAVING` + `COUNT` + `AVG` course-wise reports.
- [sql/03_transactions_commit_rollback.sql](sql/03_transactions_commit_rollback.sql): Demonstrates explicit transactions with `ROLLBACK` (restoring `enrollment_id = 1017` to marks `58` and reverting `1019`) and `COMMIT` (permanently persisting `enrollment_id = 1020`, raising total rows from `18` to `19`).
- [QUERY_OUTPUT.txt](QUERY_OUTPUT.txt): Full captured query output across all scripts.

---

## Verified Summary

| Requirement | Focus | Verified Result |
|---|---|---|
| 1 & 2 | `Student`, `Course`, `Enrollment` schema + seed | `12` students (`101`–`112`), `6` courses (`201`–`206`), `18` initial enrollments |
| 3 | `WHERE`, `IN`, `BETWEEN`, `LIKE` queries | `2` (`WHERE`), `6` (`IN`), `11` (`BETWEEN`), `4` + `2` (`LIKE`) rows |
| 4 | `INNER JOIN` and `LEFT JOIN` | `18` enrolled rows (`INNER JOIN`), `20` rows (`LEFT JOIN`, preserving unenrolled students `111`, `112`) |
| 5 | `GROUP BY`, `HAVING`, `COUNT`, `AVG` course-wise report | `6` total courses; `3` courses matching `COUNT >= 3 AND AVG >= 80.00` (`DS210` `86.67`, `CS304` `86.2`, `IT220` `84.0`) |
| 6 | `START TRANSACTION`, `ROLLBACK`, `COMMIT` | `ROLLBACK` restored `18` rows; `COMMIT` persisted `1020` (`19` rows) |

---

## Normalization Explanation (1NF to 3NF)

The schema separates `Student`, `Course`, and `Enrollment` instead of storing repeated student and course details inside one flat registration table:

1. **First Normal Form (1NF):** Every column holds atomic values (`full_name`, `course_code`, `marks`), each row is uniquely identified by a primary key (`student_id`, `course_id`, `enrollment_id`), and multi-valued course enrollments per student are split into separate rows in `Enrollment`.
2. **Second Normal Form (2NF):** Many-to-many student–course relationships live in the junction table `Enrollment` (`uq_student_course` on `(student_id, course_id)`). Student attributes (`full_name`, `email`, `gpa`) depend only on `student_id`, and course attributes (`course_name`, `credits`, `instructor_name`, `fee`) depend only on `course_id`—eliminating partial dependencies and update anomalies.
3. **Third Normal Form (3NF):** Non-key attributes in `Student`, `Course`, and `Enrollment` depend directly on their own table's primary key (`student_id`, `course_id`, `enrollment_id`), with foreign keys (`fk_enroll_student`, `fk_enroll_course`) enforcing referential integrity rather than duplicating instructor or student details across enrollment rows.

---

## Transaction Behavior Explanation (`COMMIT` & `ROLLBACK`)

A database transaction groups one or more SQL statements into a single **atomic** unit of work (ACID): either all changes become permanent together, or none do.

- **`START TRANSACTION`:** Begins an explicit transaction block where subsequent `INSERT` / `UPDATE` changes are staged in the current session rather than permanently committed.
- **`ROLLBACK` (Undoing uncommitted changes):** In `03_transactions_commit_rollback.sql`, `enrollment_id = 1017` was temporarily updated (`marks` `58` -> `99`, `grade` `'D'` -> `'A+'`) and `1019` was inserted inside `START TRANSACTION`. Querying within the session showed both changes, and executing `ROLLBACK;` discarded them completely—restoring `1017` (`marks = 58`, `grade = 'D'`) and returning the row count to `18`.
- **`COMMIT` (Making changes permanent):** Inserting `enrollment_id = 1020` inside `START TRANSACTION` followed by `COMMIT;` permanently flushed the new row to the database (`19` total enrollments), surviving beyond the transaction boundary.

---

## How to Run in MySQL

```powershell
cd "Assignment\Assignment 5"
mysql -u root -p < "sql\01_schema_and_seed.sql"
mysql -u root -p < "sql\02_queries_and_reports.sql"
mysql -u root -p < "sql\03_transactions_commit_rollback.sql"
```
