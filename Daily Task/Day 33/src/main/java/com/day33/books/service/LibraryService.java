package com.day33.books.service;

import com.day33.books.dto.AuthorWithBooksResponse;
import com.day33.books.dto.BorrowRequest;
import com.day33.books.dto.LoanResponse;
import com.day33.books.entity.AuthorEntity;
import com.day33.books.entity.BookEntity;
import com.day33.books.entity.LoanEntity;
import com.day33.books.repository.AuthorRepository;
import com.day33.books.repository.BookRepository;
import com.day33.books.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class LibraryService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public LibraryService(
            AuthorRepository authorRepository,
            BookRepository bookRepository,
            LoanRepository loanRepository
    ) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional(readOnly = true)
    public List<AuthorWithBooksResponse> getAuthorsWithBooksFetchJoin() {
        return authorRepository.findAllWithBooksFetchJoin().stream()
                .map(this::toAuthorWithBooks)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<Map<String, Object>> getBooksPaged(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(100, Math.max(1, size)),
                Sort.by(sortDir, sortBy)
        );
        return bookRepository.findAll(pageable).map(this::toBookMap);
    }

    /**
     * Transactional borrow operation:
     * decrements availableCopies and records a LoanEntity atomically.
     * If simulateFailure=true (or out of stock), RuntimeException rolls back BOTH changes.
     */
    @Transactional
    public LoanResponse borrowBook(BorrowRequest request) {
        BookEntity book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + request.bookId()));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies left for book: " + book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        BookEntity updatedBook = bookRepository.saveAndFlush(book);

        String now = LocalDateTime.now().toString();
        LoanEntity loan = loanRepository.save(new LoanEntity(updatedBook, request.borrowerName().trim(), now, "BORROWED"));

        if (request.simulateFailure()) {
            throw new RuntimeException("Simulated failure after stock update — transaction must roll back!");
        }

        return new LoanResponse(
                loan.getId(),
                updatedBook.getId(),
                updatedBook.getTitle(),
                loan.getBorrowerName(),
                updatedBook.getAvailableCopies(),
                updatedBook.getVersion(),
                loan.getStatus(),
                loan.getBorrowedAt()
        );
    }

    private AuthorWithBooksResponse toAuthorWithBooks(AuthorEntity author) {
        List<AuthorWithBooksResponse.BookSummary> summaries = author.getBooks().stream()
                .map(b -> new AuthorWithBooksResponse.BookSummary(
                        b.getId(), b.getTitle(), b.getIsbn(), b.getCategory(),
                        b.getPublishedYear(), b.getAvailableCopies(), b.getVersion()
                ))
                .toList();
        return new AuthorWithBooksResponse(author.getId(), author.getName(), author.getBio(), summaries);
    }

    private Map<String, Object> toBookMap(BookEntity book) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", book.getId());
        map.put("title", book.getTitle());
        map.put("authorName", book.getAuthor().getName());
        map.put("isbn", book.getIsbn());
        map.put("category", book.getCategory());
        map.put("publishedYear", book.getPublishedYear());
        map.put("availableCopies", book.getAvailableCopies());
        map.put("version", book.getVersion());
        return map;
    }
}
