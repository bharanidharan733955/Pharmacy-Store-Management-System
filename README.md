# Pharmacy Store Management System

A full-stack **Pharmacy Store Management System** built with **Java 21, Spring Boot 3, Spring Security (JWT), PostgreSQL, and React (Vite + Tailwind CSS)**. The system enforces role-based workflows for **Admin**, **Pharmacist**, and **Cashier**, including **FEFO (First-Expired, First-Out)** batch allocation, scheduled-drug prescription validation, procurement approvals, expiry/return workflows, **batch-wise Gross Profit (COGS) analytics**, and centralized audit logging.

---

## 1. Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 3.3.4 (Web, Data JPA, Security, Validation) |
| **Authentication** | Stateless JWT (`jjwt` 0.12.5) + BCrypt password hashing |
| **Database** | PostgreSQL (`pharmacy_db`, port `5432`) with H2 in-memory profile for tests |
| **API Docs** | OpenAPI 3 / Swagger UI (`springdoc-openapi-starter-webmvc-ui` 2.6.0) |
| **Frontend** | React 18, Vite 5, Tailwind CSS 3, Lucide React |
| **Testing** | JUnit 5 + Spring Boot MockMvc (Backend), Vitest + React Testing Library (Frontend) |

---

## 2. Repository Structure

```text
Pharmacy Store Management System/
├── Project/
│   ├── backend/
│   │   ├── pom.xml
│   │   └── src/
│   │       ├── main/java/com/pharmacy/
│   │       │   ├── core/                  # Framework-independent domain layer
│   │       │   │   ├── exception/         # Domain exceptions (ExpiredBatch, InsufficientStock, etc.)
│   │       │   │   ├── model/             # OOP domain models (Medicine, Batch, Invoice, User, etc.)
│   │       │   │   ├── service/           # Core domain services
│   │       │   │   └── strategy/          # Strategy Pattern (e.g., BulkPurchaseDiscountStrategy)
│   │       │   └── web/                   # Spring Boot API & persistence layer
│   │       │       ├── config/            # OpenAPI & Security config
│   │       │       ├── controller/        # 7 REST Controllers (Auth, Batch, Dashboard, Invoice, Medicine, StaffAndAudit, Supplier)
│   │       │       ├── dto/               # Request/Response DTOs with Bean Validation (@Valid)
│   │       │       ├── entity/            # 12 JPA @Entity tables
│   │       │       ├── exception/         # GlobalExceptionHandler (@RestControllerAdvice)
│   │       │       ├── repository/        # Spring Data JPA repositories
│   │       │       ├── security/          # JWT filter & token provider
│   │       │       └── service/           # PharmacyWebService (@Transactional orchestration)
│   │       └── resources/
│   │           ├── application.properties # PostgreSQL & JWT config
│   │           └── db/migration/V1__add_invoice_items_and_gross_profit.sql
│   └── frontend/
│       ├── package.json
│       └── src/
│           ├── components/                # Shared UI (StatCard, ErrorBoundary, AppLayout, etc.)
│           ├── context/                   # AuthContext, ToastContext
│           ├── pages/                     # Role dashboards, Catalog, POS, Purchases, Expiry, Reports, Staff, Audit Logs
│           ├── services/api.js            # Centralized REST client
│           └── test/                      # Vitest integration & business-rule tests
├── Assignment/                            # Assignments 1–6
└── Daily Task/                            # Daily Tasks (Days 1–28)
```

---

## 3. User Roles & Workflows

| Role | Default Credentials | Core Responsibilities |
| :--- | :--- | :--- |
| **ADMIN** (Store Director) | `admin` / `admin123` | Full dashboard, manage medicines (including `profitPercentage` & activate/deactivate), manage suppliers, create supplier Purchase Orders, authorize stock adjustments, move pharmacist-declared expired batches to return, cancel/refund/partial-refund invoices, view Gross Profit/COGS reports, manage staff accounts, view paginated Audit Logs. |
| **PHARMACIST** (Lead Pharmacist) | `pharmacist` / `pharma123` | Inventory & expiry dashboard, add/edit medicines, submit Purchase Requests to Admin, check off received Purchase Order items, declare expired batches, submit stock reconciliation/damage adjustments. |
| **CASHIER** (Chief Cashier) | `cashier` / `cashier123` | Cashier dashboard, read-only medicine catalog search, POS cart billing with automatic FEFO batch selection, GST calculation, prescription reference enforcement, printable receipts. |

---

## 4. Architecture & Engineering Highlights

### A. Layered OOP & Strategy Pattern (`com.pharmacy.core`)
- **Encapsulation & Abstraction:** Pure domain rules in `core` are decoupled from Spring/HTTP/JPA in `web`.
- **Strategy Pattern:** `core/strategy/` (e.g., `BulkPurchaseDiscountStrategy`) encapsulates interchangeable discount rules behind a shared interface.

### B. Constructor Dependency Injection
- Controllers (`DashboardController`, `MedicineController`, `InvoiceController`, etc.) and `PharmacyWebService` use **Constructor DI** with `private final` fields (no `@Autowired` field injection), guaranteeing immutability, non-null dependencies, fail-fast startup, and straightforward unit testing.

### C. Centralized Error Handling (`@RestControllerAdvice`)
- `GlobalExceptionHandler` intercepts domain and validation exceptions and returns a standardized `ErrorResponse` JSON (`status`, `error`, `errorCode`, `message`, `path`, `correlationId`, and `fieldErrors`):
  - `MethodArgumentNotValidException` / malformed JSON → **`400 Bad Request`**
  - `AuthenticationException` → **`401 Unauthorized`**
  - `AccessDeniedException` → **`403 Forbidden`**
  - `ResourceNotFoundException` → **`404 Not Found`**
  - `ExpiredBatchException` / `InvalidPrescriptionException` / `InsufficientStockException` / `BusinessRuleException` → **`409 Conflict`**
  - Unexpected errors → **`500 Internal Server Error`** (with `correlationId`, hiding internal stack traces)

### D. Atomic Transactions (`@Transactional`)
- Multi-step operations (FEFO stock deduction + `invoices` / `invoice_items` creation + `audit_logs`, or cancellations/partial refunds + stock restoration) execute inside `@Transactional` boundaries so any `RuntimeException` rolls back the entire operation atomically.

### E. Server-Side Pagination
- Implemented with Spring Data `Pageable` on:
  - `GET /api/admin/audit/paged` (wired to `AuditLogsPage.jsx` with `10` / `20` / `50` rows per page and Previous/Next controls)
  - `GET /api/invoices/paged`
  - `GET /api/medicines/catalog/paged`

---

## 5. Database Design (3NF PostgreSQL — `pharmacy_db`)

The database has **12 tables** organized across 4 logical zones:
1. **Auth & Audit:** `users`, `audit_logs`
2. **Catalog & Inventory:** `medicines`, `batches`, `stock_adjustments`
3. **Suppliers & Procurement:** `suppliers`, `purchase_requests`, `purchase_orders`, `purchase_order_items`, `purchase_logs`
4. **Billing & COGS Profit:** `invoices`, `invoice_items`

- **3NF Compliance:** Atomic attributes and child tables (`invoices → invoice_items`, `purchase_orders → purchase_order_items`), single-column primary keys (no partial dependencies), and master data stored once (`medicines`, `suppliers`, `users`) with indexed foreign-key references.
- **Intentional Financial Snapshots:** `invoice_items` preserves historical `unit_selling_price` and `unit_cost_at_sale` at sale time so updating a medicine's retail price or receiving future batches at a different cost never alters historical Gross Profit.
- **Clean JPA Relationships:** `@OneToMany(mappedBy = ..., cascade = CascadeType.ALL, orphanRemoval = true)` on parent entities and `@ManyToOne(fetch = FetchType.LAZY)` on child entities with bidirectional `addItem(...)` helpers.
- **Migration Script:** [V1__add_invoice_items_and_gross_profit.sql](Project/backend/src/main/resources/db/migration/V1__add_invoice_items_and_gross_profit.sql).

---

## 6. Batch-wise Gross Profit & COGS Analytics

Instead of subtracting total purchase spend from revenue (which miscounts unsold stock), Gross Profit is calculated using `BigDecimal` (`RoundingMode.HALF_UP`) from actual sold batch costs:

- **Net Sales (excl. GST):** Sum of `(net_subtotal - refunded_subtotal)` for `PAID` and `PARTIALLY_REFUNDED` invoices (`CANCELLED` and `REFUNDED` are excluded; GST is excluded).
- **COGS:** Sum of `(quantity - returned_quantity) * unit_cost_at_sale` per dispensed batch.
- **Gross Profit:** `totalNetSales - totalCOGS`
- **Gross Margin %:** `(grossProfit / totalNetSales) * 100`
- **Missing Cost Safety:** Records without an approved historical batch purchase cost are flagged via `missingCostRecordsCount` and `costMissing: true` instead of assuming zero cost.
- **API & UI:** `GET /api/dashboard/reports` (supports `startDate`, `endDate`, `category`, `medicineId`) powers `ReportsPage.jsx` with 4 KPI cards (**Gross Profit**, **Gross Margin %**, **Net Sales**, **Cost of Goods Sold**), 4 charts (**Daily**, **Monthly**, **By Medicine**, **By Category**), and a **Medicine-wise Gross Profit Breakdown** table.

---

## 7. Running & Testing the Project

### Prerequisites
- Java 21, Maven 3.9+, Node.js 18+, PostgreSQL (`pharmacy_db` on `localhost:5432`, configured in `Project/backend/src/main/resources/application.properties`).

### Start Backend (`http://localhost:8080`)
```powershell
cd Project\backend
mvn clean package -DskipTests
java -jar target/pharmacy-backend-1.0-SNAPSHOT.jar
```
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`

### Start Frontend (`http://localhost:5173`)
```powershell
cd Project\frontend
npm install
npm run dev
```

### Run Automated Tests
- **Backend (`mvn -o -f "Project\backend\pom.xml" test`):** 62 tests passing (`GrossProfitAnalyticsTest`, `BusinessRuleBillingTest`, `SecurityAndExceptionHandlingTest`, and core unit tests).
- **Frontend (`npm --prefix "Project\frontend" test`):** 24 Vitest tests passing in `src/test/DashboardAndRules.test.jsx`.
- **Frontend Production Build (`npm --prefix "Project\frontend" run build`):** Builds cleanly to `Project/frontend/dist`.
