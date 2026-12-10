package com.analytics.app;

import com.analytics.model.DepartmentStats;
import com.analytics.model.Student;
import com.analytics.service.StudentAnalyticsService;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Console entry point demonstrating all Student Performance Analytics requirements.
 */
public class StudentPerformanceApp {

    private static final String TABLE_BORDER =
            "+------+----------------------+--------------------+--------+---------------+-----------+---------+----+";
    private static final String TABLE_HEADER =
            "| ID   | Student Name         | Department         | Sem    | Subject Marks | Total     | Percent | Gr |";

    public static void main(String[] args) {
        // 1. Seed initial immutable list of 11 students and add 1 more using immutable update (total 12 >= 10)
        List<Student> seedStudents = List.of(
                new Student(101, "Aarav Sharma",        "Computer Science", 5, List.of(92, 88, 95)),
                new Student(102, "Ananya Iyer",         "Computer Science", 5, List.of(96, 91, 94)),
                new Student(103, "Rohan Verma",         "Information Tech", 4, List.of(72, 68, 74)),
                new Student(104, "Priya Menon",         "Data Science",     6, List.of(85, 89, 82)),
                new Student(105, "Aditya Kulkarni",     "Computer Science", 3, List.of(65, 70, 68)),
                new Student(106, "Sneha Nair",          "Data Science",     6, List.of(90, 93, 88)),
                new Student(107, "Karthik Subramanian", "Electronics",      4, List.of(58, 62, 55)),
                new Student(108, "Meera Krishnan",      "Information Tech", 5, List.of(81, 79, 84)),
                new Student(109, "Vikramaditya Rao",    "Electronics",      6, List.of(77, 74, 79)),
                new Student(110, "Divya Deshmukh",      "Data Science",     4, List.of(69, 73, 71)),
                new Student(111, "Arjun Patel",         "Information Tech", 3, List.of(87, 84, 86))
        );

        StudentAnalyticsService service = new StudentAnalyticsService(seedStudents)
                .addStudent(new Student(112, "Neha Gupta", "Electronics", 5, List.of(80, 82, 78)));

        // Functional helpers (Lambdas & Method References)
        Consumer<Student> printRow = s -> System.out.println(s.toFormattedRow());
        Predicate<Student> scoredAbove75 = s -> s.getPercentage() > 75.0;

        // 2. Display all student details
        printSectionTitle("1. ALL STUDENT RECORDS (" + service.getAllStudents().size() + " STUDENTS)");
        System.out.println(TABLE_BORDER);
        System.out.println(TABLE_HEADER);
        System.out.println(TABLE_BORDER);
        service.getAllStudents().forEach(printRow);
        System.out.println(TABLE_BORDER);

        // 3. Filter students who scored > 75% using Predicate and Streams
        List<Student> above75 = service.filterStudents(scoredAbove75);
        printSectionTitle("2. STUDENTS SCORING ABOVE 75% (Predicate + Stream Filter: " + above75.size() + " found)");
        System.out.println(TABLE_BORDER);
        System.out.println(TABLE_HEADER);
        System.out.println(TABLE_BORDER);
        above75.forEach(printRow);
        System.out.println(TABLE_BORDER);

        // 4. Calculate average marks using mapToDouble() and average()
        printSectionTitle("3. OVERALL AVERAGE MARKS (mapToDouble + average)");
        double avgTotal = service.calculateAverageTotalMarks().orElse(0.0);
        double avgPct = service.calculateAveragePercentage().orElse(0.0);
        System.out.printf("Average Total Marks : %.2f / 300%n", avgTotal);
        System.out.printf("Average Percentage  : %.2f%%%n", avgPct);

        // 5. Identify student with highest total marks & Top 3 Toppers list
        printSectionTitle("4. HIGHEST SCORER & TOP 3 TOPPERS LIST");
        service.findHighestScorer().ifPresentOrElse(
                topper -> System.out.printf("Highest Scorer: %s (ID: %d, %s) - %d / 300 (%.2f%%)%n",
                        topper.getStudentName(), topper.getStudentId(), topper.getDepartment(),
                        topper.getTotalMarks(), topper.getPercentage()),
                () -> System.out.println("No student records available.")
        );
        System.out.println("\nTop 3 Performers:");
        service.mapStudents(
                service.getToppersList(3),
                s -> String.format(" - #%d %-18s | %-16s | %d/300 (%.2f%%)",
                        s.getStudentId(), s.getStudentName(), s.getDepartment(),
                        s.getTotalMarks(), s.getPercentage())
        ).forEach(System.out::println);

        // 6. Group students based on departments using Collectors.groupingBy()
        printSectionTitle("5. STUDENTS GROUPED BY DEPARTMENT (Collectors.groupingBy)");
        Map<String, List<Student>> grouped = service.groupByDepartment();
        grouped.forEach((dept, members) -> {
            System.out.println("\nDepartment: " + dept + " (" + members.size() + " students)");
            members.forEach(s -> System.out.printf("  - [%d] %-20s | Total: %3d | %.2f%%%n",
                    s.getStudentId(), s.getStudentName(), s.getTotalMarks(), s.getPercentage()));
        });

        // 7. Sort students based on total marks using Comparator
        printSectionTitle("6. STUDENTS SORTED BY TOTAL MARKS DESCENDING (Comparator)");
        System.out.println(TABLE_BORDER);
        System.out.println(TABLE_HEADER);
        System.out.println(TABLE_BORDER);
        service.sortByTotalMarksDescending().forEach(printRow);
        System.out.println(TABLE_BORDER);

        // 8. Use Optional to handle found and unavailable student records safely
        printSectionTitle("7. OPTIONAL SAFE STUDENT SEARCH (PRESENT & UNAVAILABLE)");
        int[] lookupIds = {104, 999};
        for (int id : lookupIds) {
            Optional<Student> result = service.findStudentById(id);
            result.ifPresentOrElse(
                    found -> System.out.println("Lookup ID " + id + " -> FOUND: " + found),
                    () -> System.out.println("Lookup ID " + id + " -> UNAVAILABLE: No student exists with ID " + id)
            );
        }

        // 9. Department-wise statistics (synchronous snapshot + immutable verification)
        printSectionTitle("8. DEPARTMENT-WISE STATISTICS SUMMARY");
        for (DepartmentStats ds : service.computeDepartmentStatistics()) {
            System.out.printf("%-18s -> Students: %d | >75%%: %d | Avg Marks: %.2f (%.2f%%) | Topper: %s (%d)%n",
                    ds.department(), ds.studentCount(), ds.distinctionCount(),
                    ds.averageTotal(), ds.averagePercentage(),
                    ds.topper().getStudentName(), ds.topper().getTotalMarks());
        }

        // Demonstrate immutable collection enforcement cleanly
        try {
            service.getAllStudents().add(new Student(999, "Temp", "CS", 1, List.of(50, 50, 50)));
        } catch (UnsupportedOperationException ex) {
            System.out.println("\nImmutability Verified: List.copyOf() rejected external mutation ("
                    + ex.getClass().getSimpleName() + ").");
        }

        // 10. Asynchronous performance report generation via CompletableFuture
        printSectionTitle("9. ASYNCHRONOUS REPORT GENERATION (CompletableFuture)");
        ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "analytics-report-worker");
            return t;
        });
        try {
            System.out.println("[Main Thread: " + Thread.currentThread().getName()
                    + "] Triggering async performance report...");
            CompletableFuture<String> reportFuture = service.generatePerformanceReportAsync(executor);
            System.out.println("[Main Thread: " + Thread.currentThread().getName()
                    + "] Main thread stays unblocked while report compiles...");
            String asyncReport = reportFuture.join();
            System.out.println("\n" + asyncReport);
        } finally {
            executor.shutdown();
        }
    }

    private static void printSectionTitle(String title) {
        System.out.println("\n=== " + title + " ===");
    }
}
