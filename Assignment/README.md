# Assignments (1–4)

Solutions and submissions for Assignments 1 through 4.

## Folder Structure

```text
Assignment/
├── README.md
├── Assignment 1/
│   ├── Student.java
│   ├── Question1StudentCollection.java
│   ├── Question2FunctionalInterfaces.java
│   ├── Question1 output.png
│   └── Question2 output.png
├── Assignment 2/
│   ├── Student.java
│   ├── Question1StreamAnalytics.java
│   ├── Question2OptionalSearch.java
│   ├── Question3TextBlockReport.java
│   ├── Question1 output.png
│   ├── Question2 output.png
│   └── Question3 output.png
├── Assignment 3/
│   ├── Commit_history.png
│   ├── Github_link
│   └── Terminal_output
└── Assignment 4/
    ├── pom.xml
    ├── README.md
    ├── TEST_OUTPUT.txt
    ├── DEBUGGING_REPORT.md
    └── src/
        ├── main/java/com/pharmacy/
        │   ├── app/PharmacyApp.java
        │   ├── exception/
        │   │   ├── ExpiredBatchException.java
        │   │   ├── InsufficientStockException.java
        │   │   └── InvalidPrescriptionException.java
        │   ├── model/
        │   │   ├── Batch.java
        │   │   ├── Invoice.java
        │   │   └── Medicine.java
        │   └── service/PharmacyInventoryService.java
        └── test/java/com/pharmacy/service/PharmacyInventoryServiceTest.java
```

---

## Assignment 1 — Core Java & Functional Interfaces

1. **Create a `Student` class or record with student ID, name, and marks. Store at least ten students in a collection.**
   - `Assignment 1/Student.java`: Defines `public record Student(int studentId, String name, int marks)` with validation (`studentId > 0`, non-blank `name`, `0 <= marks <= 100`) and 12 sample students.
   - `Assignment 1/Question1StudentCollection.java`: Stores the 12 `Student` records in an `ArrayList` and prints the collection (`Question1 output.png`).
2. **Use `Predicate` to filter students who scored 50 or above. Use `Function` to convert each student into a display string and `Consumer` to print the result.**
   - `Assignment 1/Question2FunctionalInterfaces.java`: Filters with `Predicate<Student>` (`marks >= 50`), formats via `Function<Student, String>`, and prints via `Consumer<String>` (`System.out::println`) (`Question2 output.png`).

```powershell
cd "Assignment\Assignment 1"
javac *.java
java Question1StudentCollection
java Question2FunctionalInterfaces
```

---

## Assignment 2 — Modern Java (8–21)

1. **Build a Stream pipeline to calculate the number of passed students, highest mark, and average mark.**
   - `Assignment 2/Question1StreamAnalytics.java`: Uses `.stream()` with `.filter(...)`, `.count()`, `.mapToInt(Student::marks).max()`, and `.average()` (`9` passed out of `12`, highest mark `94`, average `66.92`) (`Question1 output.png`).
2. **Use `Optional` to safely handle a student search that may return no result.**
   - `Assignment 2/Question2OptionalSearch.java`: Implements `findStudentById(...)` returning `Optional<Student>` and handles both present (`106`) and missing (`999`) IDs via `ifPresentOrElse(...)` (`Question2 output.png`).
3. **Create a text-block based report and use a `switch` expression to map marks to grades.**
   - `Assignment 2/Question3TextBlockReport.java`: Maps marks to grades (`A+`, `A`, `B`, `C`, `D`, `F`) with a `switch` expression and formats the summary report using a Java text block (`""" ... """`) (`Question3 output.png`).

```powershell
cd "Assignment\Assignment 2"
javac *.java
java Question1StreamAnalytics
java Question2OptionalSearch
java Question3TextBlockReport
```

---

## Assignment 3 — Git Branching, Merge Conflict Resolution & Remote Push

Git workflow submission for the `student-record-application` repository (`https://github.com/bharanidharan733955/student-record-application.git`).

- `Assignment 3/Github_link`: Remote GitHub repository URL.
- `Assignment 3/Terminal_output`: Full CLI log covering `git init -b main`, `feature/student-model` merge (`--no-ff`), parallel edits on `branch-a` and `branch-b`, merge conflict resolution on `README.md`, `.gitignore` commit, and `git push -u origin --all`.
- `Assignment 3/Commit_history.png`: Commit graph screenshot.

---

## Assignment 4 — Pharmacy Store Management System (Maven, JUnit 5 & Debugging)

Maven-based Java 21 submission implementing FEFO batch allocation, expiry checks, and prescription validation for the Pharmacy Store Management System.

- `Assignment 4/pom.xml`: Maven build configuration (Java 21, JUnit 5 `5.10.2`, Surefire `3.5.4`, Exec plugin).
- `Assignment 4/src/`: Domain models (`Medicine`, `Batch`, `Invoice`), custom exceptions (`ExpiredBatchException`, `InsufficientStockException`, `InvalidPrescriptionException`), `PharmacyInventoryService`, `PharmacyApp`, and 6 JUnit 5 tests in `PharmacyInventoryServiceTest`.
- `Assignment 4/TEST_OUTPUT.txt`: Captured Maven Surefire test output (`Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`).
- `Assignment 4/DEBUGGING_REPORT.md`: Debugging report documenting 3 defects isolated and fixed (today-expiry boundary in `Batch.isExpired`, atomic stock check before FEFO deduction, and `.isBlank()` prescription validation).

```powershell
cd "Assignment\Assignment 4"
mvn test
mvn exec:java
```
