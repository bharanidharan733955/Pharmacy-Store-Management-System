# Day 9: Generic Toolkit & Try-With-Resources / AutoCloseable Lab

A Core Java 21 module demonstrating **Generics**, **PECS Wildcards**, **`try-with-resources` CSV parsing**, and **custom `AutoCloseable` LIFO close-order & suppressed exception handling**.

---

## 1. Concepts Implemented

| # | Component | File | Key Concept |
|---|---|---|---|
| 1 | `Pair<K, V>` | `src/main/java/com/toolkit/generic/Pair.java` | Immutable generic key-value pair with `Pair.of()`, `swap()`, `equals()`, and `hashCode()`. |
| 2 | `Box<T extends Number>` | `src/main/java/com/toolkit/generic/Box.java` | Upper-bounded numeric box with cross-type `add(Box<? extends Number>)` and `compareNumeric()`. |
| 3 | `<T extends Comparable<T>> max()` | `src/main/java/com/toolkit/generic/GenericUtils.java` | Generic `max(T, T)` and `max(Collection<T>)` supporting `Integer`, `String`, and `Product`. |
| 4 | Wildcard Methods (PECS) | `src/main/java/com/toolkit/generic/WildcardUtils.java` | Unbounded `?` (`formatAll`), `? extends Number` (`sumNumbers`, `averageNumbers`), `? super Integer` (`appendIntegers`), and `copyMatching` (Producer Extends, Consumer Super). |
| 5 | `products.csv` Reader | `src/main/java/com/toolkit/io/ProductCsvReader.java` | Reads `data/products.csv` via `try (BufferedReader ...)` with automatic UTF-8 resource closure and validation. |
| 6 | Custom `AutoCloseable` | `src/main/java/com/toolkit/io/ManagedResource.java` | Tracks `OPEN` / `USE` / `CLOSE` events proving reverse-declaration (LIFO) close order and `Throwable.getSuppressed()` behavior. |

---

## 2. How to Build, Run & Test

From `Daily Task/Day 9` (or workspace root adjusting paths):

```powershell
# 1. Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# 2. Run Console Demo
java -cp bin com.toolkit.app.GenericToolkitApp

# 3. Compile & Run Unit Tests (13 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.toolkit.TestRunner
```
