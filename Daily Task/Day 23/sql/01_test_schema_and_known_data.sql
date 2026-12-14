-- Day 23: Deterministic Known-Answer SQL Test Dataset (Reference Date: 2026-12-11)
CREATE DATABASE IF NOT EXISTS day23_verification_db;
USE day23_verification_db;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS batches;
DROP TABLE IF EXISTS medicines;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    full_name   VARCHAR(80) NOT NULL
);

CREATE TABLE medicines (
    medicine_id   VARCHAR(10) PRIMARY KEY,
    medicine_name VARCHAR(80) NOT NULL,
    category      VARCHAR(40) NOT NULL,
    reorder_level INT         NOT NULL
);

CREATE TABLE batches (
    batch_id    VARCHAR(20) PRIMARY KEY,
    medicine_id VARCHAR(10) NOT NULL,
    expiry_date DATE        NOT NULL,
    qty         INT         NOT NULL,
    CONSTRAINT fk_b_med FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
);

CREATE TABLE orders (
    order_id     INT           PRIMARY KEY,
    customer_id  INT           NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status       VARCHAR(20)   NOT NULL,
    CONSTRAINT fk_o_cust FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    item_id     INT           PRIMARY KEY,
    order_id    INT           NOT NULL,
    medicine_id VARCHAR(10)   NOT NULL,
    quantity    INT           NOT NULL,
    unit_price  DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_oi_ord FOREIGN KEY (order_id)    REFERENCES orders(order_id),
    CONSTRAINT fk_oi_med FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
);

-- 5 Customers:
-- 101: 2 COMPLETED orders (1500 + 1000 = 2500.00)
-- 102: 1 COMPLETED (1200.00) + 1 CANCELLED (900.00) -> net 1200.00
-- 103: 1 CANCELLED only (600.00) -> net 0.00
-- 104: 0 orders -> net 0.00
-- 105: 0 orders -> net 0.00
INSERT INTO customers VALUES
    (101, 'Aarav Sharma'),
    (102, 'Priya Menon'),
    (103, 'Rohan Verma'),
    (104, 'Sneha Nair'),
    (105, 'Vikram Rao');

-- 4 Medicines:
-- M101 (Analgesic, reorder 30): valid batch qty 50 -> OK
-- M102 (Antibiotic, reorder 20): ONLY expired batch (2026-12-01, qty 40) -> saleable 0 < 20 (ALERT)
-- M103 (Antihistamine, reorder 25): valid batch qty 10 -> saleable 10 < 25 (ALERT)
-- M104 (Vitamin, reorder 15): NO batches at all -> saleable 0 < 15 (ALERT)
INSERT INTO medicines VALUES
    ('M101', 'Paracetamol 500mg', 'Analgesic',     30),
    ('M102', 'Amoxicillin 250mg', 'Antibiotic',    20),
    ('M103', 'Cetirizine 10mg',   'Antihistamine', 25),
    ('M104', 'Vitamin D3 60K',    'Vitamin',       15);

INSERT INTO batches VALUES
    ('B1', 'M101', '2027-06-01', 50),
    ('B2', 'M102', '2026-12-01', 40),
    ('B3', 'M103', '2026-12-20', 10);

INSERT INTO orders VALUES
    (1, 101, 1500.00, 'COMPLETED'),
    (2, 101, 1000.00, 'COMPLETED'),
    (3, 102, 1200.00, 'COMPLETED'),
    (4, 102,  900.00, 'CANCELLED'),
    (5, 103,  600.00, 'CANCELLED');

-- Order items:
-- Order 1 (COMPLETED): Analgesic 1500 (2 lines: 900 + 600)
-- Order 2 (COMPLETED): Antibiotic 1000 (2 lines: 500 + 500) -> avg line is 500, avg ORDER is 1000!
-- Order 3 (COMPLETED): Antihistamine 1200 (2 lines: 600 + 600) -> avg line is 600, avg ORDER is 1200!
-- Order 4 (CANCELLED): Analgesic 900
-- Order 5 (CANCELLED): Vitamin 600
INSERT INTO order_items VALUES
    (1, 1, 'M101', 3, 300.00),
    (2, 1, 'M101', 2, 300.00),
    (3, 2, 'M102', 2, 250.00),
    (4, 2, 'M102', 2, 250.00),
    (5, 3, 'M103', 3, 200.00),
    (6, 3, 'M103', 3, 200.00),
    (7, 4, 'M101', 3, 300.00),
    (8, 5, 'M104', 2, 300.00);
