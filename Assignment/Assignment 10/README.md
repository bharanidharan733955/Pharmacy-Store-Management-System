# Assignment 10 — SOLID and Design Patterns

A standalone Java 21 / JUnit 5 project demonstrating Single Responsibility Principle (SRP) refactoring, the Strategy pattern, Constructor Injection with abstractions (DIP), and design pattern trade-offs.

## 1. Single Responsibility Principle (SRP) — Before vs. After

### Violation (`BadOrderProcessor.java`)
[BadOrderProcessor.java](src/main/java/com/assignment10/solid/before/BadOrderProcessor.java) violates SRP because **one class has three unrelated reasons to change**:
1. **Validation rules** (ID format, email check, positive amount)
2. **Database persistence** (storing orders)
3. **Email notification** (formatting/sending confirmation messages)

Changing email wording, switching databases, or modifying validation all force edits to the same class, increasing regression risk and making unit testing harder.

### Refactored Design (`after/`)
Each responsibility lives in its own focused class/interface:
- **`OrderValidator`** — validates `Order` input only.
- **`OrderRepository`** (`InMemoryOrderRepository`) — handles storage only.
- **`EmailNotifier`** (`ConsoleEmailNotifier`) — handles notifications only.
- **`DiscountStrategy`** (`NoDiscountStrategy`, `PercentageDiscountStrategy`, `FlatDiscountStrategy`) — interchangeable discount calculation.
- **`OrderService`** — coordinates the workflow using **constructor injection** of abstractions (`OrderRepository`, `EmailNotifier`, `DiscountStrategy`).

```mermaid
classDiagram
    class BadOrderProcessor {
        +processOrder(orderId, email, amount)
    }

    class OrderService {
        -OrderValidator validator
        -OrderRepository orderRepository
        -EmailNotifier emailNotifier
        -DiscountStrategy discountStrategy
        +processOrder(Order) double
    }
    class OrderValidator {
        +validate(Order)
    }
    class OrderRepository {
        <<interface>>
        +save(Order, double)
        +findFinalAmountById(String) Optional
    }
    class InMemoryOrderRepository
    class EmailNotifier {
        <<interface>>
        +sendOrderConfirmation(String, String, double)
    }
    class ConsoleEmailNotifier
    class DiscountStrategy {
        <<interface>>
        +applyDiscount(double) double
    }
    class NoDiscountStrategy
    class PercentageDiscountStrategy
    class FlatDiscountStrategy

    OrderService --> OrderValidator
    OrderService --> OrderRepository
    OrderService --> EmailNotifier
    OrderService --> DiscountStrategy
    OrderRepository <|.. InMemoryOrderRepository
    EmailNotifier <|.. ConsoleEmailNotifier
    DiscountStrategy <|.. NoDiscountStrategy
    DiscountStrategy <|.. PercentageDiscountStrategy
    DiscountStrategy <|.. FlatDiscountStrategy
```

## 2. Strategy Pattern & Constructor Injection

`OrderService` depends on the `DiscountStrategy` interface rather than `if/else` pricing branches or a concrete class:

```java
OrderService service = new OrderService(
    new OrderValidator(),
    new InMemoryOrderRepository(),
    new ConsoleEmailNotifier(),
    new PercentageDiscountStrategy(10) // swap freely with NoDiscountStrategy or FlatDiscountStrategy
);
```

- Adding a new discount rule (e.g., `SeniorCitizenDiscountStrategy`) requires **no edits** to `OrderService` (Open/Closed Principle).
- Tests can inject lightweight fakes/mocks for `OrderRepository` and `EmailNotifier`.

## 3. Appropriate Use Cases for Four Core Patterns

| Pattern | Good Real-World Use Case (Pharmacy / Order System) | Why It Fits |
|---------|-----------------------------------------------------|-------------|
| **Factory** | Creating notification senders (`EMAIL`, `SMS`, `WHATSAPP`) or payment handlers (`CASH`, `CARD`, `UPI`) from a config/request type. | Centralizes object creation logic so callers don't scatter `new` calls with `switch` statements. |
| **Adapter** | Wrapping an external GST/payment gateway SDK whose method signatures don't match your internal `PaymentGateway` interface. | Keeps third-party API quirks isolated from core domain services. |
| **Repository** | `OrderRepository` / `MedicineRepository` abstracting SQL/JPA persistence behind collection-like methods (`save`, `findById`). | Decouples business logic from database technology and simplifies unit testing. |
| **Builder** | Constructing an `Order` or `Invoice` with many optional fields (discounts, prescription ref, notes, delivery address). | Avoids telescoping constructors and guarantees immutable, readable object creation (`Order.builder()...build()`). |

## 4. Why Unnecessary Patterns Hurt Maintainability

Introducing a design pattern without a real design need (**over-engineering / speculative generality**) creates:
- **Unnecessary indirection:** Simple logic becomes split across extra interfaces, factories, and wrappers, making code harder to read and trace during debugging.
- **Higher cognitive load:** New developers must learn the abstraction layer before understanding a 5-line feature.
- **Change amplification:** Adding a single field can require editing an interface, implementation, factory, builder, and adapter instead of one class.
- **Premature abstraction:** Guessing future requirements often produces the *wrong* abstraction, which is more expensive to undo than refactoring straightforward code later (YAGNI).

**Rule of thumb:** Start simple; introduce a pattern when concrete duplication, change pressure, or coupling actually appears.

## How to Run Tests

```powershell
mvn -o -f "Assignment\Assignment 10\pom.xml" test
```

Verified test suite: [SolidAndPatternsTest.java](src/test/java/com/assignment10/solid/SolidAndPatternsTest.java).
