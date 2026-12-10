USE online_course_db;

-- ============================================================================
-- TASK 12 & CRUD: TRANSACTION DEMONSTRATION USING ROLLBACK AND COMMIT
-- ============================================================================

-- ----------------------------------------------------------------------------
-- PART A: ROLLBACK DEMONSTRATION (Enrollment + Failed Payment Abort)
-- ----------------------------------------------------------------------------
SELECT COUNT(*) AS enrollments_before_rollback FROM Enrollment;
SELECT COUNT(*) AS payments_before_rollback    FROM Payment;

START TRANSACTION;

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (1018, 111, 206, '2026-08-15', 'ENROLLED');

INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (5016, 1018, 9500.00, '2026-08-15', 'FAILED');

-- Verify uncommitted rows inside the active transaction
SELECT enrollment_id, student_id, course_id, status
FROM Enrollment
WHERE enrollment_id = 1018;

-- Roll back because payment failed
ROLLBACK;

-- Confirm counts remain unchanged (17 enrollments, 15 payments)
SELECT COUNT(*) AS enrollments_after_rollback FROM Enrollment;
SELECT COUNT(*) AS payments_after_rollback    FROM Payment;

-- ----------------------------------------------------------------------------
-- PART B: COMMIT DEMONSTRATION + CRUD (UPDATE enrollment & INSERT payment)
-- ----------------------------------------------------------------------------
START TRANSACTION;

-- Enroll student 111 (Arjun Patel) in Course 206 (Cloud Kubernetes Mastery)
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (1019, 111, 206, '2026-08-20', 'ENROLLED');

-- Record successful payment
INSERT INTO Payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (5017, 1019, 9500.00, '2026-08-20', 'SUCCESS');

-- Update enrollment status to COMPLETED once paid
UPDATE Enrollment
SET status = 'COMPLETED'
WHERE enrollment_id = 1019;

COMMIT;

-- Verify committed records and updated revenue after COMMIT
SELECT e.enrollment_id, s.student_name, c.course_name, e.status, p.amount, p.payment_status
FROM Enrollment e
JOIN Student s ON e.student_id = s.student_id
JOIN Course c  ON e.course_id  = c.course_id
JOIN Payment p ON e.enrollment_id = p.enrollment_id
WHERE e.enrollment_id = 1019;

SELECT COUNT(*) AS enrollments_after_commit FROM Enrollment;
SELECT SUM(amount) AS updated_total_revenue FROM Payment WHERE payment_status = 'SUCCESS';
