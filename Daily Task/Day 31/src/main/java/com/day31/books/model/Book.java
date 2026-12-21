package com.day31.books.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Book resource returned by the API")
@JacksonXmlRootElement(localName = "book")
public class Book {
    @Schema(description = "Unique book ID", example = "1")
    private Long id;

    @Schema(description = "Linked author ID", example = "1")
    private Long authorId;

    @Schema(description = "Title of the book", example = "Clean Code Handbook")
    private String title;

    @Schema(description = "Author display name", example = "Author One")
    private String author;

    @Schema(description = "Validated ISBN-10 or ISBN-13", example = "978-0-306-40615-7")
    private String isbn;

    @Schema(description = "Book category/genre", example = "Software Engineering")
    private String category;

    @Schema(description = "Year of publication", example = "2019")
    private Integer publishedYear;

    @Schema(description = "Availability flag", example = "true")
    private boolean available;

    public Book() {}

    public Book(Long id, Long authorId, String title, String author, String isbn,
                String category, Integer publishedYear, boolean available) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.publishedYear = publishedYear;
        this.available = available;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
