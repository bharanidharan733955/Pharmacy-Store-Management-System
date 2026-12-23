package com.day33.books.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BorrowRequest(
        @NotNull(message = "bookId is required") Long bookId,
        @NotBlank(message = "borrowerName is required") String borrowerName,
        boolean simulateFailure
) {
}
