package com.day30.books;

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
public class Day30ValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("1. Valid ISBN-13 passes @ValidIsbn and creates book (201 Created)")
    public void testValidIsbn13CreatesBook() throws Exception {
        String body = """
                {
                  "authorId": 1,
                  "title": "Software Craftsmanship",
                  "isbn": "978-0-306-40615-7",
                  "category": "Engineering",
                  "publishedYear": 2024,
                  "available": true
                }
                """;
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/books/\\d+")))
                .andExpect(jsonPath("$.isbn").value("978-0-306-40615-7"));
    }

    @Test
    @DisplayName("2. Valid ISBN-10 passes @ValidIsbn and creates book (201 Created)")
    public void testValidIsbn10CreatesBook() throws Exception {
        String body = """
                {
                  "authorId": 2,
                  "title": "Algorithms Primer",
                  "isbn": "0-306-40615-2",
                  "category": "Computer Science",
                  "publishedYear": 2023,
                  "available": true
                }
                """;
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("0-306-40615-2"));
    }

    @Test
    @DisplayName("3. Invalid ISBN checksum returns RFC 7807 ProblemDetail with field errors list")
    public void testInvalidIsbnReturnsProblemDetail() throws Exception {
        String body = """
                {
                  "title": "Bad ISBN Book",
                  "author": "Author One",
                  "isbn": "978-0-306-40615-0",
                  "category": "Java",
                  "publishedYear": 2024
                }
                """;
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("isbn"))
                .andExpect(jsonPath("$.errors[0].message", containsString("Invalid ISBN")));
    }

    @Test
    @DisplayName("4. Multiple invalid fields return ProblemDetail with all field errors")
    public void testMultipleFieldErrorsInProblemDetail() throws Exception {
        String body = """
                {
                  "title": "A",
                  "isbn": "12345",
                  "category": "",
                  "publishedYear": 1200
                }
                """;
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[*].field", hasItems("title", "isbn", "category", "publishedYear")));
    }

    @Test
    @DisplayName("5. PATCH /api/books/{id} validates optional @ValidIsbn and returns ProblemDetail on error")
    public void testPatchInvalidIsbnReturnsProblemDetail() throws Exception {
        mockMvc.perform(patch("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\": \"INVALID-ISBN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("isbn"));
    }

    @Test
    @DisplayName("6. Missing book returns 404 ProblemDetail")
    public void testNotFoundReturnsProblemDetail() throws Exception {
        mockMvc.perform(get("/api/books/999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail", containsString("999")));
    }
}
