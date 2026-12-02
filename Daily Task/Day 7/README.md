# Day 7: Library Waitlist (Java Collections Lab)

Core Java collections exercise built around a library catalogue, waitlist queues, loan tracking, and list benchmarking.

## Collections Used

| Concept | Collection | Usage |
|---|---|---|
| Ordered Catalogue | `ArrayList` | Indexed book storage in `CatalogueService`. |
| ISBN Deduplication | `LinkedHashSet` | Rejects duplicate ISBNs while keeping insertion order. |
| FIFO Waitlist | `ArrayDeque` | First-come, first-served request queue in `WaitlistService`. |
| Priority Waitlist | `PriorityQueue` | Serves Faculty before Research, Student, and Guest (`Comparable`). |
| Safe Removal | `Iterator.remove()` | Removes overdue loans in `BorrowService` without `ConcurrentModificationException`. |
| Timing Benchmark | `ArrayList` vs `LinkedList` | Compares tail append, head insert, middle insert, and random `get(i)` over 50,000 items. |

## Package Layout

```text
Day 7/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/library/
    │   ├── app/LibraryApp.java
    │   ├── benchmark/ListPerformanceBenchmark.java
    │   ├── model/
    │   │   ├── Book.java
    │   │   ├── BorrowRecord.java
    │   │   ├── PatronType.java
    │   │   └── WaitlistRequest.java
    │   └── service/
    │       ├── BorrowService.java
    │       ├── CatalogueService.java
    │       └── WaitlistService.java
    └── test/java/com/library/
        ├── TestRunner.java
        └── service/LibraryCollectionsTest.java
```

## Benchmark Summary (50,000 elements)

- **Head Insert (index 0)**: `LinkedList` (~2.7 ms) is much faster than `ArrayList` (~142.9 ms).
- **Middle Insert (n/2)**: `ArrayList` (~57.8 ms) beats `LinkedList` (~1028.0 ms) due to traversal cost.
- **Random `get(i)`**: `ArrayList` (~1.4 ms) beats `LinkedList` (~863.0 ms).

## Build & Run

```bash
mvn clean test
mvn exec:java
```
