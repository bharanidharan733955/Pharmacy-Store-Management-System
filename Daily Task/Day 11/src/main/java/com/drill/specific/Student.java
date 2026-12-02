package com.drill.specific;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Generated from SPECIFIC prompt:
 * "Create an encapsulated Java 21 Student POJO in com.drill.specific with final id,
 *  name, email, gpa (0.0-10.0), and courses; validate all inputs in constructor/setters;
 *  defensively copy courses; implement Comparable<Student> by id, equals/hashCode by id,
 *  and formatted toString()."
 */
public class Student implements Comparable<Student> {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final int id;
    private String name;
    private String email;
    private double gpa;
    private List<String> courses;

    public Student(int id, String name, String email, double gpa) {
        this(id, name, email, gpa, List.of());
    }

    public Student(int id, String name, String email, double gpa, List<String> courses) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive: " + id);
        }
        this.id = id;
        setName(name);
        setEmail(email);
        setGpa(gpa);
        setCourses(courses);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Invalid student email: " + email);
        }
        this.email = email.trim().toLowerCase();
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        if (Double.isNaN(gpa) || gpa < 0.0 || gpa > 10.0) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 10.0: " + gpa);
        }
        this.gpa = gpa;
    }

    public List<String> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public void setCourses(List<String> courses) {
        if (courses == null) {
            throw new IllegalArgumentException("Courses list must not be null.");
        }
        for (String course : courses) {
            if (course == null || course.isBlank()) {
                throw new IllegalArgumentException("Course name must not be blank.");
            }
        }
        this.courses = courses.stream().map(String::trim).toList();
    }

    @Override
    public int compareTo(Student other) {
        if (other == null) {
            return 1;
        }
        return Integer.compare(this.id, other.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return id == student.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Student[id=%d, name='%s', email='%s', gpa=%.2f, courses=%s]",
                id, name, email, gpa, courses);
    }
}
