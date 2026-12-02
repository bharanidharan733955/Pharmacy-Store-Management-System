# Day 5: Payment Processing Hierarchy & Git Workflow

Java OOP payment hierarchy (`Payment`, `Refundable`, `CardPayment`, `UpiPayment`, `CashPayment`) combined with a Git merge-conflict and rebase exercise.

## Design Overview

- **Abstract Base Class (`Payment`)**: Holds `transactionId`, `amount`, `timestamp`, `status`, and `refundedAmount`, with abstract `processPayment()` and `getPaymentChannelDetails()`.
- **Interface (`Refundable`)**: Declares `processRefund()`, `getMaxRefundableAmount()`, `isEligibleForRefund()`, and default `calculateRefundFee()`.
- **Subclasses**:
  - `CardPayment`: Masked card formatting (`****-****-****-5678`), PIN check, 1.5% processing fee, 2% reward points, and card refunds.
  - `UpiPayment`: VPA (`@`) validation, reference generation, Auto-Pay mandate overload, and UPI refunds.
  - `CashPayment`: Tendered amount validation, change calculation, and register refunds.
- **Overloaded `pay(...)` Methods**: Supports default amount, custom amount, multi-currency, PIN-authorized, discounted, Auto-Pay mandate, and promo code payments.

## Git Merge Conflict & Rebase Summary

1. Created two branches off `main`: `feature/student1-card-fees` (1.5% processing fee) and `feature/student2-card-rewards` (2% reward points).
2. Merged `feature/student1-card-fees`, then merged `feature/student2-card-rewards` and resolved the conflict in `CardPayment.processPayment()` to keep both fee and reward logic.
3. Rebased `feature/student-upi-rebase` onto `main` and fast-forward merged it for a linear history.

## Build & Run

```bash
# Maven
mvn clean test
mvn exec:java

# Direct javac / java
javac -d bin -sourcepath src/main/java src/main/java/com/payment/app/PaymentApp.java
java -cp bin com.payment.app.PaymentApp
```
