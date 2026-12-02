# Day 13: Product Filter Engine

Core Java 21 module implementing a product filter and transformation pipeline with `Predicate`, `Function`, `Consumer`, `Supplier`, and method references.

## Implemented Components

- **Composed `Predicate<Product>`**: Combines `Product::isInStock`, `Predicate.not(Product::isInStock)`, category matching, and min/max price checks via `.and()`, `.or()`, and `Objects::nonNull`.
- **`Function` Chains (`andThen` / `compose`)**:
  - `upperNameBadgeChain()`: `Product::getName` -> `String::trim` -> `String::toUpperCase` -> `ProductFilterEngine::tagReady`.
  - `formattedUpperLabelChain()`: `String::toUpperCase` composed with `Product::formatLabel`.
  - `priceWithGstChain()`: `Product::getPrice` -> `ProductFilterEngine::applyTwelvePercentGst`.
- **`Consumer<T>`**: Prints and collects items using `System.out::println`, `captured::add`, and `.andThen(...)`.
- **`Supplier<T>`**: Supplies fallback products and default catalogs using `Product::createDefault`, `Product::new`, and `ProductFilterEngine::defaultCatalog`.
- **Method References**: Every single-method lambda (`Product::isInStock`, `Product::getName`, `Product::getPrice`, `String::trim`, `String::toUpperCase`, `System.out::println`, `Objects::nonNull`, `Product::createDefault`, `Product::new`) is written as a method reference.

## Build, Run & Test

From `Daily Task/Day 13`:

```powershell
# Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# Run demo app
java -cp bin com.filterengine.app.ProductFilterApp

# Compile and run unit tests (6 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.filterengine.TestRunner
```
