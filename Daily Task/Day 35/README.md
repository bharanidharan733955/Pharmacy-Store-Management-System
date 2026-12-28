# Day 35 — Pair Code Review (Concept Mandate Rows 5–6)

> **Note:** Filed as **Day 35** (following Day 34; `Day 5` already exists).

## Review Rubric (Concept Mandate Rows 5–6)

| Row | Focus Area | Checklist Items |
| :--- | :--- | :--- |
| **5** | **SQL, Schema & Data Integrity** | 3NF normalization; appropriate data types (`DECIMAL`/`NUMERIC` for money, `DATE`/`TIMESTAMP`); PK/FK + `UNIQUE`/`CHECK` constraints; justified indexes; `@Transactional` atomicity (`COMMIT`/`ROLLBACK`); N+1 prevention (`JOIN FETCH` / batching). |
| **6** | **Spring Boot REST, DI, Validation & Errors** | Clean layer separation (`controller` / `service` / `repository` / `entity` / `dto`); Constructor DI (`private final`); RESTful URLs & status codes (`200`, `201 + Location`, `204`, `400`, `401`, `403`, `404`, `409`); `@Valid` Bean Validation on DTOs; centralized `@RestControllerAdvice` error handling; OpenAPI/Swagger documentation; no secrets committed. |

---

## Part A: Completed Self-Review (Pharmacy Store Management System)

- **Repository:** `Pharmacy-Store-Management-System` (`Project/backend`)
- **Primary Files Reviewed:**
  - `web/service/PharmacyWebService.java`
  - `web/exception/GlobalExceptionHandler.java`
  - `web/controller/MedicineController.java`, `InvoiceController.java`, `DashboardController.java`
  - `web/entity/InvoiceEntity.java`, `InvoiceItemEntity.java`, `BatchEntity.java`, `MedicineEntity.java`
  - `resources/db/migration/V1__add_invoice_items_and_gross_profit.sql`

### Findings
| # | Row | Status | Finding / Evidence | Suggested Improvement |
| :--- | :--- | :--- | :--- | :--- |
| 1 | 5 | **Pass** | 3NF schema with 12 tables; `invoice_items` uses `NUMERIC(12,2)`/`NUMERIC(12,4)` for money and snapshots historical `unit_selling_price` & `unit_cost_at_sale`. | Keep `BigDecimal` consistently on older `InvoiceEntity` `double` columns in a future migration. |
| 2 | 5 | **Pass** | Indexes defined on FKs and filter columns (`idx_invoice_items_invoice_id`, `idx_invoices_status`, `idx_batches_expiry_date`, `idx_purchase_logs_approval_status`). | Add `EXPLAIN` plan capture for the reports query on larger datasets. |
| 3 | 5 | **Pass** | `@Transactional` wraps multi-table billing, refund, partial-refund, and purchase-order receipt flows. | Extract reporting logic out of `PharmacyWebService` into a dedicated `ReportService` as it grows. |
| 4 | 6 | **Pass** | Constructor DI with `private final` fields across all controllers and `PharmacyWebService`. | None. |
| 5 | 6 | **Pass** | Centralized `@RestControllerAdvice` (`GlobalExceptionHandler`) returns structured `ErrorResponse` JSON with `correlationId` (`400`/`401`/`403`/`404`/`409`/`500`). | None. |
| 6 | 6 | **Pass** | OpenAPI/Swagger UI configured; server-side pagination on `/api/admin/audit/paged`, `/api/invoices/paged`, `/api/medicines/catalog/paged`. | Wire frontend pagination on Invoices and Medicines tables (already wired on Audit Logs). |

---

## Part B: Partner Repository Review (Fill In After Swap)

- **Partner Name:** `______________________`
- **Partner Repo URL:** `______________________`
- **Commit Reviewed:** `______________________`

| # | Row | Area | Pass / Needs Fix | Evidence (File & Line) | Actionable Comment |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | 5 | 3NF Schema & Data Types | `[ ] Pass  [ ] Fix` | | |
| 2 | 5 | Constraints & Indexes | `[ ] Pass  [ ] Fix` | | |
| 3 | 5 | Transactions (`@Transactional`) | `[ ] Pass  [ ] Fix` | | |
| 4 | 6 | Layering & DTO Separation | `[ ] Pass  [ ] Fix` | | |
| 5 | 6 | Constructor DI | `[ ] Pass  [ ] Fix` | | |
| 6 | 6 | `@Valid` & `@RestControllerAdvice` | `[ ] Pass  [ ] Fix` | | |
| 7 | 6 | REST Status Codes & Swagger | `[ ] Pass  [ ] Fix` | | |

### Summary Notes
- **Strengths observed:** `______________________`
- **Top 2 recommended fixes:** `______________________`
