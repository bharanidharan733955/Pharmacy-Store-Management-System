package com.day28.books;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("1. POST /api/books returns 201 Created with Location header, then GET/PUT/PATCH/DELETE 204")
    public void testCrudWithLocationAnd204Delete() throws Exception {
        String createBody = """
                {
                  "title": "Domain-Driven Design",
                  "author": "Eric Evans",
                  "isbn": "978-0321125217",
                  "category": "Architecture",
                  "publishedYear": 2003,
                  "available": true
                }
                """;

        MvcResult createRes = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/books/\\d+")))
                .andExpect(jsonPath("$.title").value("Domain-Driven Design"))
                .andReturn();

        JsonNode created = objectMapper.readTree(createRes.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        // GET by ID
        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Eric Evans"));

        // Search by query params
        mockMvc.perform(get("/api/books").param("author", "Evans").param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].title", hasItem("Domain-Driven Design")));

        // PUT update
        String updateBody = """
                {
                  "title": "Domain-Driven Design (Revised)",
                  "author": "Eric Evans",
                  "isbn": "978-0321125217",
                  "category": "Architecture",
                  "publishedYear": 2004,
                  "available": false
                }
                """;
        mockMvc.perform(put("/api/books/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Domain-Driven Design (Revised)"))
                .andExpect(jsonPath("$.available").value(false));

        // PATCH update
        mockMvc.perform(patch("/api/books/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        // DELETE -> 204 No Content
        mockMvc.perform(delete("/api/books/{id}", id))
                .andExpect(status().isNoContent());

        // GET after delete -> 404 Not Found
        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("2. Search seeded books by category and availability query parameters")
    public void testSearchWithQueryParams() throws Exception {
        mockMvc.perform(get("/api/books").param("category", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));
    }
}
