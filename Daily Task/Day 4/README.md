# Day 4: Bank Account System & Debugging Lab

Core Java OOP implementation of a bank account system using Java 21 and Maven, paired with an IDE debugging exercise (conditional breakpoints, watch expressions, and Hot Code Replace).

## Implemented Features

1. **Encapsulation**: Private fields (`accountNumber`, `accountHolderName`, `balance`, `accountType`) with validation in constructors and methods.
2. **Static Account Counter**: Tracks `totalAccounts` to generate sequential IDs (`ACC-0001`, `ACC-0002`, ...).
3. **3-Level Constructor Chaining (`this(...)`)**:
   - `BankAccount(String name)` delegates with default balance `1000.00`.
   - `BankAccount(String name, double initialBalance)` delegates with default type `"SAVINGS"`.
   - `BankAccount(String name, double initialBalance, String accountType)` validates inputs and initializes the account.
4. **Account Operations**: `deposit(double)` and `withdraw(double)` validate positive amounts and available balance.
5. **Object Equality**: `equals()` and `hashCode()` overridden based on `accountNumber`.

## Package Layout

```text
Day 4/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/bank/
    │   ├── app/BankAccountApp.java
    │   ├── model/BankAccount.java
    │   └── service/
    │       ├── AccountNotFoundException.java
    │       ├── BankAccountService.java
    │       └── InsufficientBalanceException.java
    └── test/java/com/bank/
        ├── model/BankAccountTest.java
        └── service/BankAccountServiceTest.java
```

## Debugging Lab Notes (HCR)

1. Open `BankAccount.java` and place a conditional breakpoint inside `withdrawWithPlantedBug()` with condition `amount > 500.00`.
2. Add watch expressions for `this.balance`, `amount`, and `this.balance - amount`.
3. When paused at the breakpoint, fix `this.balance += amount;` to `this.balance -= amount;` and save so the debugger hot-swaps the updated bytecode.

## Build & Run

```bash
mvn clean test
mvn exec:java
```
