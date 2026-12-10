-- Day 22: Part 1 - Bank Transfer with COMMIT & Forced Failure with ROLLBACK
USE bank_transfer_db;

-- ============================================================================
-- SCENARIO 1: VALID TRANSFER WITH COMMIT (101 -> 102 for 5000.00)
-- ============================================================================
SELECT account_id, account_number, holder_name, balance
FROM accounts
WHERE account_id IN (101, 102)
ORDER BY account_id;

START TRANSACTION;

UPDATE accounts
SET balance = balance - 5000.00
WHERE account_id = 101;

UPDATE accounts
SET balance = balance + 5000.00
WHERE account_id = 102;

INSERT INTO transfer_ledger (from_account_id, to_account_id, amount, status, remarks)
VALUES (101, 102, 5000.00, 'COMPLETED', 'Monthly rent transfer');

COMMIT;

-- Verify committed balances: 101 = 45000.00, 102 = 25000.00
SELECT account_id, account_number, holder_name, balance
FROM accounts
WHERE account_id IN (101, 102)
ORDER BY account_id;

-- ============================================================================
-- SCENARIO 2: FORCED FAILURE WITH ROLLBACK (103 debit fails before completion)
-- ============================================================================
SELECT account_id, account_number, holder_name, balance
FROM accounts
WHERE account_id IN (103, 104)
ORDER BY account_id;

START TRANSACTION;

-- Step 1: Debit 3000.00 from account 103 (15000.00 -> 12000.00 temporarily)
UPDATE accounts
SET balance = balance - 3000.00
WHERE account_id = 103;

-- Step 2: Forced failure (e.g., violating CHECK balance >= 0 or invalid target FK)
-- Running this statement causes an error, prompting the transaction to ROLLBACK:
--   UPDATE accounts SET balance = balance - 50000.00 WHERE account_id = 103;
-- Or an application-level abort:
ROLLBACK;

-- Verify account 103 is restored to 15000.00 and account 104 stays 10000.00
SELECT account_id, account_number, holder_name, balance
FROM accounts
WHERE account_id IN (103, 104)
ORDER BY account_id;
