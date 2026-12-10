# Assessment 2 — Question 1: Student Performance Analytics and Management System

Modern Java (`--release 21`) application managing student academic records and generating performance analytics using Streams, Lambdas, Method References, `Optional`, Immutable Collections, and `CompletableFuture`.

---

## Folder Structure

```text
Question 1/
├── README.md
├── OUTPUT.txt
└── src/com/analytics/
    ├── app/StudentPerformanceApp.java
    ├── model/
    │   ├── Student.java
    │   └── DepartmentStats.java
    └── service/StudentAnalyticsService.java
```

---

## Criteria & Implementation Mapping (50 Marks)

| Evaluation Criteria | Marks | Where Implemented |
|---|---:|---|
| Class design and student record management | 8 | [Student.java](src/com/analytics/model/Student.java) (validation, `totalMarks`, `percentage`, `switch` expression `getGrade()`), [DepartmentStats.java](src/com/analytics/model/DepartmentStats.java) (`record`), `12` students in [StudentPerformanceApp.java](src/com/analytics/app/StudentPerformanceApp.java) |
| Lambda expressions and functional interfaces | 8 | `Predicate<Student>`, `Function<Student, String>`, `Consumer<Student>`, lambda expressions & method references (`Student::getTotalMarks`, `Student::getPercentage`, `Student::getDepartment`, `System.out::println`) |
| Streams API and Collectors | 12 | `filter(...)`, `mapToDouble(...).average()`, `max(...)`, `Collectors.groupingBy(Student::getDepartment, TreeMap::new, Collectors.toUnmodifiableList())`, department-wise aggregations |
| `Optional`, sorting and immutable collections | 7 | `Optional<Student> findStudentById(int)` (handled for IDs `104` and `999`), `Comparator.comparingInt(Student::getTotalMarks).reversed()`, `List.of()`, `List.copyOf()`, `Collections.unmodifiableMap()` |
| `CompletableFuture` implementation | 7 | `generatePerformanceReportAsync(Executor)` in [StudentAnalyticsService.java](src/com/analytics/service/StudentAnalyticsService.java) using `supplyAsync` + `thenApply` + `exceptionally` on `analytics-report-worker` |
| Output and code quality | 8 | Clean formatted tables, [OUTPUT.txt](OUTPUT.txt), modular separation (`model`, `service`, `app`) |

---

## Compile & Run

```powershell
cd "Assessment\Assessment 2\Question 1"
javac --release 21 -d out src\com\analytics\model\*.java src\com\analytics\service\*.java src\com\analytics\app\*.java
java -cp out com.analytics.app.StudentPerformanceApp
```
