# Day 14: Sales Analytics

Stream analytics over 1,000 generated orders in Core Java 21, including a sequential vs. parallel stream timing comparison on a CPU-bound calculation.

## Analytics Implemented

1. **Revenue by Category**: `Collectors.groupingBy(OrderLine::category, TreeMap::new, Collectors.summingDouble(OrderLine::lineRevenue))`.
2. **Top 3 Customers**: Groups spend per customer via `Collectors.summingDouble(Order::totalRevenue)`, sorts descending, and limits to 3.
3. **Orders Partitioned by Status**: `Collectors.partitioningBy(Order::isCompleted)` splits completed vs. non-completed orders.
4. **Average Basket Size**: `mapToInt(Order::totalUnits).average()`.
5. **Comma-Joined Product List**: Distinct sorted product names joined with `Collectors.joining(", ")`.
6. **Sequential vs. Parallel Timing**: Runs `SalesAnalyticsService::cpuHeavyScore` (15,000 trig/sqrt iterations per order) across 1,000 orders using `.stream()` vs. `.parallelStream()` after JIT warm-up.

## Build, Run & Test

From `Daily Task/Day 14`:

```powershell
# Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# Run Sales Analytics app
java -cp bin com.analytics.app.SalesAnalyticsApp

# Compile and run unit tests (6 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.analytics.TestRunner
```
