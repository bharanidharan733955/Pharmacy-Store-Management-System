-- Day 22: Bank Transfer Lab - Schema and Seed Data
CREATE DATABASE IF NOT EXISTS bank_transfer_db;
USE bank_transfer_db;

DROP TABLE IF EXISTS transfer_ledger;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id     INT           PRIMARY KEY,
    account_number VARCHAR(20)   NOT NULL UNIQUE,
    holder_name    VARCHAR(80)   NOT NULL,
    account_type   VARCHAR(20)   NOT NULL CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    balance        DECIMAL(12,2) NOT NULL CHECK (balance >= 0.00)
);

CREATE TABLE transfer_ledger (
    tx_id           INT           PRIMARY KEY AUTO_INCREMENT,
    from_account_id INT           NOT NULL,
    to_account_id   INT           NOT NULL,
    amount          DECIMAL(12,2) NOT NULL CHECK (amount > 0.00),
    status          VARCHAR(20)   NOT NULL CHECK (status IN ('COMPLETED', 'ROLLED_BACK', 'FAILED')),
    remarks         VARCHAR(150)  NOT NULL,
    CONSTRAINT fk_ledger_from FOREIGN KEY (from_account_id) REFERENCES accounts(account_id),
    CONSTRAINT fk_ledger_to   FOREIGN KEY (to_account_id)   REFERENCES accounts(account_id)
);

INSERT INTO accounts (account_id, account_number, holder_name, account_type, balance) VALUES
    (101, 'AC-1001', 'Aarav Sharma',  'SAVINGS', 50000.00),
    (102, 'AC-1002', 'Priya Menon',   'SAVINGS', 20000.00),
    (103, 'AC-1003', 'Rohan Verma',   'CURRENT', 15000.00),
    (104, 'AC-1004', 'Sneha Nair',    'SAVINGS', 10000.00);
