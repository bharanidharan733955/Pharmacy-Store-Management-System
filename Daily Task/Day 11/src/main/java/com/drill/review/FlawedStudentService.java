package com.drill.review;

import com.drill.specific.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Initial AI-generated StudentService BEFORE code review (intentionally contains 6 logged bugs).
 */
public class FlawedStudentService {

    private final List<Student> students = new ArrayList<>();
    private final Map<Integer, Student> index = new HashMap<>();

    // ISSUE #1: No null check and silently overwrites duplicate ID in index while duplicating in list
    public void addStudent(Student student) {
        students.add(student);
        index.put(student.getId(), student);
    }

    // ISSUE #2: Returns raw null; caller helper throws NullPointerException on missing ID
    public Student findById(int id) {
        return index.get(id);
    }

    public String getUpperNameById(int id) {
        return findById(id).getName().toUpperCase();
    }

    // ISSUE #3: Modifies list inside for-each loop -> throws ConcurrentModificationException
    public int removeBelowGpa(double threshold) {
        int removed = 0;
        for (Student s : students) {
            if (s.getGpa() < threshold) {
                students.remove(s);
                index.remove(s.getId());
                removed++;
            }
        }
        return removed;
    }

    // ISSUE #4: Exposes mutable internal list reference directly to callers
    public List<Student> getAllStudents() {
        return students;
    }

    // ISSUE #5a: Division by zero yields Double.NaN when empty
    public double calculateAverageGpa() {
        double sum = 0.0;
        for (Student s : students) {
            sum += s.getGpa();
        }
        return sum / students.size();
    }

    // ISSUE #5b: Throws IndexOutOfBoundsException when k > size; no deterministic tie-breaker
    public List<Student> getTopPerformers(int k) {
        List<Student> copy = new ArrayList<>(students);
        copy.sort(Comparator.comparingDouble(Student::getGpa).reversed());
        return copy.subList(0, k);
    }

    // ISSUE #6: Throws NPE on null, returns all records on blank query, and is case-sensitive
    public List<Student> searchByName(String query) {
        List<Student> matches = new ArrayList<>();
        for (Student s : students) {
            if (s.getName().contains(query)) {
                matches.add(s);
            }
        }
        return matches;
    }
}
