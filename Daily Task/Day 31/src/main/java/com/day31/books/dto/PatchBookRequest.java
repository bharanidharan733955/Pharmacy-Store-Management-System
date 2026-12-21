package com.day31.books.dto;

import com.day31.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

@Schema(description = "Partial update payload for PATCH /api/books/{id}; omit fields you do not want to change")
public class PatchBookRequest {

    @Schema(description = "Updated author ID", example = "2")
    private Long authorId;

    @Schema(description = "Updated title", example = "Clean Code Revised")
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    private String title;

    @Schema(description = "Updated author name", example = "Author Two")
    @Size(min = 2, max = 120, message = "Author must be between 2 and 120 characters")
    private String author;

    @Schema(description = "Updated ISBN-10 or ISBN-13", example = "0-306-40615-2")
    @ValidIsbn
    private String isbn;

    @Schema(description = "Updated category", example = "Java")
    @Size(min = 2, max = 80, message = "Category must be between 2 and 80 characters")
    private String category;

    @Schema(description = "Updated publication year", example = "2025")
    @Min(value = 1450, message = "Published year must be >= 1450")
    @Max(value = 2100, message = "Published year must be <= 2100")
    private Integer publishedYear;

    @Schema(description = "Updated availability", example = "false")
    private Boolean available;

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getPublishedYear() { return publishedYear; }
    public void setPublishedYear(Integer publishedYear) { this.publishedYear = publishedYear; }
    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
}
