-- Day 22: Part 2 - Demonstrating a Lost Update across Two Concurrent MySQL Sessions
-- Run Session A and Session B in two separate MySQL terminals in the numbered order (T1 -> T6).
-- Initial balance on account 102 after Part 1: 25000.00

-- ============================================================================
-- SESSION A (Terminal 1)                      | SESSION B (Terminal 2)
-- ============================================================================

-- [T1] Session A starts and reads balance (25000.00)
USE bank_transfer_db;
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT @bal_a := balance AS session_a_read_balance
FROM accounts
WHERE account_id = 102;

-- [T2] Session B starts and ALSO reads stale balance (25000.00, NOT blocked!)
-- Run in Session B:
--   USE bank_transfer_db;
--   SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
--   START TRANSACTION;
--   SELECT @bal_b := balance AS session_b_read_balance
--   FROM accounts
--   WHERE account_id = 102;

-- [T3] Session A deposits +3000.00 based on @bal_a (25000 + 3000 = 28000.00) and commits
UPDATE accounts
SET balance = @bal_a + 3000.00
WHERE account_id = 102;
COMMIT;

-- [T4] Session B deposits +2000.00 based on STALE @bal_b (25000 + 2000 = 27000.00) and commits!
-- Run in Session B:
--   UPDATE accounts
--   SET balance = @bal_b + 2000.00
--   WHERE account_id = 102;
--   COMMIT;

-- [T5] Observe Lost Update: balance is 27000.00 instead of 30000.00!
-- Session A's +3000.00 update was silently overwritten by Session B.
SELECT account_id, account_number, holder_name, balance
FROM accounts
WHERE account_id = 102;
