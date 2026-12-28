package com.assignment8.quality.service;

import org.springframework.stereotype.Component;

/**
 * Pure business logic class for converting numerical marks (0-100) into grades.
 */
@Component
public class GradeCalculator {

    public String calculateGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got: " + marks);
        }
        if (marks >= 75) {
            return "DISTINCTION";
        }
        if (marks >= 50) {
            return "PASS";
        }
        return "FAIL";
    }

    public boolean isPassing(int marks) {
        return !"FAIL".equals(calculateGrade(marks));
    }
}
