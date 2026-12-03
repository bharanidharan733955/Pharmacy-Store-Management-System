# Java Assignments (1 & 2)

Solutions for Assignment 1 and Assignment 2 using Core Java and Modern Java (8–21) features.

## Folder Structure

```text
Assignment/
├── README.md
├── Assignment 1/
│   ├── Student.java
│   ├── Question1StudentCollection.java
│   └── Question2FunctionalInterfaces.java
└── Assignment 2/
    ├── Student.java
    ├── Question1StreamAnalytics.java
    ├── Question2OptionalSearch.java
    └── Question3TextBlockReport.java
```

---

## Assignment 1

### Questions & Implementations

1. **Create a `Student` class or record with student ID, name, and marks. Store at least ten students in a collection.**
   - `Assignment 1/Student.java`: Defines `public record Student(int studentId, String name, int marks)` with validation (`studentId > 0`, non-blank `name`, `0 <= marks <= 100`) and 12 sample students.
   - `Assignment 1/Question1StudentCollection.java`: Stores the 12 `Student` records in an `ArrayList` and prints the collection.

2. **Use `Predicate` to filter students who scored 50 or above. Use `Function` to convert each student into a display string and `Consumer` to print the result.**
   - `Assignment 1/Question2FunctionalInterfaces.java`: Filters with `Predicate<Student>` (`marks >= 50`), formats via `Function<Student, String>`, and prints via `Consumer<String>` (`System.out::println`).

### Compile & Run (Assignment 1)

```powershell
cd "Assignment\Assignment 1"
javac *.java
java Question1StudentCollection
java Question2FunctionalInterfaces
```

---

## Assignment 2 — Modern Java (8–21)

### Questions & Implementations

1. **Build a Stream pipeline to calculate the number of passed students, highest mark, and average mark.**
   - `Assignment 2/Question1StreamAnalytics.java`: Uses `.stream()` with `.filter(...)`, `.count()`, `.mapToInt(Student::marks).max()`, and `.average()` (output: `9` passed out of `12`, highest mark `94`, average `66.92`).

2. **Use `Optional` to safely handle a student search that may return no result.**
   - `Assignment 2/Question2OptionalSearch.java`: Implements `findStudentById(...)` returning `Optional<Student>` and handles both present (`106`) and missing (`999`) IDs via `ifPresentOrElse(...)`.

3. **Create a text-block based report and use a `switch` expression to map marks to grades.**
   - `Assignment 2/Question3TextBlockReport.java`: Maps marks to grades (`A+`, `A`, `B`, `C`, `D`, `F`) with a `switch` expression and formats the summary report using a Java text block (`""" ... """`).

### Compile & Run (Assignment 2)

```powershell
cd "Assignment\Assignment 2"
javac *.java
java Question1StreamAnalytics
java Question2OptionalSearch
java Question3TextBlockReport
```
