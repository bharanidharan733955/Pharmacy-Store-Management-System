# Day 11: Prompt & Review Drill — `Student` POJO Comparison & `StudentService` Audit

A practical engineering drill comparing **vague vs. specific AI prompts** for a `Student` POJO, followed by a formal code review of an initial `StudentService` (`FlawedStudentService`) with **6 issues logged, reproduced, fixed, and unit-tested**.

---

## Part A: Vague Prompt vs. Specific Prompt (`Student` POJO Comparison)

### Prompts Used
- **Vague Prompt**:
  > *"Create a `Student` class in Java with id, name, email, gpa, and courses."*
- **Specific Prompt**:
  > *"Create an encapsulated Java 21 `Student` POJO in `com.drill.specific` with an immutable `final int id`, validated setters/constructors (`id > 0`, non-blank `name`, regex-validated lowercase `email`, `0.0 <= gpa <= 10.0`, non-null/non-blank `courses` stored as an unmodifiable copy), `Comparable<Student>` ordered by `id`, contract-compliant `equals`/`hashCode` based on `id`, and a formatted `toString()`."*

### Side-by-Side Comparison

| Quality Dimension | Vague Prompt (`com.drill.vague.Student`) | Specific Prompt (`com.drill.specific.Student`) |
|---|---|---|
| **Identity Immutability** | `setId(int)` allows changing entity key after insertion into `HashMap`/`HashSet`. | `private final int id` assigned once after `id > 0` validation. |
| **Input Validation** | Accepts negative IDs, blank names, invalid emails, and `gpa = 42.5` or `NaN`. | Enforces `id > 0`, non-blank `name`, email regex, and `0.0 <= gpa <= 10.0`. |
| **Defensive Copying** | Stores and returns raw mutable `List<String>` reference directly. | Copies input `courses` cleanly and returns `Collections.unmodifiableList(...)`. |
| **`equals` & `hashCode`** | Missing (`Object` identity only): logically identical students create duplicates in `HashSet`. | Overridden consistently using `id`; `HashSet` deduplication works as expected. |
| **`Comparable<Student>`** | Missing: cannot use `Collections.sort()` or `TreeSet` directly. | Implements `Comparable<Student>` cleanly by `id`. |
| **`toString()`** | Missing: prints `com.drill.vague.Student@<hash>`. | Readable structured string: `Student[id=101, name='...', ...]`. |

---

## Part B: `StudentService` Code Review Log (6 Issues Found & Fixed)

Initial flawed implementation: [`FlawedStudentService.java`](src/main/java/com/drill/review/FlawedStudentService.java)  
Hardened fixed implementation: [`StudentService.java`](src/main/java/com/drill/service/StudentService.java)

| # | Severity | Issue Found | Failure Symptom in `FlawedStudentService` | Fix Implemented in `StudentService` |
|---|---|---|---|---|
| **1** | High | **Duplicate ID Silent Overwrite & Desync** | `addStudent` appended duplicate IDs to `List` while overwriting the `Map` entry, desynchronizing list size (`4`) from map keys (`3`). | Single `LinkedHashMap<Integer, Student>` source of truth; guards `null` and throws `IllegalArgumentException` on duplicate IDs. |
| **2** | High | **Null Dereference (`NullPointerException`)** | `findById(999)` returned `null`; `getUpperNameById(999)` crashed with `NullPointerException`. | `findById(int)` returns `Optional<Student>`; `getUpperNameById(int)` returns `Optional<String>`. |
| **3** | Critical | **`ConcurrentModificationException` on Removal** | `removeBelowGpa()` called `students.remove(s)` inside a `for-each` loop. | Validates `threshold` (`0.0..10.0`) and removes via `Iterator.remove()` safely. |
| **4** | Medium | **Mutable Internal Collection Exposure** | `getAllStudents()` returned the live `List` field; `service.getAllStudents().clear()` wiped internal data. | Returns `List.copyOf(studentsById.values())` (unmodifiable snapshot). |
| **5** | High | **`NaN` Average & `IndexOutOfBoundsException` on Top-K** | `calculateAverageGpa()` divided `0.0 / 0` (`NaN`); `getTopPerformers(5)` crashed on `< 5` students and had no tie-breaker. | Returns `0.0` on empty service; validates `k >= 0`, clamps with `Math.min(k, size)`, and sorts deterministically (`gpa DESC -> id ASC`). |
| **6** | Medium | **Null Crash & Case-Sensitive Name Search** | `searchByName(null)` threw `NullPointerException`, blank query matched everything, and `"aarav"` missed `"Aarav"`. | Returns `List.of()` on `null`/blank query and matches trimmed strings using `Locale.ROOT` lowercase. |

---

## How to Build, Run & Test

From `Daily Task/Day 11`:

```powershell
# 1. Compile main sources
javac -d bin (Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# 2. Run the Prompt & Review Drill Demo
java -cp bin com.drill.app.ReviewDrillApp

# 3. Compile & Run Unit Tests (8 tests)
$cp = "bin;C:\Users\bhara\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.10.1\junit-jupiter-api-5.10.1.jar;C:\Users\bhara\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar"
javac -cp $cp -d bin (Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
java -cp $cp com.drill.TestRunner
```
