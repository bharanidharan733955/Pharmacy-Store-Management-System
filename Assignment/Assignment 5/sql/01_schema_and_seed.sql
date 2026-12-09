-- Assignment 5: Requirement 1 & Requirement 2
-- Design Student, Course, and Enrollment tables with PK/FK constraints
-- and insert at least 10 student records and 5 course records.

CREATE DATABASE IF NOT EXISTS assignment5_student_db;
USE assignment5_student_db;

DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

CREATE TABLE Student (
    student_id      INT          PRIMARY KEY,
    full_name       VARCHAR(80)  NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    department      VARCHAR(60)  NOT NULL,
    gpa             DECIMAL(3,2) NOT NULL CHECK (gpa BETWEEN 0.00 AND 10.00),
    enrollment_year INT          NOT NULL CHECK (enrollment_year >= 2020),
    city            VARCHAR(60)  NOT NULL
);

CREATE TABLE Course (
    course_id       INT           PRIMARY KEY,
    course_code     VARCHAR(15)   NOT NULL UNIQUE,
    course_name     VARCHAR(100)  NOT NULL,
    department      VARCHAR(60)   NOT NULL,
    credits         INT           NOT NULL CHECK (credits BETWEEN 1 AND 6),
    instructor_name VARCHAR(80)   NOT NULL,
    fee             DECIMAL(10,2) NOT NULL CHECK (fee > 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT         PRIMARY KEY,
    student_id    INT         NOT NULL,
    course_id     INT         NOT NULL,
    enrolled_date DATE        NOT NULL,
    marks         INT         NOT NULL CHECK (marks BETWEEN 0 AND 100),
    grade         VARCHAR(2)  NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'ENROLLED',
    CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES Student(student_id),
    CONSTRAINT fk_enroll_course  FOREIGN KEY (course_id)  REFERENCES Course(course_id),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id)
);

-- Insert 12 Student records (at least 10 required)
INSERT INTO Student (student_id, full_name, email, department, gpa, enrollment_year, city) VALUES
    (101, 'Aarav Sharma',        'aarav.sharma@university.edu',   'Computer Science',     8.95, 2024, 'Bengaluru'),
    (102, 'Ananya Iyer',         'ananya.iyer@university.edu',    'Computer Science',     9.20, 2024, 'Chennai'),
    (103, 'Rohan Verma',         'rohan.verma@university.edu',    'Information Tech',     7.65, 2023, 'Pune'),
    (104, 'Priya Menon',         'priya.menon@university.edu',    'Data Science',         8.50, 2024, 'Kochi'),
    (105, 'Aditya Kulkarni',     'aditya.k@university.edu',       'Computer Science',     7.85, 2025, 'Pune'),
    (106, 'Sneha Nair',          'sneha.nair@university.edu',     'Data Science',         9.10, 2023, 'Bengaluru'),
    (107, 'Karthik Subramanian', 'karthik.s@university.edu',      'Electronics',          7.20, 2024, 'Chennai'),
    (108, 'Meera Krishnan',      'meera.k@university.edu',        'Information Tech',     8.35, 2025, 'Hyderabad'),
    (109, 'Vikramaditya Rao',    'vikram.rao@university.edu',     'Computer Science',     6.90, 2023, 'Hyderabad'),
    (110, 'Divya Deshmukh',      'divya.d@university.edu',        'Electronics',          8.10, 2024, 'Mumbai'),
    (111, 'Arjun Patel',         'arjun.patel@university.edu',    'Computer Science',     7.40, 2025, 'Ahmedabad'),
    (112, 'Neha Gupta',          'neha.gupta@university.edu',     'Data Science',         8.05, 2025, 'Delhi');

-- Insert 6 Course records (at least 5 required)
INSERT INTO Course (course_id, course_code, course_name, department, credits, instructor_name, fee) VALUES
    (201, 'CS201', 'Core Java & OOP Systems',      'Computer Science', 4, 'Dr. Kavita Rao',     12000.00),
    (202, 'CS304', 'SQL & Relational Databases',   'Computer Science', 4, 'Prof. Arvind Kumar', 11000.00),
    (203, 'DS210', 'Applied Data Analytics',       'Data Science',     3, 'Dr. Shalini Bose',   13500.00),
    (204, 'IT220', 'Spring Boot Microservices',    'Information Tech', 4, 'Prof. Rajesh Nair',  14000.00),
    (205, 'CS315', 'Cloud & DevOps Foundations',   'Computer Science', 3, 'Dr. Vikram Mehta',   12500.00),
    (206, 'EC180', 'Embedded IoT Systems',         'Electronics',      3, 'Prof. Sunita Joshi', 10500.00);

-- Insert 18 Enrollment records (Students 111 & 112 and Course 206 intentionally left with 0 enrollments for LEFT JOIN checks)
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrolled_date, marks, grade, status) VALUES
    (1001, 101, 201, '2026-08-01', 91, 'A+', 'COMPLETED'),
    (1002, 101, 202, '2026-08-02', 88, 'A',  'COMPLETED'),
    (1003, 102, 201, '2026-08-01', 95, 'A+', 'COMPLETED'),
    (1004, 102, 202, '2026-08-02', 93, 'A+', 'COMPLETED'),
    (1005, 102, 204, '2026-08-05', 90, 'A+', 'ENROLLED'),
    (1006, 103, 202, '2026-08-03', 74, 'B',  'COMPLETED'),
    (1007, 103, 204, '2026-08-06', 78, 'B+', 'ENROLLED'),
    (1008, 104, 202, '2026-08-03', 86, 'A',  'COMPLETED'),
    (1009, 104, 203, '2026-08-04', 89, 'A',  'COMPLETED'),
    (1010, 105, 201, '2026-08-02', 79, 'B+', 'ENROLLED'),
    (1011, 105, 205, '2026-08-07', 72, 'B',  'ENROLLED'),
    (1012, 106, 203, '2026-08-04', 94, 'A+', 'COMPLETED'),
    (1013, 106, 202, '2026-08-05', 90, 'A+', 'COMPLETED'),
    (1014, 107, 201, '2026-08-06', 62, 'C',  'COMPLETED'),
    (1015, 108, 204, '2026-08-07', 84, 'A',  'ENROLLED'),
    (1016, 108, 205, '2026-08-08', 81, 'A',  'ENROLLED'),
    (1017, 109, 201, '2026-08-08', 58, 'D',  'COMPLETED'),
    (1018, 110, 203, '2026-08-09', 77, 'B+', 'ENROLLED');
