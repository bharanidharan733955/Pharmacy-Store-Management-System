# Day 28 — Books In-Memory REST API

## Features
- **In-memory storage** (`ConcurrentHashMap<Long, Book>` + `AtomicLong` sequence) pre-seeded with 4 books.
- **CRUD endpoints** under `/api/books`:
  - `GET /api/books` (supports `?title=`, `?author=`, `?category=`, `?available=`)
  - `GET /api/books/{id}` (`200 OK` / `404 Not Found`)
  - `POST /api/books` (`201 Created` + `Location` header)
  - `PUT /api/books/{id}` (`200 OK`)
  - `PATCH /api/books/{id}` (`200 OK`)
  - `DELETE /api/books/{id}` (`204 No Content`)
- **Postman Collection:** Import `postman/Day28_Books_API.postman_collection.json` into Postman.

## Run & Test
```powershell
cd "Daily Task\Day 28"
mvn -o test
mvn -o spring-boot:run
```
Base URL: `http://localhost:8087/api/books`
