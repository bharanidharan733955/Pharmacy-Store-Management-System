package com.day33.books.dto;

public record LoanResponse(
        Long loanId,
        Long bookId,
        String bookTitle,
        String borrowerName,
        int remainingCopies,
        Long bookVersion,
        String status,
        String borrowedAt
) {
}
