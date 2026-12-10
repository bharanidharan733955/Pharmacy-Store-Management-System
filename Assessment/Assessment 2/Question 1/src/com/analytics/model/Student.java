package com.analytics.model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable domain model representing a college student and marks in three subjects.
 */
public final class Student {

    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final List<Integer> subjectMarks;

    public Student(int studentId, String studentName, String department, int semester, List<Integer> subjectMarks) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student ID must be positive: " + studentId);
        }
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank.");
        }
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be blank.");
        }
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8: " + semester);
        }
        if (subjectMarks == null || subjectMarks.size() != 3) {
            throw new IllegalArgumentException("Exactly 3 subject marks are required.");
        }
        for (Integer mark : subjectMarks) {
            if (mark == null || mark < 0 || mark > 100) {
                throw new IllegalArgumentException("Each subject mark must be between 0 and 100: " + mark);
            }
        }

        this.studentId = studentId;
        this.studentName = studentName.strip();
        this.department = department.strip();
        this.semester = semester;
        this.subjectMarks = List.copyOf(subjectMarks);
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    /**
     * Returns an unmodifiable list of the three subject marks.
     */
    public List<Integer> getSubjectMarks() {
        return subjectMarks;
    }

    public int getTotalMarks() {
        return subjectMarks.stream().mapToInt(Integer::intValue).sum();
    }

    public double getPercentage() {
        return getTotalMarks() / 3.0;
    }

    public String getGrade() {
        int pctBucket = (int) getPercentage() / 10;
        return switch (pctBucket) {
            case 10, 9 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }

    public String toFormattedRow() {
        return String.format("| %-4d | %-20s | %-18s | Sem %-2d | %3d, %3d, %3d | %3d / 300 | %6.2f%% | %-2s |",
                studentId,
                studentName,
                department,
                semester,
                subjectMarks.get(0),
                subjectMarks.get(1),
                subjectMarks.get(2),
                getTotalMarks(),
                getPercentage(),
                getGrade());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return studentId == student.studentId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', dept='%s', sem=%d, marks=%s, total=%d, pct=%.2f%%}",
                studentId, studentName, department, semester, subjectMarks, getTotalMarks(), getPercentage());
    }
}
