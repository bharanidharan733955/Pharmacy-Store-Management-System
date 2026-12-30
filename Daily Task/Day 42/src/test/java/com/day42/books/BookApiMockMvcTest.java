package com.day42.books;

import com.day42.books.entity.Book;
import com.day42.books.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Books API MockMvc Tests (200 / 201 / 400 / 401 / 403 / 404)")
class BookApiMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    private Long existingBookId;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        existingBookId = bookRepository.save(new Book("Clean Code", "Robert C. Martin")).getId();
    }

    @Test
    @DisplayName("200 OK - USER can list and fetch existing book")
    void testGetBooksReturns200() throws Exception {
        mockMvc.perform(get("/api/books").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"));

        mockMvc.perform(get("/api/books/{id}", existingBookId).with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Robert C. Martin"));
    }

    @Test
    @DisplayName("201 Created - ADMIN can create a valid book")
    void testCreateBookReturns201() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Effective Java","author":"Joshua Bloch"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Effective Java"));
    }

    @Test
    @DisplayName("400 Bad Request - ADMIN sending blank fields fails @Valid validation")
    void testInvalidBookReturns400() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","author":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("401 Unauthorized - unauthenticated request rejected")
    void testUnauthenticatedReturns401() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("403 Forbidden - USER cannot create a book")
    void testUserPostReturns403() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Forbidden Book","author":"Nope"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("404 Not Found - requesting non-existent book ID")
    void testMissingBookReturns404() throws Exception {
        mockMvc.perform(get("/api/books/99999").with(httpBasic("user", "user123")))
                .andExpect(status().isNotFound());
    }
}
