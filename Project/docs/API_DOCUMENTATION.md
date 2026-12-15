# Pharmacy Store Management System — Backend REST API Documentation

**Base URL (Direct Backend):** `http://localhost:8080`  
**Base URL (Via Vite Dev Proxy):** `http://localhost:5173` *(forwards `/api/*` to `http://localhost:8080`)*  
**Swagger UI:** `http://localhost:8080/swagger-ui.html`  
**OpenAPI JSON Spec:** `http://localhost:8080/v3/api-docs`  
**Authentication:** Bearer JWT (`Authorization: Bearer <token>`)

---

## Authentication & Seed Accounts

| Role | Username | Password | Scope Summary |
| :--- | :--- | :--- | :--- |
| `ADMIN` | `admin` | `admin123` | Full catalog/supplier/staff management, supplier ordering, vendor returns, reports, audit logs, invoice cancel/refund |
| `PHARMACIST` | `pharmacist` | `pharma123` | Catalog add/edit, purchase requests, PO receipt checklist verification, batch expiry declaration/quarantine, stock adjustments, billing |
| `CASHIER` | `cashier` | `cashier123` | Read-only catalog, POS cart billing, sales invoices & receipts |

---

## 1. Authentication (`/api/auth`)

### `POST /api/auth/login`
- **Access:** Public
- **Request Body:**
  ```json
  {
    "username": "admin",
    "password": "admin123"
  }
  ```
- **Response (`200 OK`):**
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "admin",
    "role": "ADMIN",
    "fullName": "Dr. Alice Morgan (Store Director)",
    "permissions": ["MEDICINE_MANAGE", "SUPPLIER_MANAGE", "STAFF_MANAGE", "REPORTS_VIEW", "AUDIT_VIEW", "BILLING_ACCESS", "INVOICE_CANCEL_REFUND"]
  }
  ```

### `GET /api/auth/me`
- **Access:** Authenticated (`ADMIN`, `PHARMACIST`, `CASHIER`)
- **Response (`200 OK`):** Returns current authenticated user details (`username`, `role`, `fullName`, `permissions`).

---

## 2. Dashboards & Reports (`/api/dashboard`)

| Method | Endpoint | Access | Parameters | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard/admin` | `ADMIN` | — | Total active medicines, suppliers, saleable stock, valuation, low-stock count, 30-day expiring count, pending approvals, today's revenue/invoices |
| `GET` | `/api/dashboard/pharmacist` | `PHARMACIST`, `ADMIN` | `?threshold=20` *(optional, default `20`)* | Live catalog stock snapshot, low-stock alerts, reorder suggestions, FEFO active batches, 30-day expiring batches, expired/quarantined batches (excluding `MOVED_TO_RETURN`), waiting/recent POs, pending request count |
| `GET` | `/api/dashboard/cashier` | `CASHIER` | — | Today's revenue, today's invoice count, recent counter invoices, quick search medicines |
| `GET` | `/api/dashboard/reports` | `ADMIN` | — | Reconciled revenue, subtotal, GST collected, cancelled/refunded totals, approved purchase spend, stock valuation, category stock & valuation, payment breakdown, full logs |

---

## 3. Medicines Catalog (`/api/medicines`)

| Method | Endpoint | Access | Parameters / Body | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/medicines` | Authenticated | — | List active medicines |
| `GET` | `/api/medicines/catalog` | Authenticated | `?includeInactive=false` | Detailed catalog including `saleableStock`, `gstPercent`, `reorderLevel`, `active` |
| `GET` | `/api/medicines/catalog/paged` | Authenticated | `?includeInactive=false&page=0&size=10` | Paginated medicine catalog (`Page<Map>`) |
| `GET` | `/api/medicines/{id}` | Authenticated | Path: `id` *(e.g. `M101`)* | Get single medicine by ID |
| `POST` | `/api/medicines` | `ADMIN`, `PHARMACIST` | JSON body *(see below)* | Create new medicine (`201 Created`) |
| `PUT` | `/api/medicines/{id}` | `ADMIN`, `PHARMACIST` | Path: `id`, JSON body | Update existing medicine details |
| `PATCH` | `/api/medicines/{id}/deactivate` | `ADMIN` | Path: `id` | Deactivate a medicine SKU |
| `PATCH` | `/api/medicines/{id}/activate` | `ADMIN` | Path: `id` | Reactivate a medicine SKU |

**Create / Update Medicine Request Body:**
```json
{
  "id": "M107",
  "name": "Azithromycin 500mg",
  "category": "Antibiotic",
  "unitPrice": 85.00,
  "requiresPrescription": true,
  "gstPercent": 12.0,
  "reorderLevel": 25
}
```
*(Required: `name`, `category`, `unitPrice >= 0`.)*

---

## 4. Suppliers (`/api/suppliers`)

| Method | Endpoint | Access | Parameters / Body | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/suppliers` | `ADMIN`, `PHARMACIST` | — | List active suppliers |
| `GET` | `/api/suppliers/directory` | `ADMIN`, `PHARMACIST` | `?includeInactive=false` | Supplier directory with active status |
| `GET` | `/api/suppliers/{id}` | `ADMIN`, `PHARMACIST` | Path: `id` *(e.g. `S101`)* | Get single supplier by ID |
| `GET` | `/api/suppliers/{id}/history` | `ADMIN` | Path: `id` | Get supplier purchase count, total spend, and purchase history |
| `POST` | `/api/suppliers` | `ADMIN` | JSON body *(see below)* | Register a new supplier (`201 Created`) |
| `PUT` | `/api/suppliers/{id}` | `ADMIN` | Path: `id`, JSON body | Update supplier details |
| `PATCH` | `/api/suppliers/{id}/deactivate` | `ADMIN` | Path: `id` | Deactivate supplier |
| `PATCH` | `/api/suppliers/{id}/activate` | `ADMIN` | Path: `id` | Reactivate supplier |

**Create / Update Supplier Request Body:**
```json
{
  "id": "S103",
  "name": "Cipla Healthcare Dist",
  "contactPerson": "Vikram Nair",
  "phone": "+91 9811122334"
}
```
*(Required: `name`, `contactPerson`, `phone`.)*

---

## 5. Batches, Purchase Requests, Purchase Orders, Expiry & Adjustments (`/api/batches`)

### 5.1 Batch Inventory
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/batches` | `PHARMACIST`, `ADMIN` | List all batch models |
| `GET` | `/api/batches/detailed` | `PHARMACIST`, `ADMIN` | List detailed batch records sorted by expiry date (includes `expiryDisposition`, `declaredExpiredBy`, `returnedBy`, `returnedQuantity`) |
| `GET` | `/api/batches/medicine/{medicineId}` | `PHARMACIST`, `ADMIN` | List all batches for a specific medicine |

### 5.2 Direct Purchase Logs
| Method | Endpoint | Access | Body / Query | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/batches/purchases` | `PHARMACIST`, `ADMIN` | — | List incoming purchase records |
| `POST` | `/api/batches/purchase` | `PHARMACIST`, `ADMIN` | JSON *(see below)* | Record incoming purchase directly (`201 Created`) |
| `POST` | `/api/batches/purchases/{purchaseId}/approve` | `ADMIN` | `?approved=true` | Approve or reject a `PENDING_APPROVAL` purchase |

**Record Purchase Body:**
```json
{
  "supplierId": "S101",
  "medicineId": "M101",
  "batchNumber": "B2026-Z1",
  "quantity": 100,
  "expiryDate": "2027-06-30",
  "unitCost": 11.25,
  "requiresApproval": false
}
```

### 5.3 Purchase Requests (Pharmacist -> Admin)
| Method | Endpoint | Access | Body / Query | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/batches/purchase-requests` | `ADMIN`, `PHARMACIST` | — | List medicine purchase requests (`PENDING_ORDER`, `ORDERED`, `REJECTED`) |
| `POST` | `/api/batches/purchase-requests` | `PHARMACIST` | JSON *(see below)* | Submit medicine replenishment request to Admin (`201 Created`) |
| `POST` | `/api/batches/purchase-requests/{requestId}/reject` | `ADMIN` | `?reason=...` | Reject a pending purchase request |

**Create Purchase Request Body:**
```json
{
  "medicineId": "M101",
  "quantity": 60,
  "reason": "Low shelf stock"
}
```

### 5.4 Purchase Orders & Receipt Verification (Admin Orders -> Pharmacist Verifies)
| Method | Endpoint | Access | Body | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/batches/purchase-orders` | `ADMIN`, `PHARMACIST` | — | List supplier purchase orders and item checklist progress |
| `POST` | `/api/batches/purchase-orders` | `ADMIN` | JSON *(see below)* | Create supplier purchase order in `WAITING` state; links `requestId` to `ORDERED` if supplied (`201 Created`) |
| `PATCH` | `/api/batches/purchase-orders/{orderId}/items/{itemId}/receive` | `PHARMACIST` | JSON *(see below)* | Toggle received checkbox for an order item, optionally setting custom `batchNumber`, `expiryDate`, `unitCost` |
| `POST` | `/api/batches/purchase-orders/{orderId}/confirm-received` | `PHARMACIST` | — | Confirm receipt after all items are checked and mark PO `RECEIVED` |

**Create Purchase Order Body:**
```json
{
  "supplierId": "S101",
  "requestId": "REQ-1001",
  "items": [
    {
      "medicineId": "M103",
      "quantity": 60,
      "unitCost": 8.50
    }
  ]
}
```

**Toggle Order Item Receipt Body:**
```json
{
  "received": true,
  "batchNumber": "B-CUSTOM-01",
  "expiryDate": "2027-12-31",
  "unitCost": 8.50
}
```
*(Optional fields: only `"received": true` or `false` is required; omitting `batchNumber` / `expiryDate` auto-generates them.)*

### 5.5 Expiry & Quarantine Workflow
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/batches/expired` | `PHARMACIST`, `ADMIN` | List expired batches with `quantity > 0` not moved to return |
| `GET` | `/api/batches/quarantined` | `PHARMACIST`, `ADMIN` | List quarantined batches not moved to return |
| `POST` | `/api/batches/quarantine` | `PHARMACIST` | Quarantine all un-quarantined expired batches and mark `DECLARED_EXPIRED` |
| `POST` | `/api/batches/{batchNumber}/declare-expired` | `PHARMACIST` | Declare a specific batch expired and quarantine it (`DECLARED_EXPIRED`) |
| `POST` | `/api/batches/{batchNumber}/move-to-return` | `ADMIN` | Move a pharmacist-declared batch to vendor return (`MOVED_TO_RETURN`, sets `quantity = 0`) |

### 5.6 Stock Adjustments & Reconciliation
| Method | Endpoint | Access | Body / Query | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/batches/adjustments` | `PHARMACIST`, `ADMIN` | — | List stock reconciliation, damaged, and returned adjustment logs |
| `POST` | `/api/batches/adjustments` | `PHARMACIST`, `ADMIN` | JSON *(see below)* | Record adjustment (`DAMAGED`, `RETURNED`, `RECONCILE`, `MANUAL_ADJUSTMENT`). `ADMIN` applies immediately; `PHARMACIST` creates `PENDING` request (`201 Created`) |
| `POST` | `/api/batches/adjustments/{adjustmentId}/authorize` | `ADMIN` | `?approved=true` | Approve or reject a `PENDING` adjustment |

**Stock Adjustment Body:**
```json
{
  "batchNumber": "B2026-A",
  "adjustmentType": "DAMAGED",
  "quantityDelta": -5,
  "reason": "Blister strip damaged in storage"
}
```

---

## 6. Sales Invoices & POS Billing (`/api/invoices`)

| Method | Endpoint | Access | Body / Query | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/invoices` | `CASHIER`, `PHARMACIST`, `ADMIN` | — | List summary invoices |
| `GET` | `/api/invoices/details` | `CASHIER`, `PHARMACIST`, `ADMIN` | — | List full invoice records with GST, subtotal, payment method, and status |
| `GET` | `/api/invoices/paged` | `CASHIER`, `PHARMACIST`, `ADMIN` | `?page=0&size=10` | Paginated detailed invoices ordered newest first |
| `GET` | `/api/invoices/{id}` | `CASHIER`, `PHARMACIST`, `ADMIN` | Path: `id` *(e.g. `INV-1001`)* | Get single invoice |
| `POST` | `/api/invoices` | `CASHIER`, `PHARMACIST`, `ADMIN` | JSON *(see below)* | Create single-item invoice using FEFO allocation (`201 Created`) |
| `POST` | `/api/invoices/cart` | `CASHIER`, `PHARMACIST`, `ADMIN` | JSON *(see below)* | Create multi-item POS cart invoice with GST & payment method (`201 Created`) |
| `POST` | `/api/invoices/{id}/cancel` | `ADMIN` | `?reason=...` | Cancel a `PAID` invoice and restore batch stock |
| `POST` | `/api/invoices/{id}/refund` | `ADMIN` | `?reason=...` | Refund a `PAID` invoice and restore batch stock |

**Single-Item Invoice Body (`POST /api/invoices`):**
```json
{
  "medicineId": "M102",
  "quantity": 5,
  "prescriptionReference": "RX-2026-101",
  "batchNumber": ""
}
```
*(Omit or leave `batchNumber` empty for automatic FEFO selection; `prescriptionReference` is mandatory if `requiresPrescription == true`.)*

**Cart Invoice Body (`POST /api/invoices/cart`):**
```json
{
  "items": [
    { "medicineId": "M101", "quantity": 2 },
    { "medicineId": "M102", "quantity": 1 }
  ],
  "prescriptionReference": "RX-2026-101",
  "paymentMethod": "UPI"
}
```
*(Supported payment methods in UI: `CASH`, `CARD`, `UPI`, `INSURANCE`.)*

---

## 7. Staff Management & Audit Logs (`/api/admin`) — `ADMIN` only

| Method | Endpoint | Access | Parameters / Body | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/staff` | `ADMIN` | — | List all staff accounts |
| `POST` | `/api/admin/staff` | `ADMIN` | JSON *(see below)* | Create staff user (`ADMIN`, `PHARMACIST`, or `CASHIER`) (`201 Created`) |
| `PATCH` | `/api/admin/staff/{username}/role` | `ADMIN` | Path: `username`, `?role=PHARMACIST` | Reassign role & permissions |
| `PATCH` | `/api/admin/staff/{username}/status` | `ADMIN` | Path: `username`, `?active=false` | Activate or deactivate staff account |
| `GET` | `/api/admin/staff/{username}/activity` | `ADMIN` | Path: `username` | View audit trail entries for a specific user |
| `GET` | `/api/admin/audit` | `ADMIN` | — | View system-wide audit logs ordered newest-first |
| `GET` | `/api/admin/audit/paged` | `ADMIN` | `?page=0&size=20` | Paginated system audit logs ordered newest-first |

**Create Staff Body (`POST /api/admin/staff`):**
```json
{
  "username": "cashier2",
  "password": "password123",
  "fullName": "Rahul Verma",
  "role": "CASHIER"
}
```

---

## 8. Standard Error Responses

All failed requests return structured JSON from `GlobalExceptionHandler` with a `correlationId`:

```json
{
  "timestamp": "2026-12-15T07:43:04.597690Z",
  "status": 409,
  "error": "Conflict",
  "errorCode": "EXPIRED_BATCH",
  "message": "Cannot dispense expired medicine...",
  "path": "/api/invoices",
  "correlationId": "473743f0-0252-4d8f-a632-eb9b231c18c0"
}
```

| HTTP Status | `errorCode` | Trigger |
| :--- | :--- | :--- |
| `400 Bad Request` | `VALIDATION_FAILED` | Bean validation failure (`fieldErrors` array included) |
| `400 Bad Request` | `BAD_REQUEST` | Empty/malformed JSON body or invalid parameter type |
| `401 Unauthorized` | `UNAUTHORIZED` | Missing, expired, or invalid JWT / bad login credentials |
| `403 Forbidden` | `FORBIDDEN` | Authenticated user lacks required role |
| `404 Not Found` | `RESOURCE_NOT_FOUND` | Medicine, supplier, batch, invoice, order, request, or staff user not found |
| `409 Conflict` | `EXPIRED_BATCH` | Attempted billing or receipt of an expired/quarantined batch |
| `409 Conflict` | `PRESCRIPTION_REFERENCE_REQUIRED` | Missing `prescriptionReference` for a scheduled medicine |
| `409 Conflict` | `INSUFFICIENT_STOCK` | Requested quantity exceeds available stock |
| `409 Conflict` | `BUSINESS_RULE_VIOLATION` | Duplicate ID, deactivated SKU/supplier, invalid workflow transition |
