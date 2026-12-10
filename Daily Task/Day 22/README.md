# Day 22: Bank Transfer Lab (COMMIT, ROLLBACK, Lost Update & SELECT ... FOR UPDATE)

Hands-on SQL & concurrency lab implementing atomic bank transfers (`COMMIT` and forced-failure `ROLLBACK`), a two-session **Lost Update** anomaly under `READ COMMITTED`, and pessimistic row-level locking via **`SELECT ... FOR UPDATE`**.

---

## Files

- [sql/01_schema_and_seed.sql](sql/01_schema_and_seed.sql): Creates `bank_transfer_db` with `accounts` (`CHECK (balance >= 0.00)`) and `transfer_ledger` (`CHECK (amount > 0.00)`) and seeds 4 accounts (`101` `50000.00`, `102` `20000.00`, `103` `15000.00`, `104` `10000.00`).
- [sql/02_commit_and_rollback_transfers.sql](sql/02_commit_and_rollback_transfers.sql):
  - **Transfer with `COMMIT`:** Moves `5000.00` from `101` (`45000.00`) to `102` (`25000.00`) and logs `COMPLETED` in `transfer_ledger`.
  - **Forced failure with `ROLLBACK`:** Temporarily debits `3000.00` from `103` (`15000.00 -> 12000.00`), triggers failure (`CHECK (balance >= 0.00)` / abort), and runs `ROLLBACK;` to restore `103` back to `15000.00`.
- [sql/03_session_lost_update.sql](sql/03_session_lost_update.sql): Step-by-step commands for **Session A** and **Session B** showing how concurrent reads without locking cause Session B (`+2000.00`) to overwrite Session A (`+3000.00`), leaving `102` at `27000.00` instead of `30000.00`.
- [sql/04_session_select_for_update_fix.sql](sql/04_session_select_for_update_fix.sql): Step-by-step commands for **Session A** and **Session B** using `SELECT ... FOR UPDATE` on account `104` (`10000.00`), forcing Session B to wait until Session A commits (`13000.00`) before applying `+2000.00` (`15000.00`).
- [LAB_OUTPUT.txt](LAB_OUTPUT.txt): Captured two-session concurrent execution output verifying all scenarios.

---

## Verified Two-Session Results (`LAB_OUTPUT.txt`)

| Scenario | Account | Expected | Observed | Behavior Verified |
|---|---|---|---|---|
| Valid Transfer + `COMMIT` (`5000.00`) | `101 -> 102` | `45000.00` / `25000.00` | `45000.00` / `25000.00` | Atomic debit + credit + ledger log persisted |
| Forced Failure + `ROLLBACK` (`-3000.00` then over-debit) | `103` | `15000.00` | `15000.00` | Uncommitted `12000.00` reverted on `CHECK` failure |
| Two-Session Lost Update (`+3000`, `+2000`, no lock) | `102` | `30000.00` | `27000.00` | Session A's `+3000.00` update lost to stale read |
| Two-Session Fix (`SELECT ... FOR UPDATE`) | `104` | `15000.00` | `15000.00` | Session B blocked ~303ms, then read `13000.00` -> `15000.00` |

---

## How to Run in Two MySQL Terminals

1. **Setup & Part 1 (`COMMIT` / `ROLLBACK`):**
   ```powershell
   cd "Daily Task\Day 22"
   mysql -u root -p < "sql\01_schema_and_seed.sql"
   mysql -u root -p < "sql\02_commit_and_rollback_transfers.sql"
   ```
2. **Part 2 & Part 3 (Two MySQL Sessions):**
   - Open **Terminal 1 (Session A)** and **Terminal 2 (Session B)** with `mysql -u root -p bank_transfer_db`.
   - Follow the `[T1]`–`[T5]` step interleaving inside [sql/03_session_lost_update.sql](sql/03_session_lost_update.sql) first, then [sql/04_session_select_for_update_fix.sql](sql/04_session_select_for_update_fix.sql).
