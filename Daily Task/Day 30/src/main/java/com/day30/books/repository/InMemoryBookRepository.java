package com.day30.books.repository;

import com.day30.books.model.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBookRepository {
    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public InMemoryBookRepository() {
        save(new Book(null, 1L, "Clean Code Handbook", "Author One", "978-0-306-40615-7", "Software Engineering", 2019, true));
        save(new Book(null, 2L, "Modern Java Patterns", "Author Two", "0-306-40615-2", "Java", 2021, true));
        save(new Book(null, 3L, "Spring Boot Fundamentals", "Author Three", "978-1-86197-876-9", "Spring Boot", 2022, true));
    }

    public List<Book> findAll() {
        List<Book> list = new ArrayList<>(store.values());
        list.sort(Comparator.comparing(Book::getId));
        return list;
    }

    public List<Book> findByAuthorId(Long authorId) {
        return findAll().stream()
                .filter(b -> Objects.equals(b.getAuthorId(), authorId))
                .toList();
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idSequence.incrementAndGet());
        }
        store.put(book.getId(), book);
        return book;
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
