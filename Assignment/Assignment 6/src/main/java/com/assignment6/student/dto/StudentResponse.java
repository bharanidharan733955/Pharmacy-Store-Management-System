package com.assignment6.student.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Student record returned by API")
public record StudentResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Aarav Sharma") String name,
        @Schema(example = "aarav.sharma@college.edu") String email,
        @Schema(example = "Computer Science") String department,
        @Schema(example = "5") Integer semester,
        @Schema(example = "8.75") Double gpa,
        @Schema(example = "true") Boolean active
) {
}
