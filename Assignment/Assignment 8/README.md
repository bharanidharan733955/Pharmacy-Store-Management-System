# Assignment 8 — Backend Testing and Code Quality

A standalone Spring Boot 3.3.4 (Java 21 target) project demonstrating JUnit 5 unit testing, parameterized boundary testing, Mockito mocking, MockMvc REST integration testing, JaCoCo code coverage reporting, and a severity-classified code-quality review.

## Requirements Checklist

| # | Requirement | Implemented In |
|---|-------------|----------------|
| 1 | JUnit 5 unit tests for grade calculator / student service | `src/test/java/com/assignment8/quality/GradeCalculatorTest.java` |
| 2 | Parameterized tests for boundary marks (`0, 49, 50, 74, 75, 100`) | `GradeCalculatorTest.java` (`@ParameterizedTest`, `@CsvSource`, `@ValueSource`) |
| 3 | Mockito mock of repository dependency & behavior verification | `StudentServiceMockitoTest.java` (`@Mock StudentRepository`, `when/thenReturn`, `verify`, `never()`) |
| 4 | Integration / MockMvc test for REST endpoint | `StudentControllerMockMvcTest.java` (`@SpringBootTest`, `@AutoConfigureMockMvc`) |
| 5 | Code coverage report + explanation of what it proves / does not prove | JaCoCo (`target/site/jacoco/index.html`, `jacoco.csv`) + Section below |
| 6 | Code-quality scan / review classified by severity | Section below |

## How to Run

```powershell
# Run tests and generate Surefire + JaCoCo reports (offline after first build)
mvn -o -f "Assignment\Assignment 8\pom.xml" test
```

## Generated Reports

- **Surefire Test Reports:** `target/surefire-reports/`
- **JaCoCo HTML Report:** `target/site/jacoco/index.html`
- **JaCoCo CSV Report:** `target/site/jacoco/jacoco.csv`

## Test Execution Summary

| Test Class | Tests | Failures | Errors | Skipped | Time |
|------------|------:|---------:|-------:|--------:|-----:|
| `GradeCalculatorTest` | 10 | 0 | 0 | 0 | 0.638 s |
| `StudentServiceMockitoTest` | 4 | 0 | 0 | 0 | 1.516 s |
| `StudentControllerMockMvcTest` | 3 | 0 | 0 | 0 | 10.91 s |
| **Total** | **17** | **0** | **0** | **0** | — |

## JaCoCo Code Coverage Report

Data extracted directly from `target/site/jacoco/jacoco.csv`:

| Class | Instructions | Branches | Lines | Methods |
|-------|-------------:|---------:|------:|--------:|
| `GradeCalculator` | 36/36 (100.0%) | 10/10 (100.0%) | 9/9 (100.0%) | 3/3 (100.0%) |
| `StudentService` | 83/87 (95.4%) | 2/2 (100.0%) | 15/16 (93.8%) | 4/5 (80.0%) |
| `InMemoryStudentRepository` | 92/102 (90.2%) | 1/2 (50.0%) | 13/14 (92.9%) | 5/6 (83.3%) |
| `StudentController` | 20/25 (80.0%) | 0/0 (n/a) | 5/6 (83.3%) | 3/4 (75.0%) |
| `GlobalExceptionHandler` | 32/47 (68.1%) | 0/0 (n/a) | 9/13 (69.2%) | 3/4 (75.0%) |
| `Assignment8Application` | 3/8 (37.5%) | 0/0 (n/a) | 1/3 (33.3%) | 1/2 (50.0%) |
| `CreateStudentRequest` | 12/12 (100.0%) | 0/0 (n/a) | 1/1 (100.0%) | 1/1 (100.0%) |
| `StudentGradeResponse` | 18/18 (100.0%) | 0/0 (n/a) | 1/1 (100.0%) | 1/1 (100.0%) |
| `Student` | 15/15 (100.0%) | 0/0 (n/a) | 1/1 (100.0%) | 1/1 (100.0%) |
| `DuplicateEmailException` | 5/5 (100.0%) | 0/0 (n/a) | 2/2 (100.0%) | 1/1 (100.0%) |
| `StudentNotFoundException` | 5/5 (100.0%) | 0/0 (n/a) | 2/2 (100.0%) | 1/1 (100.0%) |
| **Total** | **321/360 (89.2%)** | **13/14 (92.9%)** | **59/68 (86.8%)** | **24/29 (82.8%)** |

## What Code Coverage Proves — and Does Not Prove

### What it proves
- **Executed paths:** Exactly which instructions, branches, lines, and methods were executed during the test suite (for example, `GradeCalculator` achieved 100% branch coverage across all grade boundaries and invalid-mark exceptions).
- **Untested gaps:** Quickly surfaces uncovered paths such as `GET /api/students` (`getAllStudents` in `StudentController` / `StudentService` / `InMemoryStudentRepository`) and the duplicate-email `409 Conflict` handler in `GlobalExceptionHandler`.

### What it does NOT prove
- **Assertion quality:** A test that calls a method without asserting its output still counts as 100% line coverage.
- **Missing requirements:** Coverage only measures code that was written; it cannot detect omitted business rules or edge cases (e.g., null `CreateStudentRequest`, Unicode emails).
- **Correctness under real infrastructure:** In-memory repositories and mocked dependencies do not prove SQL queries, transactions, indexes, or concurrency behavior under PostgreSQL/MySQL.
- **Security or performance:** High coverage does not guarantee resistance to injection, authorization flaws, race conditions, or slow queries.

## Code-Quality & Defect Summary (By Severity)

No automated SpotBugs/SonarQube/Checkstyle plugin is configured in offline `.m2`, so findings below combine runtime toolchain observations with a structured static review of the source and test suite:

| Severity | Finding | Location / Details | Recommended Fix |
|----------|---------|--------------------|-----------------|
| **Critical** | None | No runtime bugs, crashes, or failing tests in the application code. | — |
| **Major** | JDK 27 vs. Mockito / JaCoCo bytecode version mismatch | Running Maven on JDK 27 caused Mockito 5.11 inline `@Spy` to fail on concrete class `GradeCalculator` (fixed by constructor-injecting a real `GradeCalculator` alongside `@Mock StudentRepository`). JaCoCo 0.8.12 also logged `Unsupported class file major version 71` warnings for JDK 27 internal classes (project classes compiled with `--release 21` instrumented cleanly). | Run builds on JDK 21 LTS (matching `<release>21</release>`) or upgrade Mockito / JaCoCo when targeting JDK 27. |
| **Minor** | Missing endpoint/handler tests | `GET /api/students` (controller, service, repository) and `DuplicateEmailException` handling (`409 Conflict` in `GlobalExceptionHandler`) are not covered by `StudentControllerMockMvcTest`. | Add MockMvc tests for `GET /api/students` (`200`) and duplicate email `POST /api/students` (`409`). |
| **Minor** | Uncovered branch in `InMemoryStudentRepository` | Branch coverage is 1/2 (50.0%) because one path (e.g., saving an entity with an existing vs. null ID or matching email) was not exercised in isolation. | Add a direct unit test for `InMemoryStudentRepository`. |
| **Info** | `Assignment8Application.main()` uncovered | Only 37.5% instruction coverage on the Spring Boot entry point, which is standard for unit/MockMvc suites. | Exclude `*Application.class` from JaCoCo coverage thresholds if enforcing CI gates. |
| **Info** | Static analysis plugin not yet wired | Checkstyle / SpotBugs / PMD are not configured in `pom.xml`. | Add `maven-checkstyle-plugin` or `spotbugs-maven-plugin` in CI when online dependencies are available. |
