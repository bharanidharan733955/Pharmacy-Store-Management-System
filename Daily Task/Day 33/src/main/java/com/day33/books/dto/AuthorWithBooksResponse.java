package com.day33.books.dto;

import java.util.List;

public record AuthorWithBooksResponse(
        Long id,
        String name,
        String bio,
        List<BookSummary> books
) {
    public record BookSummary(
            Long id,
            String title,
            String isbn,
            String category,
            Integer publishedYear,
            int availableCopies,
            Long version
    ) {
    }
}
