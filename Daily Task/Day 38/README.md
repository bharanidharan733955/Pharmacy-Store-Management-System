# Day 38 — JWT Login, Refresh & Logout

Standalone Spring Boot 3.3.4 project implementing stateless JWT authentication with:
- **`POST /auth/login`**: Issues a **5-minute access token** (`300s`) and a **24-hour refresh token**.
- **`POST /auth/refresh`**: Validates an active refresh token and issues a new 5-minute access token.
- **`POST /auth/logout`**: Revokes the refresh token so it can no longer be used.
- **`JwtAuthenticationFilter`**: Parses `Authorization: Bearer <token>`, validates signature & expiry, verifies `type=access`, and clears security context on invalid/expired/tampered tokens (`401 Unauthorized`).

## Run Tests

```powershell
mvn -o -f "Daily Task\Day 38\pom.xml" test
```
Test credentials (demo only): `user` / `user123` (`USER`), `admin` / `admin123` (`ADMIN`).
