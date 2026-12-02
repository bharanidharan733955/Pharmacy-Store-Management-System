# Day 8: Employee Directory (Maps, Comparable, Comparator & Object Contract)

Core Java lab covering `HashMap` lookup, `Map.merge()` aggregation, `TreeMap` reporting, `Comparable` natural ordering, multi-level `Comparator` chaining, and the `equals`/`hashCode` contract.

## Concepts Covered

1. **`HashMap` Lookup (`Map<Integer, Employee>`)**: $O(1)$ lookup by employee ID using `Optional<Employee>` for missing entries.
2. **Aggregation with `Map.merge()`**: Counts department headcounts (`Integer::sum`) and sums payroll (`Double::sum`).
3. **`TreeMap` Report (`NavigableMap<String, DepartmentAnalytics>`)**: Sorts departments alphabetically and supports `firstKey()`, `lastKey()`, and `subMap()`.
4. **`Comparable<Employee>`**: Natural ordering by `id` ascending, consistent with `equals()` and compatible with `TreeSet` and `Collections.binarySearch()`.
5. **Top-5 Salary `Comparator` Chain**: Ranks by salary descending, then name, department, and ID ascending; implemented with both Stream sorting and a bounded `PriorityQueue` min-heap.
6. **Missing `hashCode()` Demo & Fix**: Reproduces lookup failures in `HashMap` and duplicate entries in `HashSet` using `BuggyEmployeeKey`, then fixes them in `FixedEmployeeKey`.

## Package Layout

```text
Day 8/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/employee/directory/
    │   ├── app/EmployeeDirectoryApp.java
    │   ├── model/
    │   │   ├── BuggyEmployeeKey.java
    │   │   ├── DepartmentAnalytics.java
    │   │   ├── Employee.java
    │   │   └── FixedEmployeeKey.java
    │   └── service/
    │       ├── EmployeeDirectoryService.java
    │       └── HashCodeBugDemonstrator.java
    └── test/java/com/employee/directory/
        ├── TestRunner.java
        └── service/EmployeeDirectoryTest.java
```

## Build & Run

```bash
mvn clean test
mvn exec:java
```
