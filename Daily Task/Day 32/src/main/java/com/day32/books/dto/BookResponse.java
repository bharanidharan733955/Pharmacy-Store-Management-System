package com.day32.books.dto;

public record BookResponse(
        Long id,
        Long authorId,
        String title,
        String author,
        String isbn,
        String category,
        Integer publishedYear,
        boolean available
) {
}
