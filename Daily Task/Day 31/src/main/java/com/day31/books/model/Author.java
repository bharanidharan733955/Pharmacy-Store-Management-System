package com.day31.books.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Author profile")
@JacksonXmlRootElement(localName = "author")
public class Author {
    @Schema(description = "Unique author ID", example = "1")
    private Long id;

    @Schema(description = "Full name of the author", example = "Author One")
    private String name;

    @Schema(description = "Short biography", example = "Software craftsmanship specialist")
    private String bio;

    public Author() {}

    public Author(Long id, String name, String bio) {
        this.id = id;
        this.name = name;
        this.bio = bio;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
}
