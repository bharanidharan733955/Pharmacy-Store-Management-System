 myUSE assignment5_student_db;

-- ============================================================================
-- REQUIREMENT 6: TRANSACTION DEMONSTRATION USING ROLLBACK AND COMMIT
-- ============================================================================

-- ----------------------------------------------------------------------------
-- PART A: ROLLBACK DEMONSTRATION
-- ----------------------------------------------------------------------------

-- Inspect before transaction
SELECT enrollment_id, student_id, course_id, marks, grade, status
FROM Enrollment
WHERE enrollment_id = 1017;

SELECT COUNT(*) AS total_enrollments_before FROM Enrollment;

START TRANSACTION;

-- Apply temporary changes inside transaction
UPDATE Enrollment
SET marks = 99, grade = 'A+'
WHERE enrollment_id = 1017;

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrolled_date, marks, grade, status)
VALUES (1019, 111, 206, '2026-08-15', 85, 'A', 'ENROLLED');

-- Confirm uncommitted changes inside the active transaction
SELECT enrollment_id, student_id, course_id, marks, grade
FROM Enrollment
WHERE enrollment_id IN (1017, 1019)
ORDER BY enrollment_id;

-- Revert all changes made in this transaction
ROLLBACK;

-- Confirm original state is restored (1017 has marks = 58 / 'D', 1019 does not exist)
SELECT enrollment_id, student_id, course_id, marks, grade, status
FROM Enrollment
WHERE enrollment_id = 1017;

SELECT COUNT(*) AS total_enrollments_after_rollback FROM Enrollment;

-- ----------------------------------------------------------------------------
-- PART B: COMMIT DEMONSTRATION
-- ----------------------------------------------------------------------------

START TRANSACTION;

-- Enroll Student 111 (Arjun Patel) into Course 202 (SQL & Relational Databases)
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrolled_date, marks, grade, status)
VALUES (1020, 111, 202, '2026-08-20', 87, 'A', 'ENROLLED');

-- Persist the transaction permanently
COMMIT;

-- Confirm persisted row after COMMIT
SELECT enrollment_id, student_id, course_id, marks, grade, status
FROM Enrollment
WHERE enrollment_id = 1020;

SELECT COUNT(*) AS total_enrollments_after_commit FROM Enrollment;
