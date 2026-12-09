CREATE DATABASE IF NOT EXISTS ecommerce_analytics_db;
USE ecommerce_analytics_db;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS employees;

CREATE TABLE categories (
    category_id   INT          PRIMARY KEY,
    category_name VARCHAR(60)  NOT NULL UNIQUE,
    description   VARCHAR(150) NOT NULL
);

CREATE TABLE suppliers (
    supplier_id   INT          PRIMARY KEY,
    supplier_name VARCHAR(80)  NOT NULL UNIQUE,
    city          VARCHAR(60)  NOT NULL,
    contact_email VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE products (
    product_id   INT           PRIMARY KEY,
    product_name VARCHAR(100)  NOT NULL,
    category_id  INT           NOT NULL,
    supplier_id  INT           NOT NULL,
    unit_price   DECIMAL(10,2) NOT NULL CHECK (unit_price > 0),
    stock_qty    INT           NOT NULL CHECK (stock_qty >= 0),
    CONSTRAINT fk_prod_cat FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT fk_prod_sup FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE customers (
    customer_id INT          PRIMARY KEY,
    full_name   VARCHAR(80)  NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    city        VARCHAR(60)  NOT NULL,
    signup_date DATE         NOT NULL
);

CREATE TABLE orders (
    order_id     INT           PRIMARY KEY,
    customer_id  INT           NOT NULL,
    order_date   DATE          NOT NULL,
    status       VARCHAR(20)   NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL CHECK (total_amount >= 0),
    CONSTRAINT fk_order_cust FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    order_item_id INT           PRIMARY KEY,
    order_id      INT           NOT NULL,
    product_id    INT           NOT NULL,
    quantity      INT           NOT NULL CHECK (quantity > 0),
    unit_price    DECIMAL(10,2) NOT NULL CHECK (unit_price > 0),
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id)   REFERENCES orders(order_id),
    CONSTRAINT fk_oi_prod  FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE employees (
    emp_id     INT         PRIMARY KEY,
    full_name  VARCHAR(80) NOT NULL,
    role_title VARCHAR(80) NOT NULL,
    department VARCHAR(50) NOT NULL,
    manager_id INT         NULL,
    CONSTRAINT fk_emp_mgr FOREIGN KEY (manager_id) REFERENCES employees(emp_id)
);

INSERT INTO categories (category_id, category_name, description) VALUES
    (1, 'Electronics',      'Audio, peripherals, chargers, and computer displays'),
    (2, 'Home & Kitchen',   'Kitchen appliances and dining essentials'),
    (3, 'Apparel',          'Casual and outdoor clothing'),
    (4, 'Books',            'Technical and software engineering books'),
    (5, 'Sports & Fitness', 'Home workout equipment and yoga accessories');

INSERT INTO suppliers (supplier_id, supplier_name, city, contact_email) VALUES
    (1, 'TechNova Wholesale',    'Bengaluru', 'orders@technova.in'),
    (2, 'HomeCraft Traders',     'Mumbai',    'sales@homecraft.in'),
    (3, 'UrbanThread Mills',     'Tiruppur',  'supply@urbanthread.in'),
    (4, 'PageTurn Distributors', 'Delhi',     'trade@pageturn.in'),
    (5, 'PeakFit Gear Co',       'Pune',      'b2b@peakfit.in');

INSERT INTO products (product_id, product_name, category_id, supplier_id, unit_price, stock_qty) VALUES
    (101, 'Wireless Noise-Cancelling Headphones', 1, 1,  4500.00,  40),
    (102, 'USB-C 65W Fast Charger',               1, 1,  1500.00,  85),
    (103, 'Mechanical Keyboard RGB',              1, 1,  3800.00,  25),
    (104, '27-inch IPS Monitor',                  1, 1, 14500.00,  12),
    (105, 'Stainless Steel Air Fryer',            2, 2,  5200.00,  18),
    (106, 'Ceramic Coffee Mug Set',               2, 2,   900.00,  60),
    (107, 'Cotton Polo T-Shirt',                  3, 3,   850.00, 120),
    (108, 'Running Windbreaker Jacket',           3, 3,  2400.00,  35),
    (109, 'Clean Architecture (Paperback)',       4, 4,   650.00,  75),
    (110, 'SQL Performance Explained',            4, 4,   800.00,  50),
    (111, 'Adjustable Dumbbell Pair 20kg',        5, 5,  3200.00,  20),
    (112, 'TPE Yoga Mat 8mm',                     5, 5,  1100.00,  45);

INSERT INTO customers (customer_id, full_name, email, city, signup_date) VALUES
    (201, 'Aarav Nair',          'aarav.nair@shopmail.in',    'Bengaluru', '2026-06-10'),
    (202, 'Priya Menon',         'priya.menon@shopmail.in',   'Mumbai',    '2026-07-02'),
    (203, 'Karthik Subramanian', 'karthik.s@shopmail.in',     'Chennai',   '2026-07-18'),
    (204, 'Sneha Kulkarni',      'sneha.k@shopmail.in',       'Pune',      '2026-08-05'),
    (205, 'Rohan Deshmukh',      'rohan.d@shopmail.in',       'Hyderabad', '2026-08-21'),
    (206, 'Ananya Iyer',         'ananya.iyer@shopmail.in',   'Delhi',     '2026-09-01'),
    (207, 'Vikramaditya Rao',    'vikram.rao@shopmail.in',    'Kolkata',   '2026-10-10'),
    (208, 'Meera Krishnan',      'meera.k@shopmail.in',       'Kochi',     '2026-11-01');

INSERT INTO orders (order_id, customer_id, order_date, status, total_amount) VALUES
    (3001, 201, '2026-09-05', 'DELIVERED',  7500.00),
    (3002, 202, '2026-09-14', 'DELIVERED',  6100.00),
    (3003, 203, '2026-09-22', 'DELIVERED',  2100.00),
    (3004, 201, '2026-10-03', 'DELIVERED', 18300.00),
    (3005, 204, '2026-10-12', 'DELIVERED',  4950.00),
    (3006, 205, '2026-10-19', 'DELIVERED', 10400.00),
    (3007, 206, '2026-11-04', 'SHIPPED',    3650.00),
    (3008, 202, '2026-11-15', 'DELIVERED',  3500.00),
    (3009, 203, '2026-11-24', 'COMPLETED',  4500.00),
    (3010, 204, '2026-11-28', 'CANCELLED',  2400.00);

INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price) VALUES
    (1,  3001, 101, 1,  4500.00),
    (2,  3001, 102, 2,  1500.00),
    (3,  3002, 105, 1,  5200.00),
    (4,  3002, 106, 1,   900.00),
    (5,  3003, 109, 2,   650.00),
    (6,  3003, 110, 1,   800.00),
    (7,  3004, 104, 1, 14500.00),
    (8,  3004, 103, 1,  3800.00),
    (9,  3005, 107, 3,   850.00),
    (10, 3005, 108, 1,  2400.00),
    (11, 3006, 105, 2,  5200.00),
    (12, 3007, 102, 2,  1500.00),
    (13, 3007, 109, 1,   650.00),
    (14, 3008, 107, 2,   850.00),
    (15, 3008, 106, 2,   900.00),
    (16, 3009, 101, 1,  4500.00),
    (17, 3010, 108, 1,  2400.00);

INSERT INTO employees (emp_id, full_name, role_title, department, manager_id) VALUES
    (501, 'Nandini Verma',   'VP of E-Commerce',        'Executive',   NULL),
    (502, 'Arjun Mehta',     'Head of Merchandising',   'Catalog',     501),
    (503, 'Divya Kapoor',    'Head of Fulfillment',     'Operations',  501),
    (504, 'Siddharth Joshi', 'Category Manager',        'Catalog',     502),
    (505, 'Kavya Reddy',     'Supplier Relations Lead', 'Catalog',     502),
    (506, 'Manish Tiwari',   'Warehouse Lead',          'Operations',  503),
    (507, 'Pooja Bhat',      'Catalog Executive',       'Catalog',     504),
    (508, 'Rahul Saxena',    'Dispatch Coordinator',    'Operations',  506);
