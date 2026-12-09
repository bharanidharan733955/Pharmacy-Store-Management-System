USE assignment5_student_db;

-- ============================================================================
-- REQUIREMENT 3: SELECT QUERIES USING WHERE, IN, BETWEEN, AND LIKE
-- ============================================================================

-- 3A (WHERE): Students in Computer Science with GPA >= 8.00
SELECT student_id, full_name, department, gpa, city
FROM Student
WHERE department = 'Computer Science'
  AND gpa >= 8.00
ORDER BY gpa DESC;

-- 3B (IN): Students from Bengaluru, Chennai, or Pune
SELECT student_id, full_name, department, city, gpa
FROM Student
WHERE city IN ('Bengaluru', 'Chennai', 'Pune')
ORDER BY city ASC, full_name ASC;

-- 3C (BETWEEN): Enrollments with marks BETWEEN 80 AND 95
SELECT enrollment_id, student_id, course_id, marks, grade, status
FROM Enrollment
WHERE marks BETWEEN 80 AND 95
ORDER BY marks DESC, enrollment_id ASC;

-- 3D (LIKE): Students whose full_name starts with 'A' and courses matching '%SQL%' or '%Java%'
SELECT student_id, full_name, email, department
FROM Student
WHERE full_name LIKE 'A%'
ORDER BY full_name ASC;

SELECT course_id, course_code, course_name, instructor_name
FROM Course
WHERE course_name LIKE '%SQL%'
   OR course_name LIKE '%Java%'
ORDER BY course_code ASC;

-- ============================================================================
-- REQUIREMENT 4: INNER JOIN AND LEFT JOIN QUERIES
-- ============================================================================

-- 4A (INNER JOIN): Display enrolled student-course details with marks and grades
SELECT s.student_id,
       s.full_name,
       s.department AS student_dept,
       c.course_code,
       c.course_name,
       e.marks,
       e.grade,
       e.status
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course c  ON e.course_id  = c.course_id
ORDER BY s.student_id ASC, c.course_code ASC;

-- 4B (LEFT JOIN): Display ALL students along with any enrolled courses (preserves unenrolled students)
SELECT s.student_id,
       s.full_name,
       s.department,
       COALESCE(c.course_code, 'NOT ENROLLED') AS course_code,
       COALESCE(c.course_name, 'No Course Assigned') AS course_name,
       e.marks
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c     ON e.course_id  = c.course_id
ORDER BY s.student_id ASC, c.course_code ASC;

-- ============================================================================
-- REQUIREMENT 5: COURSE-WISE REPORT USING GROUP BY, HAVING, COUNT, AND AVG
-- ============================================================================

-- 5A: Complete course-wise enrollment & performance summary (all 6 courses)
SELECT c.course_id,
       c.course_code,
       c.course_name,
       c.department,
       COUNT(e.enrollment_id) AS enrolled_students,
       COALESCE(ROUND(AVG(e.marks), 2), 0.00) AS average_marks
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_code, c.course_name, c.department
ORDER BY enrolled_students DESC, average_marks DESC;

-- 5B: Filtered course-wise report with GROUP BY + HAVING (at least 3 students AND avg marks >= 80)
SELECT c.course_id,
       c.course_code,
       c.course_name,
       COUNT(e.enrollment_id) AS enrolled_students,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_code, c.course_name
HAVING COUNT(e.enrollment_id) >= 3
   AND AVG(e.marks) >= 80.00
ORDER BY average_marks DESC;
