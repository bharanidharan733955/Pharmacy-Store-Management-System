package com.analytics.service;

import com.analytics.model.DepartmentStats;
import com.analytics.model.Student;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Provides academic analytics over an immutable collection of student records
 * using Streams, Lambdas, Method References, Optional, and CompletableFuture.
 */
public class StudentAnalyticsService {

    private final List<Student> students;

    public StudentAnalyticsService(List<Student> initialStudents) {
        Objects.requireNonNull(initialStudents, "Initial student list cannot be null.");
        this.students = List.copyOf(initialStudents);
    }

    /**
     * Returns an immutable snapshot of all student records.
     */
    public List<Student> getAllStudents() {
        return students;
    }

    /**
     * Returns a new service instance containing an additional student record (immutable update).
     */
    public StudentAnalyticsService addStudent(Student newStudent) {
        Objects.requireNonNull(newStudent, "Student cannot be null.");
        boolean duplicateId = students.stream()
                .anyMatch(existing -> existing.getStudentId() == newStudent.getStudentId());
        if (duplicateId) {
            throw new IllegalArgumentException("Duplicate student ID: " + newStudent.getStudentId());
        }
        List<Student> updated = new ArrayList<>(students);
        updated.add(newStudent);
        return new StudentAnalyticsService(updated);
    }

    /**
     * Filters student records using a caller-supplied Predicate and returns an immutable list.
     */
    public List<Student> filterStudents(Predicate<Student> criteria) {
        Objects.requireNonNull(criteria, "Filter predicate cannot be null.");
        return students.stream()
                .filter(criteria)
                .toList();
    }

    /**
     * Formats student records using a supplied Function mapper into an immutable list of strings.
     */
    public List<String> mapStudents(List<Student> source, Function<Student, String> formatter) {
        Objects.requireNonNull(formatter, "Formatter function cannot be null.");
        return source.stream()
                .map(formatter)
                .toList();
    }

    /**
     * Calculates average total marks across all students using mapToDouble() and average().
     */
    public OptionalDouble calculateAverageTotalMarks() {
        return students.stream()
                .mapToDouble(Student::getTotalMarks)
                .average();
    }

    /**
     * Calculates average percentage across all students using mapToDouble() and average().
     */
    public OptionalDouble calculateAveragePercentage() {
        return students.stream()
                .mapToDouble(Student::getPercentage)
                .average();
    }

    /**
     * Identifies the student with the highest total marks.
     */
    public Optional<Student> findHighestScorer() {
        return students.stream()
                .max(Comparator.comparingInt(Student::getTotalMarks)
                        .thenComparing(Comparator.comparingInt(Student::getStudentId).reversed()));
    }

    /**
     * Returns all students sorted in descending order of total marks (with ID tie-breaker).
     */
    public List<Student> sortByTotalMarksDescending() {
        Comparator<Student> byTotalDesc = Comparator.comparingInt(Student::getTotalMarks)
                .reversed()
                .thenComparingInt(Student::getStudentId);
        return students.stream()
                .sorted(byTotalDesc)
                .toList();
    }

    /**
     * Returns the top N performers based on total marks.
     */
    public List<Student> getToppersList(int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return sortByTotalMarksDescending().stream()
                .limit(limit)
                .toList();
    }

    /**
     * Groups students by department into an unmodifiable map of immutable lists.
     */
    public Map<String, List<Student>> groupByDepartment() {
        Map<String, List<Student>> grouped = students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        TreeMap::new,
                        Collectors.toUnmodifiableList()
                ));
        return Collections.unmodifiableMap(grouped);
    }

    /**
     * Searches for a student by ID, safely returning Optional.empty() if unavailable.
     */
    public Optional<Student> findStudentById(int studentId) {
        return students.stream()
                .filter(s -> s.getStudentId() == studentId)
                .findFirst();
    }

    /**
     * Computes immutable department-wise analytics summaries.
     */
    public List<DepartmentStats> computeDepartmentStatistics() {
        Map<String, List<Student>> byDept = groupByDepartment();
        return byDept.entrySet().stream()
                .map(entry -> {
                    String dept = entry.getKey();
                    List<Student> members = entry.getValue();
                    long distinctionCount = members.stream()
                            .filter(s -> s.getPercentage() > 75.0)
                            .count();
                    double avgTotal = members.stream()
                            .mapToDouble(Student::getTotalMarks)
                            .average()
                            .orElse(0.0);
                    double avgPct = members.stream()
                            .mapToDouble(Student::getPercentage)
                            .average()
                            .orElse(0.0);
                    Student topper = members.stream()
                            .max(Comparator.comparingInt(Student::getTotalMarks))
                            .orElse(null);
                    return new DepartmentStats(dept, members.size(), distinctionCount, avgTotal, avgPct, topper);
                })
                .toList();
    }

    /**
     * Asynchronously generates the full department-wise and overall student performance report
     * using CompletableFuture.
     */
    public CompletableFuture<String> generatePerformanceReportAsync(Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
                    // Simulate asynchronous aggregation latency cleanly
                    try {
                        Thread.sleep(250);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException("Report generation interrupted.", e);
                    }
                    return computeDepartmentStatistics();
                }, executor)
                .thenApply(this::formatPerformanceReport)
                .exceptionally(ex -> "Failed to generate performance report asynchronously: " + ex.getMessage());
    }

    private String formatPerformanceReport(List<DepartmentStats> deptStats) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        double overallAvgTotal = calculateAverageTotalMarks().orElse(0.0);
        double overallAvgPct = calculateAveragePercentage().orElse(0.0);
        long totalDistinctions = filterStudents(s -> s.getPercentage() > 75.0).size();
        Student overallTopper = findHighestScorer().orElse(null);

        StringBuilder deptRows = new StringBuilder();
        for (DepartmentStats ds : deptStats) {
            String topperInfo = ds.topper() == null
                    ? "N/A"
                    : String.format("%s (%d/300, %.2f%%)",
                            ds.topper().getStudentName(),
                            ds.topper().getTotalMarks(),
                            ds.topper().getPercentage());
            deptRows.append(String.format(
                    "| %-18s | %5d | %6d (>75%%) | %9.2f | %7.2f%% | %-32s |%n",
                    ds.department(),
                    ds.studentCount(),
                    ds.distinctionCount(),
                    ds.averageTotal(),
                    ds.averagePercentage(),
                    topperInfo));
        }

        String topperLine = overallTopper == null
                ? "None"
                : String.format("%s (ID: %d, %s, Total: %d/300, %.2f%%)",
                        overallTopper.getStudentName(),
                        overallTopper.getStudentId(),
                        overallTopper.getDepartment(),
                        overallTopper.getTotalMarks(),
                        overallTopper.getPercentage());

        return """
                ====================================================================================================
                               STUDENT PERFORMANCE ANALYTICS REPORT (ASYNC VIA COMPLETABLEFUTURE)
                ====================================================================================================
                Generated At       : %s
                Generated On Thread: %s
                Total Students     : %d
                Scorers > 75%%      : %d
                Overall Avg Marks  : %.2f / 300 (%.2f%%)
                Overall Topper     : %s
                ----------------------------------------------------------------------------------------------------
                DEPARTMENT-WISE PERFORMANCE SUMMARY
                +--------------------+-------+---------------+-----------+----------+----------------------------------+
                | Department         | Count | Distinctions  | Avg Total | Avg Pct  | Department Topper                |
                +--------------------+-------+---------------+-----------+----------+----------------------------------+
                %s+--------------------+-------+---------------+-----------+----------+----------------------------------+
                ====================================================================================================
                """.formatted(
                timestamp,
                Thread.currentThread().getName(),
                students.size(),
                totalDistinctions,
                overallAvgTotal,
                overallAvgPct,
                topperLine,
                deptRows.toString()
        );
    }
}
