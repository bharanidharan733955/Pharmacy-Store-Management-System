-- Assessment 2 - Question 2: Online Course Enrollment and Analytics Management System
-- Tasks 1 & 2: Create Student, Course, Enrollment, and Payment tables with PK, FK, UNIQUE, CHECK constraints
-- and insert >= 10 students, >= 5 courses, >= 15 enrollments, and corresponding payments.

CREATE DATABASE IF NOT EXISTS online_course_db;
USE online_course_db;

DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

CREATE TABLE Student (
    student_id     INT          PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE         NOT NULL,
    CONSTRAINT chk_student_email          CHECK (email LIKE '%_@_%._%'),
    CONSTRAINT chk_student_admission_date CHECK (admission_date >= '2020-01-01')
);

CREATE TABLE Course (
    course_id   INT           PRIMARY KEY,
    course_name VARCHAR(100)  NOT NULL UNIQUE,
    category    VARCHAR(50)   NOT NULL,
    course_fee  DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_course_fee CHECK (course_fee > 0.00)
);

CREATE TABLE Enrollment (
    enrollment_id   INT         PRIMARY KEY,
    student_id      INT         NOT NULL,
    course_id       INT         NOT NULL,
    enrollment_date DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ENROLLED',
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES Student(student_id),
    CONSTRAINT fk_enroll_course  FOREIGN KEY (course_id)  REFERENCES Course(course_id),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT chk_enroll_status CHECK (status IN ('ENROLLED', 'COMPLETED', 'DROPPED'))
);

CREATE TABLE Payment (
    payment_id     INT           PRIMARY KEY,
    enrollment_id  INT           NOT NULL,
    amount         DECIMAL(10,2) NOT NULL,
    payment_date   DATE          NOT NULL,
    payment_status VARCHAR(20)   NOT NULL,
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id),
    CONSTRAINT chk_payment_amount    CHECK (amount >= 0.00),
    CONSTRAINT chk_payment_status    CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED', 'REFUNDED'))
);

-- Insert 12 Student records (minimum 10 required)
INSERT INTO Student (student_id, student_name, department, email, admission_date) VALUES
    (101, 'Aarav Sharma',        'Computer Science',  'aarav.sharma@edu.in',  '2024-07-10'),
    (102, 'Ananya Iyer',         'Computer Science',  'ananya.iyer@edu.in',   '2024-07-12'),
    (103, 'Rohan Verma',         'Information Tech',  'rohan.verma@edu.in',   '2023-08-01'),
    (104, 'Priya Menon',         'Data Science',      'priya.menon@edu.in',   '2024-07-15'),
    (105, 'Aditya Kulkarni',     'Computer Science',  'aditya.k@edu.in',      '2025-01-18'),
    (106, 'Sneha Nair',          'Data Science',      'sneha.nair@edu.in',    '2023-08-05'),
    (107, 'Karthik Subramanian', 'Electronics',       'karthik.s@edu.in',     '2024-07-20'),
    (108, 'Meera Krishnan',      'Information Tech',  'meera.k@edu.in',       '2025-01-22'),
    (109, 'Vikramaditya Rao',    'Computer Science',  'vikram.rao@edu.in',    '2023-08-11'),
    (110, 'Divya Deshmukh',      'Electronics',       'divya.d@edu.in',       '2024-07-25'),
    (111, 'Arjun Patel',         'Information Tech',  'arjun.patel@edu.in',   '2025-02-02'),
    (112, 'Neha Gupta',          'Data Science',      'neha.gupta@edu.in',    '2025-02-04');

-- Insert 6 Course records (minimum 5 required; includes fees below, within, and above 5,000-20,000)
INSERT INTO Course (course_id, course_name, category, course_fee) VALUES
    (201, 'Java Full Stack Development',   'Software Engineering', 18000.00),
    (202, 'SQL & Database Architecture',   'Databases',            12000.00),
    (203, 'Applied Data Science',          'Analytics',            15500.00),
    (204, 'Spring Boot Microservices',     'Backend',              24500.00),
    (205, 'Git & Linux Essentials',        'DevOps',                4200.00),
    (206, 'Cloud Kubernetes Mastery',      'Cloud',                 9500.00);

-- Insert 17 Enrollment records (minimum 15 required; Students 111 & 112 and Course 206 have 0 enrollments)
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
    (1001, 101, 201, '2026-08-01', 'COMPLETED'),
    (1002, 101, 202, '2026-08-02', 'ENROLLED'),
    (1003, 102, 201, '2026-08-01', 'COMPLETED'),
    (1004, 102, 202, '2026-08-02', 'COMPLETED'),
    (1005, 102, 204, '2026-08-05', 'ENROLLED'),
    (1006, 103, 202, '2026-08-03', 'COMPLETED'),
    (1007, 103, 204, '2026-08-06', 'ENROLLED'),
    (1008, 104, 202, '2026-08-03', 'COMPLETED'),
    (1009, 104, 203, '2026-08-04', 'ENROLLED'),
    (1010, 105, 201, '2026-08-02', 'ENROLLED'),
    (1011, 105, 205, '2026-08-07', 'ENROLLED'),
    (1012, 106, 203, '2026-08-04', 'COMPLETED'),
    (1013, 106, 202, '2026-08-05', 'ENROLLED'),
    (1014, 107, 201, '2026-08-06', 'ENROLLED'),
    (1015, 108, 203, '2026-08-07', 'ENROLLED'),
    (1016, 108, 205, '2026-08-08', 'ENROLLED'),
    (1017, 109, 201, '2026-08-09', 'ENROLLED');

-- Insert corresponding Payment records (15 payments; 1005 is PENDING, 1011 FAILED, 1016 & 1017 unpaid)
INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
    (5001, 1001, 18000.00, '2026-08-01', 'SUCCESS'),
    (5002, 1002, 12000.00, '2026-08-02', 'SUCCESS'),
    (5003, 1003, 18000.00, '2026-08-01', 'SUCCESS'),
    (5004, 1004, 12000.00, '2026-08-02', 'SUCCESS'),
    (5005, 1005, 24500.00, '2026-08-05', 'PENDING'),
    (5006, 1006, 12000.00, '2026-08-03', 'SUCCESS'),
    (5007, 1007, 24500.00, '2026-08-06', 'SUCCESS'),
    (5008, 1008, 12000.00, '2026-08-03', 'SUCCESS'),
    (5009, 1009, 15500.00, '2026-08-04', 'SUCCESS'),
    (5010, 1010, 18000.00, '2026-08-02', 'SUCCESS'),
    (5011, 1011,  4200.00, '2026-08-07', 'FAILED'),
    (5012, 1012, 15500.00, '2026-08-04', 'SUCCESS'),
    (5013, 1013, 12000.00, '2026-08-05', 'SUCCESS'),
    (5014, 1014, 18000.00, '2026-08-06', 'SUCCESS'),
    (5015, 1015, 15500.00, '2026-08-07', 'SUCCESS');
