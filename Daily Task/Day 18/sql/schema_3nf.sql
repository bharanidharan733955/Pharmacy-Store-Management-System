CREATE TABLE departments (
    dept_code   VARCHAR(10)  PRIMARY KEY,
    dept_name   VARCHAR(100) NOT NULL UNIQUE,
    hod_name    VARCHAR(100) NOT NULL
);

CREATE TABLE students (
    student_id    VARCHAR(15)  PRIMARY KEY,
    student_name  VARCHAR(100) NOT NULL,
    student_email VARCHAR(120) NOT NULL UNIQUE,
    dept_code     VARCHAR(10)  NOT NULL,
    CONSTRAINT fk_students_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE faculty (
    faculty_id    VARCHAR(15)  PRIMARY KEY,
    faculty_name  VARCHAR(100) NOT NULL,
    faculty_email VARCHAR(120) NOT NULL UNIQUE,
    dept_code     VARCHAR(10)  NOT NULL,
    CONSTRAINT fk_faculty_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE courses (
    course_code   VARCHAR(15)   PRIMARY KEY,
    course_title  VARCHAR(120)  NOT NULL,
    credits       INT           NOT NULL CHECK (credits > 0),
    standard_fee  DECIMAL(10,2) NOT NULL CHECK (standard_fee >= 0),
    dept_code     VARCHAR(10)   NOT NULL,
    CONSTRAINT fk_courses_dept FOREIGN KEY (dept_code) REFERENCES departments(dept_code)
);

CREATE TABLE course_offerings (
    offering_id VARCHAR(20) PRIMARY KEY,
    course_code VARCHAR(15) NOT NULL,
    faculty_id  VARCHAR(15) NOT NULL,
    semester    VARCHAR(20) NOT NULL,
    CONSTRAINT uq_offering_course_sem UNIQUE (course_code, semester),
    CONSTRAINT fk_offering_course FOREIGN KEY (course_code) REFERENCES courses(course_code),
    CONSTRAINT fk_offering_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id)
);

CREATE TABLE registrations (
    registration_id VARCHAR(20)   PRIMARY KEY,
    student_id      VARCHAR(15)   NOT NULL,
    offering_id     VARCHAR(20)   NOT NULL,
    fee_billed      DECIMAL(10,2) NOT NULL CHECK (fee_billed >= 0),
    registered_date DATE          NOT NULL,
    CONSTRAINT uq_student_offering UNIQUE (student_id, offering_id),
    CONSTRAINT fk_reg_student FOREIGN KEY (student_id) REFERENCES students(student_id),
    CONSTRAINT fk_reg_offering FOREIGN KEY (offering_id) REFERENCES course_offerings(offering_id)
);

CREATE TABLE fee_payments (
    payment_id      VARCHAR(20)   PRIMARY KEY,
    registration_id VARCHAR(20)   NOT NULL,
    amount_paid     DECIMAL(10,2) NOT NULL CHECK (amount_paid > 0),
    payment_mode    VARCHAR(30)   NOT NULL,
    payment_status  VARCHAR(20)   NOT NULL,
    paid_date       DATE          NOT NULL,
    CONSTRAINT fk_payment_reg FOREIGN KEY (registration_id) REFERENCES registrations(registration_id)
);

INSERT INTO departments (dept_code, dept_name, hod_name) VALUES
    ('CSE', 'Computer Science', 'Dr. Kulkarni'),
    ('ECE', 'Electronics', 'Dr. Iyer'),
    ('IT',  'Information Technology', 'Dr. Menon');

INSERT INTO students (student_id, student_name, student_email, dept_code) VALUES
    ('STU-01', 'Aarav Sharma', 'aarav@college.edu', 'CSE'),
    ('STU-02', 'Diya Nair', 'diya@college.edu', 'ECE'),
    ('STU-03', 'Rohan Verma', 'rohan@college.edu', 'CSE'),
    ('STU-04', 'Sneha Iyer', 'sneha@college.edu', 'IT');

INSERT INTO faculty (faculty_id, faculty_name, faculty_email, dept_code) VALUES
    ('FAC-11', 'Prof. Rao', 'rao@college.edu', 'CSE'),
    ('FAC-14', 'Prof. Mehta', 'mehta@college.edu', 'CSE'),
    ('FAC-18', 'Prof. Kapoor', 'kapoor@college.edu', 'CSE'),
    ('FAC-22', 'Prof. Nair', 'nair@college.edu', 'ECE'),
    ('FAC-31', 'Prof. Das', 'das@college.edu', 'IT');

INSERT INTO courses (course_code, course_title, credits, standard_fee, dept_code) VALUES
    ('CS201', 'Data Structures', 4, 15000.00, 'CSE'),
    ('CS204', 'DBMS', 4, 18000.00, 'CSE'),
    ('CS301', 'Operating Systems', 4, 17500.00, 'CSE'),
    ('EC101', 'Digital Logic', 3, 12000.00, 'ECE'),
    ('IT202', 'Web Engineering', 3, 14000.00, 'IT');

INSERT INTO course_offerings (offering_id, course_code, faculty_id, semester) VALUES
    ('OFF-01', 'CS201', 'FAC-11', 'Fall-2026'),
    ('OFF-02', 'CS204', 'FAC-14', 'Fall-2026'),
    ('OFF-03', 'CS301', 'FAC-18', 'Fall-2026'),
    ('OFF-04', 'EC101', 'FAC-22', 'Fall-2026'),
    ('OFF-05', 'IT202', 'FAC-31', 'Fall-2026');

INSERT INTO registrations (registration_id, student_id, offering_id, fee_billed, registered_date) VALUES
    ('REG-101-A', 'STU-01', 'OFF-01', 15000.00, DATE '2026-08-10'),
    ('REG-101-B', 'STU-01', 'OFF-02', 18000.00, DATE '2026-08-10'),
    ('REG-102-A', 'STU-02', 'OFF-04', 12000.00, DATE '2026-08-11'),
    ('REG-102-B', 'STU-02', 'OFF-01', 15000.00, DATE '2026-08-11'),
    ('REG-103-A', 'STU-03', 'OFF-02', 18000.00, DATE '2026-08-12'),
    ('REG-103-B', 'STU-03', 'OFF-03', 17500.00, DATE '2026-08-12'),
    ('REG-104-A', 'STU-04', 'OFF-05', 14000.00, DATE '2026-08-12'),
    ('REG-104-B', 'STU-04', 'OFF-01', 15000.00, DATE '2026-08-12');

INSERT INTO fee_payments (payment_id, registration_id, amount_paid, payment_mode, payment_status, paid_date) VALUES
    ('PAY-001', 'REG-101-A', 15000.00, 'UPI',  'PAID', DATE '2026-08-10'),
    ('PAY-002', 'REG-101-B', 18000.00, 'UPI',  'PAID', DATE '2026-08-10'),
    ('PAY-003', 'REG-102-A', 12000.00, 'CARD', 'PAID', DATE '2026-08-11'),
    ('PAY-004', 'REG-102-B', 15000.00, 'CARD', 'PAID', DATE '2026-08-11'),
    ('PAY-005', 'REG-103-A', 18000.00, 'NETBANKING', 'PAID', DATE '2026-08-12'),
    ('PAY-006', 'REG-103-B', 17500.00, 'NETBANKING', 'PAID', DATE '2026-08-12'),
    ('PAY-007', 'REG-104-A', 14000.00, 'UPI',  'PAID', DATE '2026-08-12'),
    ('PAY-008', 'REG-104-B', 15000.00, 'UPI',  'PAID', DATE '2026-08-12');

SELECT
    s.student_id,
    s.student_name,
    d.dept_name,
    c.course_code,
    c.course_title,
    f.faculty_name,
    co.semester,
    r.fee_billed,
    COALESCE(SUM(p.amount_paid), 0) AS total_paid
FROM registrations r
JOIN students s ON r.student_id = s.student_id
JOIN departments d ON s.dept_code = d.dept_code
JOIN course_offerings co ON r.offering_id = co.offering_id
JOIN courses c ON co.course_code = c.course_code
JOIN faculty f ON co.faculty_id = f.faculty_id
LEFT JOIN fee_payments p ON r.registration_id = p.registration_id
GROUP BY s.student_id, s.student_name, d.dept_name, c.course_code, c.course_title, f.faculty_name, co.semester, r.fee_billed
ORDER BY s.student_id, c.course_code;
