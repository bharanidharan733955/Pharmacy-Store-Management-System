package com.drill.service;

import com.drill.specific.Student;

import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class StudentService {

    private static final Comparator<Student> TOP_PERFORMER_ORDER =
            Comparator.comparingDouble(Student::getGpa).reversed()
                    .thenComparingInt(Student::getId);

    private final Map<Integer, Student> studentsById = new LinkedHashMap<>();

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }
        if (studentsById.containsKey(student.getId())) {
            throw new IllegalArgumentException("Duplicate student ID: " + student.getId());
        }
        studentsById.put(student.getId(), student);
    }

    public Optional<Student> findById(int id) {
        return Optional.ofNullable(studentsById.get(id));
    }

    public Optional<String> getUpperNameById(int id) {
        return findById(id).map(s -> s.getName().toUpperCase(Locale.ROOT));
    }

    public int removeBelowGpa(double threshold) {
        if (Double.isNaN(threshold) || threshold < 0.0 || threshold > 10.0) {
            throw new IllegalArgumentException("GPA threshold must be between 0.0 and 10.0.");
        }
        int removed = 0;
        Iterator<Map.Entry<Integer, Student>> it = studentsById.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue().getGpa() < threshold) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public List<Student> getAllStudents() {
        return List.copyOf(studentsById.values());
    }

    public double calculateAverageGpa() {
        if (studentsById.isEmpty()) {
            return 0.0;
        }
        return studentsById.values().stream()
                .mapToDouble(Student::getGpa)
                .average()
                .orElse(0.0);
    }

    public List<Student> getTopPerformers(int k) {
        if (k < 0) {
            throw new IllegalArgumentException("Top performer limit k cannot be negative: " + k);
        }
        if (k == 0 || studentsById.isEmpty()) {
            return List.of();
        }
        return studentsById.values().stream()
                .sorted(TOP_PERFORMER_ORDER)
                .limit(Math.min(k, studentsById.size()))
                .toList();
    }

    public List<Student> searchByName(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        return studentsById.values().stream()
                .filter(s -> s.getName().toLowerCase(Locale.ROOT).contains(normalized))
                .toList();
    }

    public int count() {
        return studentsById.size();
    }
}
