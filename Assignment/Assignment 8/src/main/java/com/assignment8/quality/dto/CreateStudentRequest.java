package com.assignment8.quality.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateStudentRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email,
        @Min(value = 0, message = "Marks must be >= 0") @Max(value = 100, message = "Marks must be <= 100") int marks
) {
}
