package com.library.service;

import com.library.model.Book;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class CatalogueService {

    private final List<Book> catalogue = new ArrayList<>();

    private final Set<Book> isbnDedup = new LinkedHashSet<>();

    public boolean addBook(Book book) {

        boolean isNew = isbnDedup.add(book);
        if (isNew) {
            catalogue.add(book);
        }
        return isNew;
    }

    public int addBooks(List<Book> books) {
        int addedCount = 0;
        for (Book book : books) {
            if (addBook(book)) {
                addedCount++;
            }
        }
        return addedCount;
    }

    public Book getByIndex(int index) {
        if (index < 0 || index >= catalogue.size()) {
            throw new IndexOutOfBoundsException("Invalid catalogue index: " + index);
        }
        return catalogue.get(index);
    }

    public Optional<Book> findByIsbn(String isbn) {
        return catalogue.stream()
                .filter(b -> b.getIsbn().equals(isbn))
                .findFirst();
    }

    public List<Book> searchByTitle(String keyword) {
        return catalogue.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(catalogue);
    }

    public Set<Book> getDedupSet() {
        return Collections.unmodifiableSet(isbnDedup);
    }

    public int size() {
        return catalogue.size();
    }

    public int getDedupSetSize() {
        return isbnDedup.size();
    }
}
