# Day 37 — Secure the Books API

Standalone Spring Boot 3.3.4 project securing the Books API with:
- **In-DB users + BCrypt:** `UserAccount` entity stored in H2, loaded via `DatabaseUserDetailsService`, hashed with `BCryptPasswordEncoder`.
- **Roles:** `USER` and `ADMIN` seeded in `DataSeeder` (`user` / `user123`, `admin` / `admin123` — test credentials only).
- **URL-based rules (`SecurityConfig`):**
  - `GET /api/books/**` → `USER` or `ADMIN`
  - `POST /api/books/**` → `ADMIN`
- **Method-level rules (`@EnableMethodSecurity` + `@PreAuthorize`):**
  - `DELETE /api/books/{id}` → `@PreAuthorize("hasRole('ADMIN')")`
  - `GET /api/books/admin-summary` → `@PreAuthorize("hasRole('ADMIN')")`
- **Custom 401 / 403 JSON responses:**
  - `JsonAuthenticationEntryPoint` (`401 Unauthorized`)
  - `JsonAccessDeniedHandler` (`403 Forbidden`)

## Run Tests

```powershell
mvn -o -f "Daily Task\Day 37\pom.xml" test
```
