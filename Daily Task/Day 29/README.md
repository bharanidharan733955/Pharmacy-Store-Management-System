# Day 29 — Extended Books API (JSON/XML, PATCH, Nested `/authors/{id}/books`)

## New Extensions Over Day 28
1. **JSON & XML Content Negotiation via `Accept` header:**
   - Added `jackson-dataformat-xml` and `produces = { application/json, application/xml }` on both `BookController` and `AuthorController`.
   - `Accept: application/json` → JSON response.
   - `Accept: application/xml` → XML response (`<book>...</book>`, `<author>...</author>`, `<List>...</List>`).
2. **Validated `PATCH /api/books/{id}`:**
   - Uses `PatchBookRequest` so only non-null fields are updated while enforcing Bean Validation constraints.
3. **Nested Author–Books Resource:**
   - `GET /api/authors`
   - `GET /api/authors/{id}`
   - `GET /api/authors/{id}/books` (`404 Not Found` if author does not exist)
   - `POST /api/authors/{id}/books` (`201 Created` + `Location` header)

## Run & Test
```powershell
cd "Daily Task\Day 29"
mvn test
mvn spring-boot:run
```
Base URL: `http://localhost:8088`  
Postman Collection: `postman/Day29_Books_API.postman_collection.json`
