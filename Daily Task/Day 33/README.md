# Day 33 — Author ↔ Book Relationships, Pagination/Sorting, Fetch Join (N+1 Fix), Transactional Borrow & `@Version`

## Features Implemented
1. **Bidirectional `AuthorEntity ↔ BookEntity` Relationship:**
   - `AuthorEntity` (`@OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)` + `addBook()` helper)
   - `BookEntity` (`@ManyToOne(fetch = FetchType.LAZY, optional = false)` + `@JoinColumn(name = "author_id")`)
   - `LoanEntity` (`@ManyToOne(fetch = FetchType.LAZY, optional = false)` + `@JoinColumn(name = "book_id")`)
2. **Paginated & Sorted Listing:**
   - `GET /api/books/paged?page=0&size=2&sortBy=publishedYear&direction=desc`
3. **N+1 Query Fix with Fetch Join:**
   - `AuthorRepository.findAllWithBooksFetchJoin()` uses `SELECT DISTINCT a FROM AuthorEntity a LEFT JOIN FETCH a.books ORDER BY a.id ASC` (verified `prepareStatementCount == 1` via Hibernate statistics).
   - Endpoint: `GET /api/authors/with-books`
4. **Transactional "Borrow" with Rollback on Failure:**
   - `POST /api/loans/borrow` (`{ bookId, borrowerName, simulateFailure }`)
   - Decrements `availableCopies` and saves `LoanEntity` inside `@Transactional`; setting `simulateFailure: true` throws a `RuntimeException` and rolls back **both** writes.
5. **Optimistic Locking (`@Version`):**
   - `BookEntity.version` (`@Version`) detects concurrent stale updates and throws `ObjectOptimisticLockingFailureException` (mapped to `409 Conflict` in `GlobalExceptionHandler`).

## Run Tests
```powershell
cd "Daily Task\Day 33"
mvn -o test
```
