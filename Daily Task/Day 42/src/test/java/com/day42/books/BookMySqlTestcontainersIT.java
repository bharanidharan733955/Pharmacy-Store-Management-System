package com.day42.books;

import com.day42.books.entity.Book;
import com.day42.books.repository.BookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Full @SpringBootTest integration test backed by a real MySQL container via Testcontainers.
 * Run with (requires Docker + Maven Central access to download testcontainers-mysql once):
 *   mvn -Ptestcontainers -f "Daily Task\Day 42\pom.xml" test -Dtest=BookMySqlTestcontainersIT
 */
@SpringBootTest
@Testcontainers
@DisplayName("Books API @SpringBootTest with Testcontainers MySQL")
class BookMySqlTestcontainersIT {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("books_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void registerMySqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Persists and retrieves Book in real MySQL container")
    void testSaveAndFindInMySql() {
        Book saved = bookRepository.save(new Book("Domain-Driven Design", "Eric Evans"));
        assertNotNull(saved.getId());

        Book found = bookRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Domain-Driven Design", found.getTitle());
        assertEquals("Eric Evans", found.getAuthor());
    }
}
