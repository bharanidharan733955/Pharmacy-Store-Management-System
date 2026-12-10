-- Day 22: Part 3 - Fixing the Lost Update using SELECT ... FOR UPDATE (Row-Level Locking)
-- Run Session A and Session B in two separate MySQL terminals in numbered order (T1 -> T5).
-- Target account 104 starts with balance = 10000.00 (expected after +3000 and +2000 = 15000.00).

-- ============================================================================
-- SESSION A (Terminal 1)                      | SESSION B (Terminal 2)
-- ============================================================================

-- [T1] Session A acquires an exclusive row lock (FOR UPDATE) and reads 10000.00
USE bank_transfer_db;
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT balance INTO @bal_a
FROM accounts
WHERE account_id = 104
FOR UPDATE;
SELECT @bal_a AS session_a_locked_balance;

-- [T2] Session B attempts SELECT ... FOR UPDATE on account_id = 104 -> BLOCKS until Session A commits!
-- Run in Session B:
--   USE bank_transfer_db;
--   SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
--   START TRANSACTION;
--   SELECT balance INTO @bal_b
--   FROM accounts
--   WHERE account_id = 104
--   FOR UPDATE;

-- [T3] Session A deposits +3000.00 (10000 + 3000 = 13000.00) and commits (releases lock)
UPDATE accounts
SET balance = @bal_a + 3000.00
WHERE account_id = 104;
COMMIT;

-- [T4] Session B immediately unblocks, reads the committed balance 13000.00,
-- deposits +2000.00 (13000 + 2000 = 15000.00), and commits!
-- Run in Session B:
--   UPDATE accounts
--   SET balance = @bal_b + 2000.00
--   WHERE account_id = 104;
--   COMMIT;

-- [T5] Verify NO update was lost: final balance is 15000.00!
SELECT account_id, account_number, holder_name, balance
FROM accounts
WHERE account_id = 104;
