package com.drill.vague;

import java.util.List;

/**
 * Generated from VAGUE prompt:
 * "Create a Student class in Java with id, name, email, gpa, and courses."
 *
 * Weaknesses demonstrated:
 * - No constructor or setter validation (allows negative IDs, blank names, GPA > 10 or < 0)
 * - No defensive copy on mutable courses list
 * - Missing equals(), hashCode(), toString(), and Comparable
 */
public class Student {

    private int id;
    private String name;
    private String email;
    private double gpa;
    private List<String> courses;

    public Student() {
    }

    public Student(int id, String name, String email, double gpa, List<String> courses) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.gpa = gpa;
        this.courses = courses;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }

    public List<String> getCourses() {
        return courses;
    }

    public void setCourses(List<String> courses) {
        this.courses = courses;
    }
}
