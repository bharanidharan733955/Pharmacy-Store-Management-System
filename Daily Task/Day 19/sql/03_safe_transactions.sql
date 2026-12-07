USE company_hr_db;

SET SQL_SAFE_UPDATES = 1;

-- ============================================================================
-- PRACTICE 1: PREVIEW WITH SELECT -> UPDATE IN TRANSACTION -> ROLLBACK MISTAKE
-- ============================================================================
START TRANSACTION;

-- Step 1: Preview target rows before mutating
SELECT emp_id, first_name, last_name, dept_id, salary
FROM employees
WHERE dept_id = 'QA' AND status = 'ACTIVE'
ORDER BY emp_id;

-- Step 2: Safe update referencing primary key range to satisfy SQL_SAFE_UPDATES = 1
UPDATE employees
SET salary = ROUND(salary * 1.15, 2)
WHERE emp_id IN (1004, 1019, 1020, 1021, 1022)
  AND dept_id = 'QA';

-- Step 3: Inspect inside the transaction (realized 15% exceeded budget)
SELECT emp_id, first_name, salary
FROM employees
WHERE dept_id = 'QA'
ORDER BY emp_id;

-- Step 4: Roll back so original salaries remain untouched
ROLLBACK;

-- Verify rollback restored original values
SELECT emp_id, first_name, salary
FROM employees
WHERE dept_id = 'QA'
ORDER BY emp_id;

-- ============================================================================
-- PRACTICE 2: SAVEPOINT -> PARTIAL ROLLBACK -> SAFE PK UPDATE -> COMMIT
-- ============================================================================
START TRANSACTION;

-- Step 1: Give active Engineering developer 1008 and 1009 a 5% merit raise
SELECT emp_id, first_name, salary
FROM employees
WHERE emp_id IN (1008, 1009);

UPDATE employees
SET salary = ROUND(salary * 1.05, 2)
WHERE emp_id IN (1008, 1009)
  AND status = 'ACTIVE';

SAVEPOINT after_eng_merit_raise;

-- Step 2: Accidental department transfer / salary cut on emp_id 1028
UPDATE employees
SET dept_id = 'FIN', salary = 50000.00
WHERE emp_id = 1028;

SELECT emp_id, first_name, dept_id, salary
FROM employees
WHERE emp_id IN (1008, 1009, 1028);

-- Step 3: Undo only the accidental change while preserving the Engineering raise
ROLLBACK TO SAVEPOINT after_eng_merit_raise;

-- Step 4: Safe status cleanup on inactive record by Primary Key
SELECT emp_id, first_name, status
FROM employees
WHERE emp_id = 1030;

UPDATE employees
SET status = 'ACTIVE'
WHERE emp_id = 1030;

-- Step 5: Verify final state before committing permanently
SELECT emp_id, first_name, dept_id, salary, status
FROM employees
WHERE emp_id IN (1008, 1009, 1028, 1030)
ORDER BY emp_id;

COMMIT;
