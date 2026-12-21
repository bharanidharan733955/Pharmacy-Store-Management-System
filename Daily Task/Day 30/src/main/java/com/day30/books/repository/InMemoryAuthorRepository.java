package com.day30.books.repository;

import com.day30.books.model.Author;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryAuthorRepository {
    private final Map<Long, Author> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public InMemoryAuthorRepository() {
        save(new Author(null, "Author One", "Software craftsmanship specialist"));
        save(new Author(null, "Author Two", "Java platform specialist"));
        save(new Author(null, "Author Three", "Spring Boot educator"));
    }

    public List<Author> findAll() {
        List<Author> list = new ArrayList<>(store.values());
        list.sort(Comparator.comparing(Author::getId));
        return list;
    }

    public Optional<Author> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Author save(Author author) {
        if (author.getId() == null) {
            author.setId(idSequence.incrementAndGet());
        }
        store.put(author.getId(), author);
        return author;
    }
}
