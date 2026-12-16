package com.day28.books.service;

import com.day28.books.dto.BookRequest;
import com.day28.books.exception.BookNotFoundException;
import com.day28.books.model.Book;
import com.day28.books.repository.InMemoryBookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class BookService {

    private final InMemoryBookRepository repository;

    public BookService(InMemoryBookRepository repository) {
        this.repository = repository;
    }

    public List<Book> searchBooks(String title, String author, String category, Boolean available) {
        return repository.findAll().stream()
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
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book createBook(BookRequest req) {
        Book book = new Book(
                null,
                req.getTitle().trim(),
                req.getAuthor().trim(),
                req.getIsbn().trim(),
                req.getCategory().trim(),
                req.getPublishedYear(),
                req.getAvailable() == null || req.getAvailable()
        );
        return repository.save(book);
    }

    public Book updateBook(Long id, BookRequest req) {
        Book existing = getBookById(id);
        existing.setTitle(req.getTitle().trim());
        existing.setAuthor(req.getAuthor().trim());
        existing.setIsbn(req.getIsbn().trim());
        existing.setCategory(req.getCategory().trim());
        existing.setPublishedYear(req.getPublishedYear());
        existing.setAvailable(req.getAvailable() == null || req.getAvailable());
        return repository.save(existing);
    }

    public Book patchBook(Long id, Map<String, Object> updates) {
        Book existing = getBookById(id);
        if (updates.containsKey("title") && updates.get("title") != null) {
            existing.setTitle(String.valueOf(updates.get("title")).trim());
        }
        if (updates.containsKey("author") && updates.get("author") != null) {
            existing.setAuthor(String.valueOf(updates.get("author")).trim());
        }
        if (updates.containsKey("isbn") && updates.get("isbn") != null) {
            existing.setIsbn(String.valueOf(updates.get("isbn")).trim());
        }
        if (updates.containsKey("category") && updates.get("category") != null) {
            existing.setCategory(String.valueOf(updates.get("category")).trim());
        }
        if (updates.containsKey("publishedYear") && updates.get("publishedYear") instanceof Number n) {
            existing.setPublishedYear(n.intValue());
        }
        if (updates.containsKey("available") && updates.get("available") instanceof Boolean b) {
            existing.setAvailable(b);
        }
        return repository.save(existing);
    }

    public void deleteBook(Long id) {
        if (!repository.deleteById(id)) {
            throw new BookNotFoundException(id);
        }
    }
}
