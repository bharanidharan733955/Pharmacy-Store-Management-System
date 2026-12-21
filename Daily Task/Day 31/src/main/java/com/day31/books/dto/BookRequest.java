package com.day31.books.dto;

import com.day31.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload for creating (POST) or replacing (PUT) a book")
public class BookRequest {

    @Schema(description = "Optional existing author ID", example = "1")
    private Long authorId;

    @Schema(description = "Book title (2-200 chars)", example = "Software Craftsmanship")
    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    private String title;

    @Schema(description = "Author name if authorId is omitted", example = "Author One")
    @Size(min = 2, max = 120, message = "Author must be between 2 and 120 characters")
    private String author;

    @Schema(description = "Valid ISBN-10 or ISBN-13 with matching check digit", example = "978-0-306-40615-7")
    @NotBlank(message = "ISBN is required")
    @ValidIsbn
    private String isbn;

    @Schema(description = "Book category", example = "Software Engineering")
    @NotBlank(message = "Category is required")
    @Size(min = 2, max = 80, message = "Category must be between 2 and 80 characters")
    private String category;

    @Schema(description = "Year published (1450-2100)", example = "2024")
    @NotNull(message = "Published year is required")
    @Min(value = 1450, message = "Published year must be >= 1450")
    @Max(value = 2100, message = "Published year must be <= 2100")
    private Integer publishedYear;

    @Schema(description = "Whether the book is available", example = "true")
    private Boolean available = true;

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
