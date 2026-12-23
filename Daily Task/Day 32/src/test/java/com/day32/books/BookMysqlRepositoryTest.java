package com.day32.books;

import com.day32.books.entity.BookEntity;
import com.day32.books.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class BookMysqlRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("1. Flyway V1 migration creates schema and seeds 5 books")
    public void testFlywaySeededBooks() {
        List<BookEntity> all = bookRepository.findAll();
        assertEquals(5, all.size());
    }

    @Test
    @DisplayName("2. Derived query findByAuthorContainingIgnoreCase matches partial case-insensitive author")
    public void testDerivedQueryFindByAuthorContainingIgnoreCase() throws Exception {
        List<BookEntity> matches = bookRepository.findByAuthorContainingIgnoreCase("bloch");
        assertEquals(2, matches.size());

        mockMvc.perform(get("/api/books/search/author").param("name", "bloch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].author", everyItem(containsString("Bloch"))));
    }

    @Test
    @DisplayName("3. Custom @Query searchByFilters filters by category, minYear, and availability")
    public void testCustomAtQuerySearchByFilters() throws Exception {
        mockMvc.perform(get("/api/books/filter")
                        .param("category", "Java")
                        .param("minYear", "2022")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Java Concurrency Guide"));
    }

    @Test
    @DisplayName("4. Full CRUD cycle via REST persists through JPA repository")
    public void testCrudEndpoints() throws Exception {
        String createJson = """
                {
                  "authorId": 1,
                  "title": "Clean Architecture",
                  "author": "Robert Martin",
                  "isbn": "978-0-13-449416-6",
                  "category": "Architecture",
                  "publishedYear": 2017,
                  "available": true
                }
                """;
        MvcResult createRes = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/books/\\d+")))
                .andReturn();

        long id = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Architecture"));

        mockMvc.perform(delete("/api/books/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isNotFound());
    }
}
