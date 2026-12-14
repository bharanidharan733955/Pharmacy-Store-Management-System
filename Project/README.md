# 💊 Pharmacy Store Management System (Full-Stack Multi-Module Project)

A full-stack **Pharmacy Store Management System** built with **Java 21**, **Spring Boot 3.3.4**, **Spring Data JPA**, **PostgreSQL**, **Spring Security (JWT)**, and **React 18 + Tailwind CSS**.

---

## 📁 Project Folder Structure

```text
Project/
├── pom.xml                                  # Multi-module Maven parent POM (Java 21, Spring Boot 3.3.4 BOM)
├── mvn.cmd / mvn.ps1                        # Maven wrapper helpers
├── README.md
├── docs/
│   ├── postgres_setup.sql                   # PostgreSQL database creation script (pharmacy_db)
│   └── REQUIREMENTS_TRACEABILITY.md         # Requirements, API, security & test traceability matrix
│
├── pharmacy-core/                           # Core domain models, FEFO rules, discount strategies & unit tests
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/pharmacy/core/
│       │   ├── exception/                   # BusinessRuleException, ExpiredBatchException, InsufficientStockException, ...
│       │   ├── model/                       # Medicine, Supplier, Batch, Invoice, User, UserRole, ...
│       │   ├── service/                     # PharmacyService (FEFO core business logic)
│       │   └── strategy/                    # DiscountStrategy implementations
│       └── test/java/com/pharmacy/core/     # 28 JUnit 5 domain unit tests
│
├── pharmacy-cli/                            # Interactive console CLI application (FR-1 to FR-10)
│   ├── pom.xml
│   └── src/main/java/com/pharmacy/cli/
│       ├── Main.java
│       └── PharmacyConsoleApp.java
│
├── pharmacy-web/                            # Spring Boot REST API, Security, JPA Persistence & Integration Tests
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/pharmacy/web/
│       │   ├── controller/                  # AuthController, BatchController, DashboardController, InvoiceController, MedicineController, SupplierController
│       │   ├── entity/                      # UserAccountEntity, MedicineEntity, SupplierEntity, BatchEntity, PurchaseLogEntity, InvoiceEntity
│       │   ├── repository/                  # Spring Data JPA repositories (6 interfaces)
│       │   ├── service/                     # PharmacyWebService (@Transactional business logic & seeding)
│       │   ├── dto/                         # Request/Response & role dashboard DTOs
│       │   ├── exception/                   # GlobalExceptionHandler, ErrorResponse, FieldErrorDetail
│       │   ├── config/                      # SecurityConfig
│       │   ├── security/                    # JwtTokenProvider, JwtAuthenticationFilter, CorrelationIdFilter, Auth handlers
│       │   └── PharmacyWebApplication.java  # Spring Boot entry point
│       ├── main/resources/
│       │   ├── application.properties       # PostgreSQL datasource (pharmacy_db) & JWT configuration
│       │   └── application-h2.properties    # Optional in-memory H2 fallback (--spring.profiles.active=h2)
│       └── test/
│           ├── java/com/pharmacy/web/       # BusinessRuleBillingTest, SecurityAndExceptionHandlingTest (15 tests)
│           └── resources/application.properties
│
└── pharmacy-frontend/                       # React 18 + Vite + Tailwind CSS SPA
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── components/                      # Layout (AppLayout, Sidebar, Navbar), common (ErrorBoundary, StatusBadge, Modals)
        ├── context/                         # AuthContext, ToastContext
        ├── pages/                           # Login, Admin/Pharmacist/Cashier Dashboards, Medicines, Suppliers, Purchases, Invoices, Expiry, Reports
        ├── services/                        # api.js (centralized REST client)
        └── test/                            # DashboardAndRules.test.jsx (9 Vitest tests)
```

---

## 👥 Roles & Demo Credentials

| Role | Username | Password | Scope |
|---|---|---|---|
| `ADMIN` | `admin` | `admin123` | Full catalog, suppliers, staff dashboards, reports & billing |
| `PHARMACIST` | `pharmacist` | `pharma123` | Medicine catalog, purchase intake, FEFO inventory, expiry quarantine & billing |
| `CASHIER` | `cashier` | `cashier123` | Cashier dashboard, medicine search, POS billing & invoices |

---

## 🛠️ Build, Test & Run

### 1. Create PostgreSQL Database (one-time)
```powershell
& "C:\Program Files\PostgreSQL\19\bin\psql.exe" -U postgres -f "Project\docs\postgres_setup.sql"
```

### 2. Build & Run All Backend Tests
```powershell
cd Project
.\mvn.ps1 test
.\mvn.ps1 package -DskipTests
```

### 3. Run Backend (`http://localhost:8080`) & Frontend (`http://localhost:5173`)
```powershell
# Terminal 1 (Backend)
$env:DB_PASSWORD = "your_postgres_password"
java -jar "Project\pharmacy-web\target\pharmacy-web-1.0-SNAPSHOT.jar"

# Terminal 2 (Frontend)
npm --prefix "Project\pharmacy-frontend" run dev
```

### 4. Run Frontend Tests
```powershell
npm --prefix "Project\pharmacy-frontend" test
```
