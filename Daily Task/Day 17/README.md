# Day 17: Shape & Invoice Lab

Java 21 module demonstrating sealed interfaces with record pattern-matching switches, text-block email templates, `List.of` immutability (`UnsupportedOperationException`), and `String.strip()` / `String.isBlank()` input cleaning.

## Implemented Components

- **Sealed Hierarchy & Exhaustive Switch**:
  - `Shape` (`sealed interface`) permits `Circle`, `Rectangle`, and `Triangle` records.
  - `ShapeAreaCalculator.calculateArea(Shape)` uses a record-pattern `switch` expression without a `default` branch.
- **Input Cleaning (`InputSanitizer`)**:
  - Uses `isBlank()` and `strip()` to reject whitespace-only strings and strip Unicode whitespace (`\u2003`, tabs, spaces).
- **`List.of` Immutability**:
  - Demonstrates `UnsupportedOperationException` on `List.of(...).add(...)` and copying into `ArrayList` when mutability is required.
- **Invoice Email Template (`InvoiceEmailRenderer`)**:
  - Formats multi-line itemized invoice emails using a Java text block (`""" ... """`) and `.formatted(...)`.

## Build, Run & Test

From `Daily Task/Day 17`:

```powershell
# Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# Run demo app
java -cp bin com.shapeinvoice.app.ShapeAndInvoiceApp

# Compile and run unit tests (5 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.shapeinvoice.TestRunner
```
