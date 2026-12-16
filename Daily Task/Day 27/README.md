# Day 27 — REST API Design Review: School Library

## Part 1: School Library REST API Design

**Base URL:** `/api/v1`  
**Media Type:** `application/json`

### Core Resources
1. **`books`** — Library catalog items (ISBN, title, author, category, totalCopies, availableCopies)
2. **`members`** — Students and faculty registered in the library (id, name, role, gradeOrDept, email, active)
3. **`loans`** — Book issue & return transactions (id, bookId, memberId, issuedAt, dueDate, returnedAt, status)
4. **`reservations`** — Holds placed when all copies are checked out (id, bookId, memberId, reservedAt, status)
5. **`fines`** — Overdue penalties linked to loans (id, loanId, amount, status, paidAt)

### Endpoint Specification
| Resource | Method | URL | Purpose | Success Status | Error Status Codes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Books | `GET` | `/api/v1/books?category=&author=&page=0&size=20` | List/filter paginated books | `200 OK` | `400 Bad Request` |
| Books | `GET` | `/api/v1/books/{bookId}` | Fetch a single book | `200 OK` | `404 Not Found` |
| Books | `POST` | `/api/v1/books` | Add a new book to catalog | `201 Created` (`Location` header) | `400 Bad Request`, `409 Conflict` (duplicate ISBN) |
| Books | `PUT` | `/api/v1/books/{bookId}` | Replace full book metadata | `200 OK` | `400 Bad Request`, `404 Not Found` |
| Books | `PATCH` | `/api/v1/books/{bookId}` | Update partial fields (e.g. `totalCopies`) | `200 OK` | `400 Bad Request`, `404 Not Found` |
| Books | `DELETE` | `/api/v1/books/{bookId}` | Remove a book from catalog | `204 No Content` | `404 Not Found`, `409 Conflict` (active loans exist) |
| Members | `GET` | `/api/v1/members?role=STUDENT` | List/filter library members | `200 OK` | `400 Bad Request` |
| Members | `GET` | `/api/v1/members/{memberId}` | Get member profile | `200 OK` | `404 Not Found` |
| Members | `POST` | `/api/v1/members` | Register a new member | `201 Created` | `400 Bad Request`, `409 Conflict` |
| Members | `PATCH` | `/api/v1/members/{memberId}` | Update member status/details | `200 OK` | `400 Bad Request`, `404 Not Found` |
| Loans | `GET` | `/api/v1/members/{memberId}/loans?status=ACTIVE` | List loans for a member | `200 OK` | `404 Not Found` |
| Loans | `POST` | `/api/v1/loans` | Issue a book to a member | `201 Created` | `400 Bad Request`, `404 Not Found`, `409 Conflict` (no copies available) |
| Loans | `PATCH` | `/api/v1/loans/{loanId}` | Return or renew a loan (`{ "status": "RETURNED" }`) | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` (already returned) |
| Reservations | `POST` | `/api/v1/books/{bookId}/reservations` | Reserve an unavailable book | `201 Created` | `404 Not Found`, `409 Conflict` (already reserved) |
| Reservations | `DELETE` | `/api/v1/reservations/{reservationId}` | Cancel a reservation | `204 No Content` | `404 Not Found` |
| Fines | `GET` | `/api/v1/members/{memberId}/fines?status=UNPAID` | List unpaid/paid fines | `200 OK` | `404 Not Found` |
| Fines | `POST` | `/api/v1/fines/{fineId}/payments` | Record fine payment | `201 Created` | `404 Not Found`, `409 Conflict` (already paid) |

---

## Part 2: Critique & Fix of 10 Badly Designed Endpoints

| # | Bad Endpoint | What Is Wrong | Fixed Endpoint & Status Code |
| :--- | :--- | :--- | :--- |
| 1 | `GET /deleteBook?id=5` | Uses `GET` (supposed to be safe/idempotent) for a destructive delete; puts verb `deleteBook` in URL; uses query param instead of path ID. | `DELETE /api/v1/books/5` → `204 No Content` |
| 2 | `POST /getAllBooks` | Uses `POST` for a read-only query (breaks caching and HTTP semantics); includes verb `getAllBooks` in URI. | `GET /api/v1/books` → `200 OK` |
| 3 | `GET /createStudent?name=John&grade=10` | Mutates server state via `GET`; exposes PII in URL/server logs; uses verb `createStudent`. | `POST /api/v1/members` with JSON body → `201 Created` |
| 4 | `POST /api/book/update` | Singular resource (`book`), verb (`update`), wrong HTTP method (`POST`), and no target resource ID in path. | `PUT /api/v1/books/{bookId}` (full) or `PATCH /api/v1/books/{bookId}` (partial) → `200 OK` |
| 5 | `GET /api/getMemberById/7` | RPC-style verb `getMemberById` in path; mixes camelCase verb with resource ID. | `GET /api/v1/members/7` → `200 OK` (`404 Not Found` if missing) |
| 6 | `GET /api/books/searchByAuthorName?authorName=Rowling` | RPC action name `searchByAuthorName` instead of filtering the `books` collection. | `GET /api/v1/books?author=Rowling` → `200 OK` |
| 7 | `POST /api/books/12/borrowBook` | Verb `borrowBook` in URI; borrows should create a `loan` resource rather than invoke an RPC method on a book. | `POST /api/v1/loans` (`{ "bookId": 12, "memberId": 7 }`) → `201 Created` |
| 8 | `PUT /api/loans/45/returnBook` | Verb `returnBook` in URI; `PUT` implies replacing the whole resource, whereas returning updates `status` and `returnedAt`. | `PATCH /api/v1/loans/45` (`{ "status": "RETURNED" }`) → `200 OK` |
| 9 | `DELETE /api/books` (returns `200 { "success": false }`) | Targets the entire collection instead of a specific resource; returns `200 OK` for a failed operation instead of a `4xx` status code. | `DELETE /api/v1/books/{bookId}` → `204 No Content` (`404 Not Found` / `409 Conflict` on failure) |
| 10 | `POST /api/fines/pay?loanId=9&amount=50` (always returns `200`) | Verb `pay` in path, mutation parameters in query string instead of JSON body, and no conflict handling if the fine is already paid. | `POST /api/v1/fines/{fineId}/payments` with JSON body → `201 Created` (`409 Conflict` if already paid) |
