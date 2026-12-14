-- ============================================================================
-- Day 24 (A2 SQL Practical): Pharmacy Store Management System (3NF Schema)
-- Criterion 1 (3NF + DECIMAL/DATE/DATETIME) & Criterion 2 (PK, FK, UNIQUE, CHECK)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS pharmacy_a2_db;
USE pharmacy_a2_db;

DROP TABLE IF EXISTS invoice_items;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS purchase_logs;
DROP TABLE IF EXISTS batches;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS medicines;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS roles;

-- 1. Roles & Permissions (Normalized to 1NF/3NF from UserAccountEntity.permissionsCsv)
CREATE TABLE roles (
    role_code   VARCHAR(20)  PRIMARY KEY,
    description VARCHAR(120) NOT NULL
);

CREATE TABLE role_permissions (
    role_code       VARCHAR(20) NOT NULL,
    permission_name VARCHAR(60) NOT NULL,
    PRIMARY KEY (role_code, permission_name),
    CONSTRAINT fk_role_perm_role
        FOREIGN KEY (role_code) REFERENCES roles(role_code)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- 2. Staff Users
CREATE TABLE users (
    username      VARCHAR(50)  PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL,
    role_code     VARCHAR(20)  NOT NULL,
    full_name     VARCHAR(120) NOT NULL,
    CONSTRAINT fk_user_role
        FOREIGN KEY (role_code) REFERENCES roles(role_code)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- 3. Medicines Catalog (DECIMAL for unit_price)
CREATE TABLE medicines (
    id                    VARCHAR(40)   PRIMARY KEY,
    name                  VARCHAR(150)  NOT NULL,
    category              VARCHAR(80)   NOT NULL,
    unit_price            DECIMAL(10,2) NOT NULL,
    requires_prescription BOOLEAN       NOT NULL DEFAULT FALSE,
    reorder_level         INT           NOT NULL DEFAULT 50,
    CONSTRAINT uq_med_name          UNIQUE (name),
    CONSTRAINT chk_med_unit_price   CHECK (unit_price > 0.00),
    CONSTRAINT chk_med_reorder      CHECK (reorder_level >= 0)
);

-- 4. Suppliers Directory
CREATE TABLE suppliers (
    id             VARCHAR(40)  PRIMARY KEY,
    name           VARCHAR(150) NOT NULL,
    contact_person VARCHAR(120) NOT NULL,
    phone          VARCHAR(40)  NOT NULL,
    CONSTRAINT uq_sup_name  UNIQUE (name),
    CONSTRAINT uq_sup_phone UNIQUE (phone)
);

-- 5. Stock Batches (DATE for expiry_date)
CREATE TABLE batches (
    batch_number VARCHAR(60) PRIMARY KEY,
    medicine_id  VARCHAR(40) NOT NULL,
    expiry_date  DATE        NOT NULL,
    quantity     INT         NOT NULL,
    quarantined  BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_batch_medicine
        FOREIGN KEY (medicine_id) REFERENCES medicines(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_batch_quantity CHECK (quantity >= 0)
);

-- 6. Incoming Purchase Logs (3NF: drops redundant supplier_name/medicine_name, uses DATETIME)
CREATE TABLE purchase_logs (
    purchase_id  VARCHAR(40)   PRIMARY KEY,
    supplier_id  VARCHAR(40)   NOT NULL,
    medicine_id  VARCHAR(40)   NOT NULL,
    batch_number VARCHAR(60)   NOT NULL,
    quantity     INT           NOT NULL,
    unit_cost    DECIMAL(10,2) NOT NULL,
    purchased_by VARCHAR(50)   NOT NULL,
    purchased_at DATETIME      NOT NULL,
    CONSTRAINT uq_purchase_batch UNIQUE (batch_number),
    CONSTRAINT fk_pur_supplier FOREIGN KEY (supplier_id)  REFERENCES suppliers(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pur_medicine FOREIGN KEY (medicine_id)  REFERENCES medicines(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pur_batch    FOREIGN KEY (batch_number) REFERENCES batches(batch_number) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pur_user     FOREIGN KEY (purchased_by) REFERENCES users(username) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_pur_qty     CHECK (quantity > 0),
    CONSTRAINT chk_pur_cost    CHECK (unit_cost > 0.00)
);

-- 7. Invoices Header & Line Items (3NF: splits invoice_items, enforces DECIMAL + DATETIME)
CREATE TABLE invoices (
    invoice_id       VARCHAR(40)   PRIMARY KEY,
    billed_by        VARCHAR(50)   NOT NULL,
    prescription_ref VARCHAR(80)   NULL,
    status           VARCHAR(20)   NOT NULL DEFAULT 'PAID',
    total_amount     DECIMAL(10,2) NOT NULL,
    billed_at        DATETIME      NOT NULL,
    CONSTRAINT fk_inv_cashier FOREIGN KEY (billed_by) REFERENCES users(username) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_inv_status CHECK (status IN ('PAID', 'CANCELLED', 'REFUNDED')),
    CONSTRAINT chk_inv_total  CHECK (total_amount >= 0.00)
);

CREATE TABLE invoice_items (
    item_id      INT           PRIMARY KEY AUTO_INCREMENT,
    invoice_id   VARCHAR(40)   NOT NULL,
    batch_number VARCHAR(60)   NOT NULL,
    medicine_id  VARCHAR(40)   NOT NULL,
    quantity     INT           NOT NULL,
    unit_price   DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_ii_invoice
        FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_ii_batch
        FOREIGN KEY (batch_number) REFERENCES batches(batch_number)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_ii_medicine
        FOREIGN KEY (medicine_id) REFERENCES medicines(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_ii_qty   CHECK (quantity > 0),
    CONSTRAINT chk_ii_price CHECK (unit_price > 0.00)
);

-- ============================================================================
-- SEED DATA (Aligned with Pharmacy Store Management System, Reference Date 2026-12-12)
-- ============================================================================

INSERT INTO roles (role_code, description) VALUES
    ('ADMIN',      'Store Director with full catalog, supplier, and audit access'),
    ('PHARMACIST', 'Licensed Pharmacist handling purchases, FEFO inventory, and expiry quarantine'),
    ('CASHIER',    'Front-desk POS Cashier handling medicine search and billing');

INSERT INTO role_permissions (role_code, permission_name) VALUES
    ('ADMIN', 'MEDICINE_MANAGE'),
    ('ADMIN', 'SUPPLIER_MANAGE'),
    ('ADMIN', 'STAFF_MANAGE'),
    ('ADMIN', 'REPORTS_VIEW'),
    ('ADMIN', 'BILLING_ACCESS'),
    ('PHARMACIST', 'MEDICINE_VIEW'),
    ('PHARMACIST', 'PURCHASE_RECORD'),
    ('PHARMACIST', 'INVENTORY_VIEW'),
    ('PHARMACIST', 'EXPIRY_MANAGE'),
    ('PHARMACIST', 'BILLING_ACCESS'),
    ('CASHIER', 'MEDICINE_SEARCH'),
    ('CASHIER', 'BILLING_ACCESS'),
    ('CASHIER', 'INVOICE_VIEW');

INSERT INTO users (username, password_hash, role_code, full_name) VALUES
    ('admin',      '$2a$10$AdminDemoHashValue',      'ADMIN',      'Dr. Alice Morgan (Store Director)'),
    ('pharmacist', '$2a$10$PharmacistDemoHashValue', 'PHARMACIST', 'John Doe (Lead Pharmacist)'),
    ('cashier',    '$2a$10$CashierDemoHashValue',    'CASHIER',    'Emily Watson (Chief Cashier)');

-- M106 intentionally has 0 batches & 0 sales (unsold/out-of-stock check)
INSERT INTO medicines (id, name, category, unit_price, requires_prescription, reorder_level) VALUES
    ('M101', 'Paracetamol 500mg',    'Analgesic',          15.50, FALSE, 100),
    ('M102', 'Amoxicillin 250mg',    'Antibiotic',         45.00, TRUE,   80),
    ('M103', 'Cetirizine 10mg',      'Antihistamine',      12.00, FALSE,  50),
    ('M104', 'Morphine Sulfate 10mg','Narcotic/Analgesic',120.00, TRUE,   40),
    ('M105', 'Azithromycin 500mg',   'Antibiotic',         68.00, TRUE,   60),
    ('M106', 'Insulin Glargine Pen', 'Endocrinology',     450.00, TRUE,   25);

-- S103 intentionally has 0 purchase logs (RIGHT JOIN supplier audit)
INSERT INTO suppliers (id, name, contact_person, phone) VALUES
    ('S101', 'Apex Pharma Dist',   'Rajesh Kumar', '+91 9876543210'),
    ('S102', 'Med Life Logistics', 'Anitha Rao',   '+91 9123456789'),
    ('S103', 'CureWell Imports',   'Suresh Babu',  '+91 9988776655');

INSERT INTO batches (batch_number, medicine_id, expiry_date, quantity, quarantined) VALUES
    ('B2026-A',   'M101', '2027-06-12', 140, FALSE),
    ('B2025-X',   'M101', '2027-02-12',  40, FALSE),
    ('B2026-B',   'M102', '2027-12-12', 190, FALSE),
    ('B2024-EXP', 'M103', '2026-12-02',  30, FALSE),
    ('B2026-M',   'M104', '2028-06-12',  75, FALSE),
    ('B2026-AZ',  'M105', '2027-03-15',  45, FALSE);

-- B2025-X and B2024-EXP are seeded opening stock with NO purchase_logs row;
-- B2026-AZ and B2026-B have purchase logs but B2026-AZ has 0 invoice_items (ideal for FULL JOIN demo)
INSERT INTO purchase_logs (purchase_id, supplier_id, medicine_id, batch_number, quantity, unit_cost, purchased_by, purchased_at) VALUES
    ('PUR-1001', 'S101', 'M101', 'B2026-A',  150,  10.20, 'pharmacist', '2026-12-01 10:15:00'),
    ('PUR-1002', 'S102', 'M102', 'B2026-B',  200,  31.50, 'pharmacist', '2026-12-03 14:30:00'),
    ('PUR-1003', 'S101', 'M104', 'B2026-M',   80,  85.00, 'pharmacist', '2026-12-05 11:00:00'),
    ('PUR-1004', 'S102', 'M105', 'B2026-AZ',  45,  48.00, 'admin',      '2026-12-08 16:45:00');

INSERT INTO invoices (invoice_id, billed_by, prescription_ref, status, total_amount, billed_at) VALUES
    ('INV-1001', 'cashier',    NULL,               'PAID',      155.00, '2026-12-06 09:30:00'),
    ('INV-1002', 'cashier',    NULL,               'PAID',      155.00, '2026-12-08 12:10:00'),
    ('INV-1003', 'pharmacist', 'RX-DR-RAO-1102',   'PAID',      450.00, '2026-12-09 15:20:00'),
    ('INV-1004', 'cashier',    'RX-DR-PATEL-4401', 'PAID',      600.00, '2026-12-10 17:05:00'),
    ('INV-1005', 'cashier',    'RX-VOID-9910',     'CANCELLED', 450.00, '2026-12-11 11:40:00');

INSERT INTO invoice_items (invoice_id, batch_number, medicine_id, quantity, unit_price) VALUES
    ('INV-1001', 'B2026-A', 'M101', 10,  15.50),
    ('INV-1002', 'B2025-X', 'M101', 10,  15.50),
    ('INV-1003', 'B2026-B', 'M102', 10,  45.00),
    ('INV-1004', 'B2026-M', 'M104',  5, 120.00),
    ('INV-1005', 'B2026-B', 'M102', 10,  45.00);
