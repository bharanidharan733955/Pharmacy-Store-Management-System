USE online_course_db;

-- ============================================================================
-- TASK 3: Retrieve students belonging to a particular department using WHERE
-- ============================================================================
SELECT student_id, student_name, department, email, admission_date
FROM Student
WHERE department = 'Computer Science'
ORDER BY student_id ASC;

-- ============================================================================
-- TASK 4: Display courses with fees between 5,000 and 20,000 using BETWEEN
-- ============================================================================
SELECT course_id, course_name, category, course_fee
FROM Course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee ASC;

-- ============================================================================
-- TASK 5: Retrieve students enrolled in multiple courses using INNER JOIN (+ subquery)
-- ============================================================================
SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.enrollment_date,
       e.status
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c     ON e.course_id  = c.course_id
WHERE s.student_id IN (
    SELECT student_id
    FROM Enrollment
    GROUP BY student_id
    HAVING COUNT(course_id) > 1
)
ORDER BY s.student_id ASC, e.enrollment_date ASC;

-- ============================================================================
-- TASK 6: Display ALL students, including those not enrolled in any course (LEFT JOIN)
-- ============================================================================
SELECT s.student_id,
       s.student_name,
       s.department,
       COALESCE(c.course_name, 'Not Enrolled') AS course_name,
       e.enrollment_date,
       COALESCE(e.status, 'NO_ENROLLMENT') AS status
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c     ON e.course_id  = c.course_id
ORDER BY s.student_id ASC, e.enrollment_id ASC;

-- ============================================================================
-- TASK 7: Course-wise enrollment report using GROUP BY and COUNT()
-- ============================================================================
SELECT c.course_id,
       c.course_name,
       c.category,
       c.course_fee,
       COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category, c.course_fee
ORDER BY total_enrollments DESC, c.course_id ASC;

-- ============================================================================
-- TASK 8: Display courses having more than 3 enrollments using HAVING
-- ============================================================================
SELECT c.course_id,
       c.course_name,
       c.category,
       COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category
HAVING COUNT(e.enrollment_id) > 3
ORDER BY total_enrollments DESC, c.course_id ASC;

-- ============================================================================
-- TASK 9: Calculate total revenue collected from successful payments using SUM()
-- ============================================================================
SELECT COUNT(payment_id) AS successful_payment_count,
       SUM(amount)       AS total_revenue_collected
FROM Payment
WHERE payment_status = 'SUCCESS';

-- ============================================================================
-- TASK 10: Create a VIEW to display student name, course name, enrollment date, and payment status
-- ============================================================================
CREATE OR REPLACE VIEW vw_enrollment_payment_overview AS
SELECT e.enrollment_id,
       s.student_name,
       c.course_name,
       e.enrollment_date,
       COALESCE(p.payment_status, 'UNPAID') AS payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id  = c.course_id
LEFT JOIN Payment p  ON e.enrollment_id = p.enrollment_id;

SELECT enrollment_id, student_name, course_name, enrollment_date, payment_status
FROM vw_enrollment_payment_overview
ORDER BY enrollment_id ASC;

-- ============================================================================
-- TASK 11: Create an INDEX to improve student enrollment search performance
-- ============================================================================
CREATE INDEX idx_enrollment_status_date
    ON Enrollment (status, enrollment_date);

EXPLAIN
SELECT enrollment_id, student_id, course_id, enrollment_date, status
FROM Enrollment
WHERE status = 'COMPLETED'
  AND enrollment_date >= '2026-08-02';

-- ============================================================================
-- TASK 13: Identify students who have enrolled but not completed payment
-- ============================================================================
SELECT s.student_id,
       s.student_name,
       s.email,
       c.course_name,
       e.enrollment_id,
       e.enrollment_date,
       COALESCE(p.payment_status, 'NOT_INITIATED') AS payment_status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id  = c.course_id
LEFT JOIN Payment p  ON e.enrollment_id = p.enrollment_id
WHERE e.status <> 'DROPPED'
  AND (p.payment_id IS NULL OR p.payment_status <> 'SUCCESS')
ORDER BY s.student_id ASC, e.enrollment_id ASC;
