package com.assignment9.logging.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record OrderRequest(
        @NotBlank(message = "sku is required") String sku,
        @Min(value = 1, message = "quantity must be >= 1") int quantity,
        @NotBlank(message = "customerEmail is required") @Email(message = "customerEmail must be valid") String customerEmail
) {
}
