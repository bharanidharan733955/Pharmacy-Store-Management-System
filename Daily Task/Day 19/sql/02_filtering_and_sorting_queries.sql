USE company_hr_db;

-- Q1: Find all employees whose salary is BETWEEN 60,000 and 100,000, sorted by salary descending.
SELECT emp_id, first_name, last_name, dept_id, salary
FROM employees
WHERE salary BETWEEN 60000.00 AND 100000.00
ORDER BY salary DESC, emp_id ASC;

-- Q2: List employees whose first name starts with 'A' (LIKE 'A%'), sorted alphabetically.
SELECT emp_id, first_name, last_name, email, dept_id
FROM employees
WHERE first_name LIKE 'A%'
ORDER BY first_name ASC, last_name ASC;

-- Q3: Retrieve employees in departments IN ('ENG', 'QA', 'PHARM'), ordered by department then salary descending.
SELECT emp_id, first_name, last_name, dept_id, job_title, salary
FROM employees
WHERE dept_id IN ('ENG', 'QA', 'PHARM')
ORDER BY dept_id ASC, salary DESC;

-- Q4: Find top-level department heads who have no manager (manager_id IS NULL), ordered by hire date ascending.
SELECT emp_id, first_name, last_name, dept_id, job_title, hire_date
FROM employees
WHERE manager_id IS NULL
ORDER BY hire_date ASC;

-- Q5: Find ACTIVE employees in Finance ('FIN') or Logistics ('LOG') earning at least 75,000 (AND/OR precedence).
SELECT emp_id, first_name, last_name, dept_id, status, salary
FROM employees
WHERE (dept_id = 'FIN' OR dept_id = 'LOG')
  AND status = 'ACTIVE'
  AND salary >= 75000.00
ORDER BY salary DESC;

-- Q6: List employees who are NOT INACTIVE and NOT in Logistics ('LOG'), ordered by most recent hire date.
SELECT emp_id, first_name, last_name, dept_id, status, hire_date
FROM employees
WHERE status <> 'INACTIVE'
  AND dept_id NOT IN ('LOG')
ORDER BY hire_date DESC;

-- Q7: Find employees hired between 2022-01-01 and 2024-12-31, ordered chronologically.
SELECT emp_id, first_name, last_name, dept_id, hire_date
FROM employees
WHERE hire_date BETWEEN '2022-01-01' AND '2024-12-31'
ORDER BY hire_date ASC, emp_id ASC;

-- Q8: Find employees whose job title contains 'Lead' or 'Manager', sorted by salary descending.
SELECT emp_id, first_name, last_name, job_title, salary
FROM employees
WHERE job_title LIKE '%Lead%'
   OR job_title LIKE '%Manager%'
ORDER BY salary DESC;

-- Q9: Show the top 5 highest-paid ACTIVE employees using ORDER BY + LIMIT.
SELECT emp_id, first_name, last_name, dept_id, salary
FROM employees
WHERE status = 'ACTIVE'
ORDER BY salary DESC, emp_id ASC
LIMIT 5;

-- Q10: Paginate salary rankings: show employees ranked 6th through 10th by salary (LIMIT 5 OFFSET 5).
SELECT emp_id, first_name, last_name, dept_id, salary
FROM employees
ORDER BY salary DESC, emp_id ASC
LIMIT 5 OFFSET 5;

-- Q11: Join employees and departments to list all Engineering staff with office location, sorted by last_name, first_name.
SELECT e.emp_id, e.first_name, e.last_name, d.dept_name, d.location, e.salary
FROM employees e
JOIN departments d ON e.dept_id = d.dept_id
WHERE d.dept_name = 'Engineering'
ORDER BY e.last_name ASC, e.first_name ASC;

-- Q12: Calculate a 10% projected bonus for ACTIVE employees earning under 70,000, sorted by bonus descending.
SELECT emp_id, first_name, last_name, salary, ROUND(salary * 0.10, 2) AS projected_bonus
FROM employees
WHERE status = 'ACTIVE'
  AND salary < 70000.00
ORDER BY projected_bonus DESC, emp_id ASC;
