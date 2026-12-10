package com.analytics.model;

/**
 * Immutable summary metrics for a single academic department.
 */
public record DepartmentStats(
        String department,
        long studentCount,
        long distinctionCount,
        double averageTotal,
        double averagePercentage,
        Student topper
) {
}
