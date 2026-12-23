package com.day33.books;

import com.day33.books.dto.BorrowRequest;
import com.day33.books.dto.LoanResponse;
import com.day33.books.entity.AuthorEntity;
import com.day33.books.entity.BookEntity;
import com.day33.books.repository.AuthorRepository;
import com.day33.books.repository.BookRepository;
import com.day33.books.repository.LoanRepository;
import com.day33.books.service.LibraryService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class Day33JpaAdvancedTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private LibraryService libraryService;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("1. Fetch join (LEFT JOIN FETCH) loads authors + books in 1 SQL query (fixes N+1)")
    public void testFetchJoinFixesNPlusOne() throws Exception {
        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        List<AuthorEntity> authors = authorRepository.findAllWithBooksFetchJoin();
        assertEquals(3, authors.size());
        int totalBooks = authors.stream().mapToInt(a -> a.getBooks().size()).sum();
        assertEquals(5, totalBooks);
        // Single SQL statement fetched all authors and their books (no N+1)
        assertEquals(1L, stats.getPrepareStatementCount());

        mockMvc.perform(get("/api/authors/with-books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[1].books", hasSize(2)));
    }

    @Test
    @DisplayName("2. Paginated & sorted listing returns exact page size, metadata, and order")
    public void testPaginatedAndSortedListing() throws Exception {
        mockMvc.perform(get("/api/books/paged")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "publishedYear")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].publishedYear").value(2024))
                .andExpect(jsonPath("$.content[1].publishedYear").value(2023));
    }

    @Test
    @DisplayName("3. Transactional borrow commits on success and rolls back stock + loan on failure")
    public void testBorrowTransactionCommitAndRollback() {
        BookEntity before = bookRepository.findById(4L).orElseThrow();
        int initialCopies = before.getAvailableCopies();
        long initialLoans = loanRepository.count();

        // Simulate failure -> MUST roll back BOTH availableCopies decrement AND loan insert
        assertThrows(RuntimeException.class,
                () -> libraryService.borrowBook(new BorrowRequest(4L, "Alice Fail", true)));

        BookEntity afterRollback = bookRepository.findById(4L).orElseThrow();
        assertEquals(initialCopies, afterRollback.getAvailableCopies());
        assertEquals(initialLoans, loanRepository.count());

        // Normal borrow -> MUST commit both
        LoanResponse loan = libraryService.borrowBook(new BorrowRequest(4L, "Bob Success", false));
        assertEquals(initialCopies - 1, loan.remainingCopies());
        assertEquals(initialLoans + 1, loanRepository.count());
    }

    @Test
    @DisplayName("4. @Version optimistic locking throws ObjectOptimisticLockingFailureException on stale update")
    public void testOptimisticLockVersionConflict() {
        // Two detached reads see the exact same version
        BookEntity tx1Book = bookRepository.findById(1L).orElseThrow();
        BookEntity tx2Book = bookRepository.findById(1L).orElseThrow();
        assertEquals(tx1Book.getVersion(), tx2Book.getVersion());

        // First transaction commits and increments version
        tx1Book.setAvailableCopies(tx1Book.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(tx1Book);

        // Second transaction tries to save stale version -> MUST throw conflict exception
        tx2Book.setAvailableCopies(tx2Book.getAvailableCopies() - 1);
        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> bookRepository.saveAndFlush(tx2Book));
    }
}
