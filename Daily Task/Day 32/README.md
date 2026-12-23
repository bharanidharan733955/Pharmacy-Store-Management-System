# Day 32 — Books API Connected to MySQL (JPA, Derived Queries, `@Query`, Flyway)

## Features Implemented
1. **MySQL + Flyway Schema Migration (`V1__create_books_and_authors_schema.sql`)**:
   - Creates `authors` and `books` tables with `FOREIGN KEY`, `UNIQUE (isbn)`, and indexes (`idx_books_author`, `idx_books_category`, `idx_books_published_year`), and seeds initial records.
   - `spring.jpa.hibernate.ddl-auto=validate` ensures Hibernate validates entities against the Flyway-managed schema.
2. **JPA Entities**:
   - `AuthorEntity` (`authors`) and `BookEntity` (`books`, with `@ManyToOne(fetch = FetchType.LAZY)`)
3. **Repository Queries (`BookRepository`)**:
   - **Derived query:** `findByAuthorContainingIgnoreCase(String author)` (`GET /api/books/search/author?name=...`)
   - Additional derived queries: `findByCategoryIgnoreCase`, `findByAvailableTrue`, `existsByIsbn`
   - **Custom `@Query` (JPQL):** `searchByFilters(category, minYear, available)` (`GET /api/books/filter?category=&minYear=&available=`)

## Run Against MySQL
```powershell
cd "Daily Task\Day 32"
# Override DB_URL, DB_USER, DB_PASSWORD as needed
mvn spring-boot:run
```
## Run Automated Tests (Flyway + H2 in MySQL Mode)
```powershell
cd "Daily Task\Day 32"
mvn test
```
