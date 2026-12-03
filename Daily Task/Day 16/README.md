# Day 16: Price Aggregator

Core Java 21 concurrency exercise comparing sequential supplier calls, `ExecutorService` + `Callable`, and `CompletableFuture.allOf` with `.exceptionally(...)` failure fallback across 3 simulated slow suppliers (1–2 s latency).

## Implemented Modes

1. **Sequential (`fetchSequentially`)**: Queries each `SupplierClient` one after another; total runtime equals the sum of supplier latencies (~4.5 s for 1.1 s + 1.5 s + 1.9 s).
2. **`ExecutorService` + `Callable` (`fetchWithExecutorService`)**: Submits 3 `Callable<SupplierQuote>` tasks to a fixed thread pool via `executor.invokeAll(...)`; runtime drops to the slowest supplier (~1.9 s).
3. **`CompletableFuture.allOf` + `exceptionally` (`fetchWithCompletableFuture`)**: Runs `CompletableFuture.supplyAsync(...)` per supplier, recovers from a failing supplier via `.exceptionally(...)` returning a fallback `SupplierQuote`, joins via `CompletableFuture.allOf(...)`, and selects the lowest available quote.

## Build, Run & Test

From `Daily Task/Day 16`:

```powershell
# Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# Run Price Aggregator timing demo
java -cp bin com.aggregator.app.PriceAggregatorApp

# Compile and run unit tests (4 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.aggregator.TestRunner
```
