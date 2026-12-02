package com.bank.model;

import java.util.Objects;

public class BankAccount {

    private static int totalAccounts = 0;

    private final String accountNumber;
    private String accountHolderName;
    private double balance;
    private String accountType;

    public BankAccount(String accountHolderName) {
        this(accountHolderName, 1000.00);
    }

    public BankAccount(String accountHolderName, double initialBalance) {
        this(accountHolderName, initialBalance, "SAVINGS");
    }

    public BankAccount(String accountHolderName, double initialBalance, String accountType) {
        if (accountHolderName == null || accountHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name cannot be null or empty.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        if (accountType == null || accountType.trim().isEmpty()) {
            throw new IllegalArgumentException("Account type cannot be null or empty.");
        }

        totalAccounts++;
        this.accountNumber = "ACC-" + String.format("%04d", totalAccounts);
        this.accountHolderName = accountHolderName.trim();
        this.balance = initialBalance;
        this.accountType = accountType.trim().toUpperCase();
    }

    public double deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be strictly positive.");
        }
        this.balance += amount;
        return this.balance;
    }

    public double withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be strictly positive.");
        }
        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds. Current balance: ₹" + this.balance);
        }

        this.balance -= amount;
        return this.balance;
    }

    public double withdrawWithPlantedBug(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be strictly positive.");
        }
        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds. Current balance: ₹" + this.balance);
        }

        this.balance += amount;
        return this.balance;
    }

    public static int getTotalAccounts() {
        return totalAccounts;
    }

    public static void resetTotalAccounts() {
        totalAccounts = 0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        if (accountHolderName == null || accountHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name cannot be null or empty.");
        }
        this.accountHolderName = accountHolderName.trim();
    }

    public double getBalance() {
        return balance;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        if (accountType == null || accountType.trim().isEmpty()) {
            throw new IllegalArgumentException("Account type cannot be null or empty.");
        }
        this.accountType = accountType.trim().toUpperCase();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BankAccount that = (BankAccount) o;
        return Objects.equals(accountNumber, that.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }

    @Override
    public String toString() {
        return String.format("BankAccount [Account No: %s | Holder: %s | Type: %s | Balance: ₹%.2f]",
                accountNumber, accountHolderName, accountType, balance);
    }
}
