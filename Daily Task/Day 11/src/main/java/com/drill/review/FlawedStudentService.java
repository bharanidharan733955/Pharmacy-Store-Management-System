package com.drill.review;

import com.drill.specific.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlawedStudentService {

    private final List<Student> students = new ArrayList<>();
    private final Map<Integer, Student> index = new HashMap<>();

    public void addStudent(Student student) {
        students.add(student);
        index.put(student.getId(), student);
    }

    public Student findById(int id) {
        return index.get(id);
    }

    public String getUpperNameById(int id) {
        return findById(id).getName().toUpperCase();
    }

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

    public List<Student> getAllStudents() {
        return students;
    }

    public double calculateAverageGpa() {
        double sum = 0.0;
        for (Student s : students) {
            sum += s.getGpa();
        }
        return sum / students.size();
    }

    public List<Student> getTopPerformers(int k) {
        List<Student> copy = new ArrayList<>(students);
        copy.sort(Comparator.comparingDouble(Student::getGpa).reversed());
        return copy.subList(0, k);
    }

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
