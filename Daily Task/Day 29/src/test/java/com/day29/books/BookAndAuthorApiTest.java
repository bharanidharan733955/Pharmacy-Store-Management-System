package com.day29.books;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BookAndAuthorApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("1. GET /api/books supports JSON via Accept: application/json")
    public void testJsonContentNegotiation() throws Exception {
        mockMvc.perform(get("/api/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
    }

    @Test
    @DisplayName("2. GET /api/books/{id} supports XML via Accept: application/xml")
    public void testXmlContentNegotiation() throws Exception {
        mockMvc.perform(get("/api/books/1").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<book>")))
                .andExpect(content().string(containsString("<title>Clean Code Handbook</title>")));
    }

    @Test
    @DisplayName("3. PATCH /api/books/{id} partially updates only provided fields")
    public void testPatchPartialUpdate() throws Exception {
        mockMvc.perform(patch("/api/books/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{\"available\": true, \"publishedYear\": 2024}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.publishedYear").value(2024))
                .andExpect(jsonPath("$.title").value("Distributed Data Systems"));
    }

    @Test
    @DisplayName("4. Nested GET /api/authors/{id}/books returns books for that author (JSON & XML)")
    public void testNestedAuthorBooks() throws Exception {
        mockMvc.perform(get("/api/authors/2/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].authorId").value(2));

        mockMvc.perform(get("/api/authors/2/books").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<authorId>2</authorId>")));
    }

    @Test
    @DisplayName("5. Nested POST /api/authors/{id}/books creates book for author and returns 201 + Location")
    public void testCreateNestedAuthorBook() throws Exception {
        String body = """
                {
                  "title": "Spring Security Essentials",
                  "isbn": "978-0000000099",
                  "category": "Security",
                  "publishedYear": 2025,
                  "available": true
                }
                """;
        mockMvc.perform(post("/api/authors/3/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/books/\\d+")))
                .andExpect(jsonPath("$.authorId").value(3))
                .andExpect(jsonPath("$.author").value("Author Three"));
    }

    @Test
    @DisplayName("6. Nested GET /api/authors/{id}/books returns 404 for unknown author")
    public void testUnknownAuthorReturns404() throws Exception {
        mockMvc.perform(get("/api/authors/999/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
