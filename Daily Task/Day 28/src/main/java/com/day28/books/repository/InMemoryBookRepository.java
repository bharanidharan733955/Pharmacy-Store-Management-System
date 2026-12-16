package com.day28.books.repository;

import com.day28.books.model.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory storage for Books using ConcurrentHashMap.
 */
@Repository
public class InMemoryBookRepository {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public InMemoryBookRepository() {
        save(new Book(null, "Clean Code", "Robert C. Martin", "978-0132350884", "Software Engineering", 2008, true));
        save(new Book(null, "Effective Java", "Joshua Bloch", "978-0134685991", "Java", 2018, true));
        save(new Book(null, "Spring in Action", "Craig Walls", "978-1617297571", "Spring Boot", 2022, true));
        save(new Book(null, "Designing Data-Intensive Applications", "Martin Kleppmann", "978-1449373320", "Architecture", 2017, false));
    }

    public List<Book> findAll() {
        List<Book> list = new ArrayList<>(store.values());
        list.sort(Comparator.comparing(Book::getId));
        return list;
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
