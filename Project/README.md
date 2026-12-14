# 💊 Pharmacy Store Management System

A full-stack **Pharmacy Store Management System** organized cleanly into two folders — **`backend/`** (Java 21 + Spring Boot 3.3.4 + Spring Data JPA + PostgreSQL + JWT) and **`frontend/`** (React 18 + Vite + Tailwind CSS).

---

## 📁 Folder Structure

```text
Project/
├── README.md
├── .gitignore
├── docs/
│   ├── postgres_setup.sql                       # PostgreSQL database creation script (pharmacy_db)
│   └── REQUIREMENTS_TRACEABILITY.md             # Requirements, API, security & test traceability matrix
│
├── backend/                                     # Standalone Spring Boot REST API + Core Domain Rules
│   ├── pom.xml                                  # Java 21, Spring Boot 3.3.4, PostgreSQL 42.7.15, JWT 0.12.5
│   ├── mvn.cmd / mvn.ps1                        # Maven wrapper helpers
│   └── src/
│       ├── main/
│       │   ├── java/com/pharmacy/
│       │   │   ├── core/                        # Core domain models, FEFO rules, discount strategies & exceptions
│       │   │   │   ├── exception/               # BusinessRuleException, ExpiredBatchException, InsufficientStockException, ...
│       │   │   │   ├── model/                   # Medicine, Supplier, Batch, Invoice, User, UserRole, ...
│       │   │   │   ├── service/                 # PharmacyService
│       │   │   │   └── strategy/                # DiscountStrategy implementations
│       │   │   └── web/                         # Spring Boot REST API & PostgreSQL JPA layer
│       │   │       ├── config/                  # SecurityConfig
│       │   │       ├── controller/              # Auth, Batch, Dashboard, Invoice, Medicine, Supplier controllers
│       │   │       ├── dto/                     # Request/Response & dashboard DTOs
│       │       │       ├── entity/                  # 6 JPA entities (users, medicines, suppliers, batches, purchase_logs, invoices)
│       │       │       ├── exception/               # GlobalExceptionHandler, ErrorResponse, FieldErrorDetail
│       │       │       ├── repository/              # 6 Spring Data JPA repositories
│       │       │       ├── security/                # JwtTokenProvider, JwtAuthenticationFilter, CorrelationIdFilter
│       │       │       ├── service/                 # PharmacyWebService (@Transactional business logic & seeding)
│       │       │       └── PharmacyWebApplication.java
│       │   └── resources/
│       │       ├── application.properties       # PostgreSQL datasource (pharmacy_db) & JWT configuration
│       │       └── application-h2.properties    # Optional H2 in-memory fallback (--spring.profiles.active=h2)
│       └── test/
│           ├── java/com/pharmacy/               # 43 JUnit 5 tests (28 core unit + 15 web/security integration)
│           └── resources/application.properties # Isolated test H2 (MODE=PostgreSQL) configuration
│
└── frontend/                                    # React 18 + Vite + Tailwind CSS SPA
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── components/                          # Layout (AppLayout, Sidebar, Navbar), common (ErrorBoundary, Modals)
        ├── context/                             # AuthContext, ToastContext
        ├── pages/                               # Login, Role Dashboards, Medicines, Suppliers, Purchases, Invoices, Expiry, Reports
        ├── services/                            # api.js (centralized REST client)
        └── test/                                # DashboardAndRules.test.jsx (9 Vitest tests)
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

### 2. Run Backend Tests & Package (`Project/backend`)
```powershell
cd "Project\backend"
.\mvn.ps1 test
.\mvn.ps1 package -DskipTests
```

### 3. Run Backend (`http://localhost:8080`) & Frontend (`http://localhost:5173`)
```powershell
# Terminal 1 (Backend)
java -jar "Project\backend\target\pharmacy-backend-1.0-SNAPSHOT.jar"

# Terminal 2 (Frontend)
npm --prefix "Project\frontend" run dev
```

### 4. Run Frontend Build & Tests (`Project/frontend`)
```powershell
npm --prefix "Project\frontend" test
npm --prefix "Project\frontend" run build
```
