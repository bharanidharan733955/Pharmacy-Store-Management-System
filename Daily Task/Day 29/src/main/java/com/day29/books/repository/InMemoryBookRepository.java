package com.day29.books.repository;

import com.day29.books.model.Book;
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
        save(new Book(null, 1L, "Clean Code Handbook", "Author One", "978-0000000001", "Software Engineering", 2019, true));
        save(new Book(null, 2L, "Modern Java Patterns", "Author Two", "978-0000000002", "Java", 2021, true));
        save(new Book(null, 2L, "Java Concurrency Guide", "Author Two", "978-0000000003", "Java", 2023, true));
        save(new Book(null, 3L, "Spring Boot Fundamentals", "Author Three", "978-0000000004", "Spring Boot", 2022, true));
        save(new Book(null, 4L, "Distributed Data Systems", "Author Four", "978-0000000005", "Architecture", 2020, false));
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
