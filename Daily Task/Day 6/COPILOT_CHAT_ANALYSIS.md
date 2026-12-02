# Copilot Chat Stack Trace Evaluation Report

Notes from testing GitHub Copilot Chat on two stack traces produced by the Day 6 Order Processor (`InvalidQuantityException` and chained `InsufficientStockException` / `InventorySyncException`).

## Setup

- Project: Day 6 Order Processor (Core Java 21)
- Tool: GitHub Copilot Chat (GPT-4o)

## Case 1: Unchecked `InvalidQuantityException`

### Stack Trace Tested
```text
com.pharmacy.order.exception.InvalidQuantityException: Invalid quantity [-12] for item 'MED-102': Quantity must be strictly positive (greater than 0)
	at com.pharmacy.order.service.OrderProcessor.validateOrder(OrderProcessor.java:54)
	at com.pharmacy.order.service.OrderProcessor.processOrder(OrderProcessor.java:89)
	at com.pharmacy.order.app.OrderProcessorApp.main(OrderProcessorApp.java:69)
```

### Evaluation
| Area | What Copilot Got Right | What Copilot Missed / Got Wrong |
|---|---|---|
| Root Cause | Identified negative quantity `-12` on `MED-102`. | Did not account for pharmacy max-quantity rules. |
| Call Stack | Traced `main -> processOrder -> validateOrder`. | Missed the multi-catch block handling both exception types. |
| Exception Handling | Noted `InvalidQuantityException` is unchecked. | Suggested `catch (Exception e)`, which swallows unexpected errors. |
| Audit Trail | Noted execution stops on throw. | Ignored the `finally` block that still logs the `REJECTED` audit entry. |

## Case 2: Chained `InsufficientStockException` / `InventorySyncException`

### Stack Trace Tested
```text
com.pharmacy.order.exception.InsufficientStockException: Failed to reserve stock for SKU [ERR_SYNC_105] due to warehouse sync failure
	at com.pharmacy.order.service.InventoryService.checkAndReserveStock(InventoryService.java:49)
	at com.pharmacy.order.service.OrderProcessor.processOrder(OrderProcessor.java:93)
	at com.pharmacy.order.app.OrderProcessorApp.main(OrderProcessorApp.java:113)
Caused by: com.pharmacy.order.exception.InventorySyncException: Database connection timed out after 3000ms while locking SKU ERR_SYNC_105
	at com.pharmacy.order.service.InventoryService.checkAndReserveStock(InventoryService.java:42)
	... 2 more
```

### Evaluation
| Area | What Copilot Got Right | What Copilot Missed / Got Wrong |
|---|---|---|
| Root Cause | Pinpointed the 3000ms timeout at `InventoryService.java:42`. | Treated the simulated test SKU `ERR_SYNC_105` as a real DB outage. |
| Framework Context | Matched line numbers accurately. | Suggested Spring `@Retryable` and `application.properties` in a plain Java project with no Spring dependencies. |
| HTTP Mapping | Recognized client notification is needed. | Suggested HTTP 400 instead of 503/500 for an internal timeout. |
| Rollback & Audit | Noted the order failed. | Missed rolling back earlier reserved items and logging `getRootCause()` in `finally`. |

## Takeaways

1. Double-check AI fixes against actual dependencies so framework annotations are not pasted into plain Java code.
2. Keep infrastructure failures (timeouts -> 503) separate from client validation errors (400).
3. Ensure rollback and `finally` audit logging are preserved around partial failures.
