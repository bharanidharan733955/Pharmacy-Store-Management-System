# Day 15: Subscription Calculator & Optional Lookup Refactor

Core Java 21 module using `java.time` (`LocalDate`, `Period`, `ZonedDateTime`, `ChronoUnit`, `Clock`) for subscription timelines and IST/UTC conversions, plus refactoring a null-returning lookup service to `Optional` with `orElseThrow` and a custom exception.

## Implemented Components

- **Subscription Timeline (`SubscriptionCalculator.java`)**:
  - Calculates plan expiry dates via `Period` (`MONTHLY` 1M / 3d grace, `QUARTERLY` 3M / 7d grace, `ANNUAL` 1Y / 15d grace).
  - Computes `daysRemaining` with `ChronoUnit.DAYS.between`, grace-period end dates, and status (`ACTIVE`, `EXPIRING_TODAY`, `IN_GRACE_PERIOD`, `EXPIRED`).
  - Converts timestamps cleanly between `Asia/Kolkata` (`IST`, `+05:30`) and `UTC` (`ZonedDateTime.withZoneSameInstant`).
- **Null-to-Optional Refactor (`LegacyNullLookupService` -> `SubscriptionLookupService`)**:
  - `findById(String)` returns `Optional<Subscription>` using `Optional.ofNullable(...).map(String::trim).filter(Predicate.not(String::isEmpty)).map(String::toUpperCase).map(store::get)`.
  - `findEmailById(String)` maps `Optional<Subscription>` via `Subscription::email`.
  - `getByIdOrThrow(String)` and `getExpirySummaryOrThrow(String)` fail fast via `.orElseThrow(() -> new SubscriptionNotFoundException(...))`.

## Build, Run & Test

From `Daily Task/Day 15`:

```powershell
# Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# Run demo app
java -cp bin com.subscription.app.SubscriptionApp

# Compile and run unit tests (5 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.subscription.TestRunner
```
