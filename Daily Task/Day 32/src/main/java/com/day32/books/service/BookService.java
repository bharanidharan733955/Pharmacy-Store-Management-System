package com.day32.books.service;

import com.day32.books.dto.BookRequest;
import com.day32.books.dto.BookResponse;
import com.day32.books.entity.AuthorEntity;
import com.day32.books.entity.BookEntity;
import com.day32.books.exception.BookNotFoundException;
import com.day32.books.repository.AuthorRepository;
import com.day32.books.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> searchByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author.trim())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> filterBooks(String category, Integer minYear, Boolean available) {
        String normCategory = (category != null && !category.isBlank()) ? category.trim() : null;
        return bookRepository.searchByFilters(normCategory, minYear, available)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public BookResponse createBook(BookRequest req) {
        if (bookRepository.existsByIsbn(req.getIsbn().trim())) {
            throw new IllegalArgumentException("Book with ISBN '" + req.getIsbn().trim() + "' already exists.");
        }
        AuthorEntity authorRef = (req.getAuthorId() != null)
                ? authorRepository.findById(req.getAuthorId()).orElse(null)
                : null;
        BookEntity saved = bookRepository.save(new BookEntity(
                authorRef,
                req.getTitle().trim(),
                req.getAuthor().trim(),
                req.getIsbn().trim(),
                req.getCategory().trim(),
                req.getPublishedYear(),
                req.getAvailable() == null || req.getAvailable()
        ));
        return toResponse(saved);
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest req) {
        BookEntity entity = findOrThrow(id);
        if (req.getAuthorId() != null) {
            entity.setAuthorRef(authorRepository.findById(req.getAuthorId()).orElse(null));
        }
        entity.setTitle(req.getTitle().trim());
        entity.setAuthor(req.getAuthor().trim());
        entity.setIsbn(req.getIsbn().trim());
        entity.setCategory(req.getCategory().trim());
        entity.setPublishedYear(req.getPublishedYear());
        entity.setAvailable(req.getAvailable() == null || req.getAvailable());
        return toResponse(bookRepository.save(entity));
    }

    @Transactional
    public void deleteBook(Long id) {
        BookEntity entity = findOrThrow(id);
        bookRepository.delete(entity);
    }

    private BookEntity findOrThrow(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    private BookResponse toResponse(BookEntity e) {
        return new BookResponse(
                e.getId(),
                e.getAuthorRef() != null ? e.getAuthorRef().getId() : null,
                e.getTitle(),
                e.getAuthor(),
                e.getIsbn(),
                e.getCategory(),
                e.getPublishedYear(),
                e.isAvailable()
        );
    }
}
