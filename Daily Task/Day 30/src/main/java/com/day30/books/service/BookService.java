package com.day30.books.service;

import com.day30.books.dto.BookRequest;
import com.day30.books.dto.PatchBookRequest;
import com.day30.books.exception.AuthorNotFoundException;
import com.day30.books.exception.BookNotFoundException;
import com.day30.books.model.Author;
import com.day30.books.model.Book;
import com.day30.books.repository.InMemoryAuthorRepository;
import com.day30.books.repository.InMemoryBookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class BookService {
    private final InMemoryBookRepository bookRepository;
    private final InMemoryAuthorRepository authorRepository;

    public BookService(InMemoryBookRepository bookRepository, InMemoryAuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public List<Author> getAllAuthors() {
        return authorRepository.findAll();
    }

    public Author getAuthorById(Long id) {
        return authorRepository.findById(id).orElseThrow(() -> new AuthorNotFoundException(id));
    }

    public List<Book> getBooksByAuthorId(Long authorId) {
        getAuthorById(authorId);
        return bookRepository.findByAuthorId(authorId);
    }

    public List<Book> searchBooks(String title, String author, String category, Boolean available) {
        return bookRepository.findAll().stream()
                .filter(b -> title == null || title.isBlank()
                        || b.getTitle().toLowerCase(Locale.ROOT).contains(title.trim().toLowerCase(Locale.ROOT)))
                .filter(b -> author == null || author.isBlank()
                        || b.getAuthor().toLowerCase(Locale.ROOT).contains(author.trim().toLowerCase(Locale.ROOT)))
                .filter(b -> category == null || category.isBlank()
                        || b.getCategory().equalsIgnoreCase(category.trim()))
                .filter(b -> available == null || b.isAvailable() == available)
                .toList();
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book createBook(BookRequest req) {
        Long authorId = req.getAuthorId();
        String authorName = req.getAuthor();
        if (authorId != null) {
            Author a = getAuthorById(authorId);
            authorName = a.getName();
        }
        return bookRepository.save(new Book(
                null, authorId, req.getTitle().trim(),
                authorName != null ? authorName.trim() : "Unknown Author",
                req.getIsbn().trim(), req.getCategory().trim(),
                req.getPublishedYear(), req.getAvailable() == null || req.getAvailable()
        ));
    }

    public Book createBookForAuthor(Long authorId, BookRequest req) {
        Author a = getAuthorById(authorId);
        return bookRepository.save(new Book(
                null, a.getId(), req.getTitle().trim(), a.getName(),
                req.getIsbn().trim(), req.getCategory().trim(),
                req.getPublishedYear(), req.getAvailable() == null || req.getAvailable()
        ));
    }

    public Book updateBook(Long id, BookRequest req) {
        Book existing = getBookById(id);
        if (req.getAuthorId() != null) {
            Author a = getAuthorById(req.getAuthorId());
            existing.setAuthorId(a.getId());
            existing.setAuthor(a.getName());
        } else if (req.getAuthor() != null && !req.getAuthor().isBlank()) {
            existing.setAuthor(req.getAuthor().trim());
        }
        existing.setTitle(req.getTitle().trim());
        existing.setIsbn(req.getIsbn().trim());
        existing.setCategory(req.getCategory().trim());
        existing.setPublishedYear(req.getPublishedYear());
        existing.setAvailable(req.getAvailable() == null || req.getAvailable());
        return bookRepository.save(existing);
    }

    public Book patchBook(Long id, PatchBookRequest req) {
        Book existing = getBookById(id);
        if (req.getAuthorId() != null) {
            Author a = getAuthorById(req.getAuthorId());
            existing.setAuthorId(a.getId());
            existing.setAuthor(a.getName());
        } else if (req.getAuthor() != null && !req.getAuthor().isBlank()) {
            existing.setAuthor(req.getAuthor().trim());
        }
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            existing.setTitle(req.getTitle().trim());
        }
        if (req.getIsbn() != null && !req.getIsbn().isBlank()) {
            existing.setIsbn(req.getIsbn().trim());
        }
        if (req.getCategory() != null && !req.getCategory().isBlank()) {
            existing.setCategory(req.getCategory().trim());
        }
        if (req.getPublishedYear() != null) {
            existing.setPublishedYear(req.getPublishedYear());
        }
        if (req.getAvailable() != null) {
            existing.setAvailable(req.getAvailable());
        }
        return bookRepository.save(existing);
    }

    public void deleteBook(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new BookNotFoundException(id);
        }
    }
}
