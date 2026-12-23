package com.day33.books.controller;

import com.day33.books.dto.AuthorWithBooksResponse;
import com.day33.books.dto.BorrowRequest;
import com.day33.books.dto.LoanResponse;
import com.day33.books.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/authors/with-books")
    public ResponseEntity<List<AuthorWithBooksResponse>> getAuthorsWithBooks() {
        return ResponseEntity.ok(libraryService.getAuthorsWithBooksFetchJoin());
    }

    @GetMapping("/books/paged")
    public ResponseEntity<Page<Map<String, Object>>> getBooksPaged(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "2") int size,
            @RequestParam(name = "sortBy", defaultValue = "publishedYear") String sortBy,
            @RequestParam(name = "direction", defaultValue = "desc") String direction
    ) {
        return ResponseEntity.ok(libraryService.getBooksPaged(page, size, sortBy, direction));
    }

    @PostMapping("/loans/borrow")
    public ResponseEntity<LoanResponse> borrowBook(@Valid @RequestBody BorrowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libraryService.borrowBook(request));
    }
}
