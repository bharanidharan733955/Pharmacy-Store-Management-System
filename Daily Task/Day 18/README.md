# Day 18: Normalisation Workshop (`college_registrations` to 3NF + ER Diagram)

Step-by-step database normalisation of a flat `college_registrations` spreadsheet (`data/college_registrations_unnormalized.csv`) through **1NF → 2NF → 3NF**, verified with executable SQL DDL (`sql/schema_3nf.sql`) and an Entity-Relationship (ER) diagram.

---

## 1. Unnormalized Form (UNF / 0NF)

Sample rows from `data/college_registrations_unnormalized.csv`:

| reg_id | student_id | student_name | dept_code | dept_name | dept_hod | course_codes | course_titles | faculty_ids | faculty_names | course_fees | semester | total_fee_paid |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| REG-101 | STU-01 | Aarav Sharma | CSE | Computer Science | Dr. Kulkarni | `CS201, CS204` | `Data Structures, DBMS` | `FAC-11, FAC-14` | `Prof. Rao, Prof. Mehta` | `15000, 18000` | Fall-2026 | 33000 |
| REG-102 | STU-02 | Diya Nair | ECE | Electronics | Dr. Iyer | `EC101, CS201` | `Digital Logic, Data Structures` | `FAC-22, FAC-11` | `Prof. Nair, Prof. Rao` | `12000, 15000` | Fall-2026 | 27000 |

### Anomalies in UNF
- **Multi-valued cells**: `course_codes`, `course_titles`, `credits`, `faculty_ids`, `faculty_names`, `faculty_emails`, and `course_fees` pack multiple values into single cells.
- **Update anomaly**: Changing `Prof. Rao`'s email or `CSE`'s HOD requires updating every row mentioning them.
- **Insertion anomaly**: Cannot add a new course or faculty member unless a student registers for it.
- **Deletion anomaly**: Deleting `STU-02`'s registration removes the only record of `EC101` (`Digital Logic`) and `Prof. Nair`.

---

## 2. Step 1 — First Normal Form (1NF)

**Rule**: Eliminate repeating/multi-valued groups so every column holds a single atomic value and every row is uniquely identifiable.

- Split each comma-separated course/faculty/fee list into one row per `(student_id, course_code, semester)`.
- Remove derived `total_fee_paid` (computable via `SUM(fee_billed)`).
- **Composite Primary Key**: `(student_id, course_code, semester)`.

| student_id (PK) | course_code (PK) | semester (PK) | reg_id | student_name | student_email | dept_code | dept_name | dept_hod | course_title | credits | faculty_id | faculty_name | faculty_email | course_fee |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| STU-01 | CS201 | Fall-2026 | REG-101 | Aarav Sharma | aarav@college.edu | CSE | Computer Science | Dr. Kulkarni | Data Structures | 4 | FAC-11 | Prof. Rao | rao@college.edu | 15000 |
| STU-01 | CS204 | Fall-2026 | REG-101 | Aarav Sharma | aarav@college.edu | CSE | Computer Science | Dr. Kulkarni | DBMS | 4 | FAC-14 | Prof. Mehta | mehta@college.edu | 18000 |
| STU-02 | EC101 | Fall-2026 | REG-102 | Diya Nair | diya@college.edu | ECE | Electronics | Dr. Iyer | Digital Logic | 3 | FAC-22 | Prof. Nair | nair@college.edu | 12000 |
| STU-02 | CS201 | Fall-2026 | REG-102 | Diya Nair | diya@college.edu | ECE | Electronics | Dr. Iyer | Data Structures | 4 | FAC-11 | Prof. Rao | rao@college.edu | 15000 |

---

## 3. Step 2 — Second Normal Form (2NF)

**Rule**: Be in 1NF and remove **partial dependencies** (non-key attributes that depend on only part of the composite PK `(student_id, course_code, semester)`).

### Partial Dependencies Identified
1. `student_id -> student_name, student_email, dept_code, dept_name, dept_hod` (depends only on `student_id`).
2. `course_code -> course_title, credits, standard_fee, course_dept_code` (depends only on `course_code`).
3. `(course_code, semester) -> faculty_id, faculty_name, faculty_email` (depends on course + semester, not `student_id`).
4. `(student_id, course_code, semester) -> registration_id, fee_billed, registered_date` (full key dependency).

### Resulting 2NF Tables
- `students_2nf(student_id PK, student_name, student_email, dept_code, dept_name, dept_hod)`
- `courses_2nf(course_code PK, course_title, credits, standard_fee, dept_code)`
- `course_offerings_2nf(course_code PK, semester PK, faculty_id, faculty_name, faculty_email)`
- `registrations_2nf(student_id PK/FK, course_code PK/FK, semester PK/FK, registration_id, fee_billed, registered_date)`

---

## 4. Step 3 — Third Normal Form (3NF)

**Rule**: Be in 2NF and remove **transitive dependencies** (`A -> B -> C` where non-key `B` determines non-key `C`).

### Transitive Dependencies Identified
1. In `students_2nf`: `student_id -> dept_code -> dept_name, dept_hod`. Extract `departments`.
2. In `course_offerings_2nf`: `(course_code, semester) -> faculty_id -> faculty_name, faculty_email`. Extract `faculty`.
3. Separate payment records (`fee_payments`) from enrollment rows (`registrations`) so payment mode, status, and installments are tracked cleanly without repeating enrollment data.

### Final 3NF Schema (7 Tables)
1. **`departments`** (`dept_code` PK, `dept_name`, `hod_name`)
2. **`students`** (`student_id` PK, `student_name`, `student_email` UNIQUE, `dept_code` FK)
3. **`faculty`** (`faculty_id` PK, `faculty_name`, `faculty_email` UNIQUE, `dept_code` FK)
4. **`courses`** (`course_code` PK, `course_title`, `credits`, `standard_fee`, `dept_code` FK)
5. **`course_offerings`** (`offering_id` PK, `course_code` FK, `faculty_id` FK, `semester`, UNIQUE `(course_code, semester)`)
6. **`registrations`** (`registration_id` PK, `student_id` FK, `offering_id` FK, `fee_billed`, `registered_date`, UNIQUE `(student_id, offering_id)`)
7. **`fee_payments`** (`payment_id` PK, `registration_id` FK, `amount_paid`, `payment_mode`, `payment_status`, `paid_date`)

---

## 5. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    DEPARTMENTS ||--o{ STUDENTS : "enrolls"
    DEPARTMENTS ||--o{ FACULTY : "employs"
    DEPARTMENTS ||--o{ COURSES : "offers"
    COURSES ||--o{ COURSE_OFFERINGS : "scheduled in"
    FACULTY ||--o{ COURSE_OFFERINGS : "teaches"
    STUDENTS ||--o{ REGISTRATIONS : "makes"
    COURSE_OFFERINGS ||--o{ REGISTRATIONS : "receives"
    REGISTRATIONS ||--o{ FEE_PAYMENTS : "settled by"

    DEPARTMENTS {
        varchar dept_code PK
        varchar dept_name UK
        varchar hod_name
    }
    STUDENTS {
        varchar student_id PK
        varchar student_name
        varchar student_email UK
        varchar dept_code FK
    }
    FACULTY {
        varchar faculty_id PK
        varchar faculty_name
        varchar faculty_email UK
        varchar dept_code FK
    }
    COURSES {
        varchar course_code PK
        varchar course_title
        int credits
        decimal standard_fee
        varchar dept_code FK
    }
    COURSE_OFFERINGS {
        varchar offering_id PK
        varchar course_code FK
        varchar faculty_id FK
        varchar semester
    }
    REGISTRATIONS {
        varchar registration_id PK
        varchar student_id FK
        varchar offering_id FK
        decimal fee_billed
        date registered_date
    }
    FEE_PAYMENTS {
        varchar payment_id PK
        varchar registration_id FK
        decimal amount_paid
        varchar payment_mode
        varchar payment_status
        date paid_date
    }
```

### Text Summary of Relationships
```text
departments (1) ──< (N) students (1) ──< (N) registrations (1) ──< (N) fee_payments
departments (1) ──< (N) faculty  (1) ──< (N) course_offerings (1) ──< (N) registrations
departments (1) ──< (N) courses  (1) ──< (N) course_offerings
```

---

## 6. SQL Verification (`sql/schema_3nf.sql`)

Executed `sql/schema_3nf.sql` in H2 (`org.h2.tools.RunScript`) with `exit code 0`. The verification `JOIN` query reconstructed all 8 atomic student-course-faculty-fee rows from the 7 normalized tables.
