package com.day29.books.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Partial update payload for PATCH /api/books/{id}.
 * Only non-null fields are updated.
 */
public class PatchBookRequest {

    private Long authorId;

    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    private String title;

    @Size(min = 1, max = 120, message = "Author must be between 1 and 120 characters")
    private String author;

    @Size(min = 1, max = 40, message = "ISBN must be between 1 and 40 characters")
    private String isbn;

    @Size(min = 1, max = 80, message = "Category must be between 1 and 80 characters")
    private String category;

    @Min(value = 1450, message = "Published year must be >= 1450")
    @Max(value = 2100, message = "Published year must be <= 2100")
    private Integer publishedYear;

    private Boolean available;

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public void setPublishedYear(Integer publishedYear) {
        this.publishedYear = publishedYear;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}
