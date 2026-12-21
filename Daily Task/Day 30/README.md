# Day 30 — Books API Validation, Custom `@ValidIsbn`, and `ProblemDetail`

## Features Added
1. **Custom `@ValidIsbn` Annotation (`com.day30.books.validation`)**:
   - `ValidIsbn.java` + `IsbnValidator.java` validates **ISBN-10** (mod-11 checksum, supporting `X`) and **ISBN-13** (mod-10 alternating `1`/`3` weight checksum), ignoring hyphens and spaces.
   - Allows `null` so optional `PATCH` payloads skip validation when `isbn` is omitted.
2. **Bean Validation on DTOs**:
   - `BookRequest` (`POST` / `PUT`): `@NotBlank`, `@Size`, `@ValidIsbn`, `@Min(1450)`, `@Max(2100)`.
   - `PatchBookRequest` (`PATCH`): optional validated fields including `@ValidIsbn`.
3. **Global Handler Returning RFC 7807 `ProblemDetail`**:
   - `GlobalExceptionHandler` (`@RestControllerAdvice`) returns `org.springframework.http.ProblemDetail` with `title`, `type`, `status`, `detail`, `instance`, `timestamp`, and an `errors` list of `{ field, rejectedValue, message }`.

## Run & Test
```powershell
cd "Daily Task\Day 30"
mvn -o test
mvn -o spring-boot:run
```
Base URL: `http://localhost:8089`
