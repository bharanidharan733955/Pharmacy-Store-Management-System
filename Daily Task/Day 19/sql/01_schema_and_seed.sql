CREATE DATABASE IF NOT EXISTS company_hr_db;
USE company_hr_db;

DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

CREATE TABLE departments (
    dept_id   VARCHAR(10)   PRIMARY KEY,
    dept_name VARCHAR(60)   NOT NULL UNIQUE,
    location  VARCHAR(60)   NOT NULL,
    budget    DECIMAL(12,2) NOT NULL CHECK (budget > 0)
);

CREATE TABLE employees (
    emp_id     INT           PRIMARY KEY,
    first_name VARCHAR(50)   NOT NULL,
    last_name  VARCHAR(50)   NOT NULL,
    email      VARCHAR(100)  NOT NULL UNIQUE,
    dept_id    VARCHAR(10)   NOT NULL,
    job_title  VARCHAR(80)   NOT NULL,
    salary     DECIMAL(10,2) NOT NULL CHECK (salary > 0),
    hire_date  DATE          NOT NULL,
    status     VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    manager_id INT           NULL,
    CONSTRAINT fk_emp_dept FOREIGN KEY (dept_id) REFERENCES departments(dept_id),
    CONSTRAINT fk_emp_mgr  FOREIGN KEY (manager_id) REFERENCES employees(emp_id)
);

INSERT INTO departments (dept_id, dept_name, location, budget) VALUES
    ('ENG',   'Engineering',       'Bengaluru', 4500000.00),
    ('PHARM', 'Pharmacy Ops',      'Hyderabad', 3200000.00),
    ('QA',    'Quality Assurance', 'Pune',      2100000.00),
    ('FIN',   'Finance',           'Mumbai',    1800000.00),
    ('LOG',   'Logistics',         'Chennai',   2400000.00);

INSERT INTO employees (emp_id, first_name, last_name, email, dept_id, job_title, salary, hire_date, status, manager_id) VALUES
    (1001, 'Aarav',     'Sharma',    'aarav.sharma@company.in',     'ENG',   'VP of Engineering',       165000.00, '2019-03-15', 'ACTIVE',   NULL),
    (1002, 'Ananya',    'Gupta',     'ananya.gupta@company.in',     'PHARM', 'Director of Pharmacy',    152000.00, '2019-07-01', 'ACTIVE',   NULL),
    (1003, 'Rohan',     'Verma',     'rohan.verma@company.in',      'FIN',   'Finance Controller',      140000.00, '2020-01-10', 'ACTIVE',   NULL),
    (1004, 'Diya',      'Nair',      'diya.nair@company.in',        'QA',    'Head of QA',              135000.00, '2020-05-18', 'ACTIVE',   NULL),
    (1005, 'Vikram',    'Rao',       'vikram.rao@company.in',       'LOG',   'Logistics Head',          128000.00, '2020-09-22', 'ACTIVE',   NULL),
    (1006, 'Arjun',     'Patel',     'arjun.patel@company.in',      'ENG',   'Principal Engineer',      138000.00, '2021-02-14', 'ACTIVE',   1001),
    (1007, 'Meera',     'Krishnan',  'meera.krishnan@company.in',   'ENG',   'Senior Backend Lead',     118000.00, '2021-06-11', 'ACTIVE',   1001),
    (1008, 'Aditya',    'Menon',     'aditya.menon@company.in',     'ENG',   'Java Developer',           86000.00, '2022-03-08', 'ACTIVE',   1007),
    (1009, 'Sneha',     'Iyer',      'sneha.iyer@company.in',       'ENG',   'Full Stack Developer',     82000.00, '2022-08-19', 'ACTIVE',   1007),
    (1010, 'Kabir',     'Mehta',     'kabir.mehta@company.in',      'ENG',   'DevOps Engineer',          94000.00, '2023-01-12', 'ACTIVE',   1006),
    (1011, 'Aishwarya', 'Kulkarni',  'aishwarya.k@company.in',      'ENG',   'Junior Java Developer',    58000.00, '2024-04-05', 'ACTIVE',   1007),
    (1012, 'Siddharth', 'Joshi',     'siddharth.j@company.in',      'ENG',   'Platform Engineer',       102000.00, '2023-09-01', 'ON_LEAVE', 1006),
    (1013, 'Priya',     'Subramanian','priya.s@company.in',         'PHARM', 'Chief Pharmacist',        115000.00, '2021-04-20', 'ACTIVE',   1002),
    (1014, 'Amrita',    'Das',       'amrita.das@company.in',       'PHARM', 'Clinical Pharmacist',      89000.00, '2022-05-15', 'ACTIVE',   1013),
    (1015, 'Neha',      'Deshmukh',  'neha.deshmukh@company.in',    'PHARM', 'Regulatory Lead',          98000.00, '2022-11-03', 'ACTIVE',   1002),
    (1016, 'Kiran',     'Reddy',     'kiran.reddy@company.in',      'PHARM', 'Inventory Pharmacist',     67000.00, '2023-07-17', 'ACTIVE',   1013),
    (1017, 'Varun',     'Kapoor',    'varun.kapoor@company.in',     'PHARM', 'Dispensing Pharmacist',    54000.00, '2024-09-10', 'ACTIVE',   1013),
    (1018, 'Akash',     'Bhat',      'akash.bhat@company.in',       'PHARM', 'Compliance Specialist',    72000.00, '2025-01-20', 'ACTIVE',   1015),
    (1019, 'Pooja',     'Chatterjee','pooja.c@company.in',          'QA',    'QA Automation Lead',       99000.00, '2021-10-04', 'ACTIVE',   1004),
    (1020, 'Rahul',     'Saxena',    'rahul.saxena@company.in',     'QA',    'Senior QA Engineer',       81000.00, '2022-09-12', 'ACTIVE',   1019),
    (1021, 'Anjali',    'Mishra',    'anjali.mishra@company.in',    'QA',    'Compliance Auditor',       76000.00, '2023-03-27', 'ACTIVE',   1004),
    (1022, 'Tarun',     'Pillai',    'tarun.pillai@company.in',     'QA',    'QA Analyst',               55000.00, '2024-06-15', 'ACTIVE',   1019),
    (1023, 'Ishaan',    'Malhotra',  'ishaan.m@company.in',         'QA',    'Manual Test Engineer',     46000.00, '2025-02-03', 'INACTIVE', 1019),
    (1024, 'Nikhil',    'Banerjee',  'nikhil.b@company.in',         'FIN',   'Senior Financial Analyst', 92000.00, '2022-02-21', 'ACTIVE',   1003),
    (1025, 'Shruti',    'Agarwal',   'shruti.a@company.in',         'FIN',   'Payroll Manager',          88000.00, '2021-12-06', 'ACTIVE',   1003),
    (1026, 'Abhinav',   'Tiwari',    'abhinav.t@company.in',        'FIN',   'Accounts Executive',       52000.00, '2024-01-29', 'ACTIVE',   1025),
    (1027, 'Riya',      'Kaur',      'riya.kaur@company.in',        'FIN',   'Tax Specialist',           79000.00, '2023-05-09', 'ON_LEAVE', 1003),
    (1028, 'Manish',    'Yadav',     'manish.yadav@company.in',     'LOG',   'Cold-Chain Manager',       91000.00, '2022-04-11', 'ACTIVE',   1005),
    (1029, 'Deepak',    'Shetty',    'deepak.shetty@company.in',    'LOG',   'Fleet Coordinator',        61000.00, '2023-11-14', 'ACTIVE',   1028),
    (1030, 'Komal',     'Rana',      'komal.rana@company.in',       'LOG',   'Warehouse Associate',      42000.00, '2025-03-01', 'INACTIVE', 1028);
