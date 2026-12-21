# Assignment 7 — Spring Security and JWT

> **Note:** Test credentials only (`admin` / `admin123`, `student` / `student123`). Never commit real secrets or passwords.

---

## 1. Login-to-Protected-Request Flow Diagram

```mermaid
sequenceDiagram
    participant Client
    participant AuthController as AuthController (/api/auth/login)
    participant AuthMgr as AuthenticationManager (BCrypt)
    participant JwtProvider as JwtTokenProvider
    participant JwtFilter as JwtAuthenticationFilter
    participant SecurityCtx as SecurityContextHolder
    participant Api as Protected Endpoint (/api/admin/dashboard)

    Client->>AuthController: POST /api/auth/login {username, password}
    AuthController->>AuthMgr: Authenticate credentials
    AuthMgr-->>AuthController: Authenticated (username, ROLE_ADMIN)
    AuthController->>JwtProvider: Sign JWT (sub, role, iat, exp)
    JwtProvider-->>AuthController: Signed JWT string
    AuthController-->>Client: 200 OK {token, tokenType: "Bearer"}

    Client->>JwtFilter: GET /api/admin/dashboard (Authorization: Bearer <token>)
    JwtFilter->>JwtProvider: Verify signature & expiry
    JwtProvider-->>JwtFilter: Valid claims (username, role)
    JwtFilter->>SecurityCtx: Set UsernamePasswordAuthenticationToken
    SecurityCtx-->>Api: Check @PreAuthorize("hasRole('ADMIN')")
    Api-->>Client: 200 OK (or 401 if invalid/expired, 403 if wrong role)
```

### Flow Summary
1. Client sends credentials to the **public** login endpoint (`POST /api/auth/login`).
2. `AuthenticationManager` verifies the password against its **BCrypt** hash.
3. `JwtTokenProvider` builds and signs a stateless JWT containing `sub`, `role`, `iat`, and `exp`.
4. On subsequent requests, the client sends `Authorization: Bearer <token>`.
5. `JwtAuthenticationFilter` (`OncePerRequestFilter`) validates the signature and expiration, populates `SecurityContextHolder`, and Spring Security enforces role rules (`hasRole("ADMIN")` / `hasAnyRole("STUDENT", "ADMIN")`).

---

## 2. Configured Endpoints & Test Credentials

| Endpoint | Access Rule | Role(s) |
| :--- | :--- | :--- |
| `GET /api/public/info` | **Public** | Anyone |
| `POST /api/auth/login` | **Public** | Anyone |
| `GET /api/student/profile` | **Protected** | `STUDENT`, `ADMIN` |
| `GET /api/admin/dashboard` | **Protected** | `ADMIN` only |

| Test Username | Test Password | Role |
| :--- | :--- | :--- |
| `admin` | `admin123` | `ADMIN` |
| `student` | `student123` | `STUDENT` |

---

## 3. Token Expiry, Signature Validation, and Refresh-Token Risks

- **Token Expiry (`exp`):** Limits the damage window if a token is leaked or stolen. Short-lived access tokens (e.g., 15–60 minutes) ensure revoked/compromised sessions stop working quickly.
- **Signature Validation (HMAC-SHA256):** Every request recomputes and verifies the JWT signature using the server's secret key. If an attacker modifies `role: "STUDENT"` to `role: "ADMIN"` in the payload, the signature check fails immediately (`401 Unauthorized`).
- **Refresh-Token Risks:**
  - Refresh tokens live much longer than access tokens (days/weeks), making theft far more severe.
  - Storing them in `localStorage` exposes them to **XSS**; prefer `HttpOnly`, `Secure`, `SameSite=Strict` cookies.
  - Without **refresh-token rotation** and **reuse detection** (revoking the token family if a rotated token is replayed), an attacker can maintain silent persistent access.
  - Server-side **revocation/denylist** storage is needed to support true logout and forced session invalidation.

---

## 4. Security Configuration Review (Vulnerable Sample & Fixes)

### Vulnerable Sample Config
```java
@Bean
SecurityFilterChain badConfig(HttpSecurity http) throws Exception {
    return http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/admin/**").permitAll()
            .anyRequest().permitAll())
        .build();
}
// Hardcoded weak secret: "secret123"
// Plain-text NoOpPasswordEncoder
```

### 7 Weaknesses Found & Recommended Fixes
1. **Overly permissive authorization (`permitAll()` on `/api/admin/**` and `anyRequest()`):** Every endpoint is publicly accessible without authentication. *Fix:* Deny by default (`anyRequest().authenticated()`) and restrict `/api/admin/**` to `hasRole("ADMIN")`.
2. **Missing stateless session policy:** Defaults to server-side HTTP sessions instead of `SessionCreationPolicy.STATELESS` for JWT APIs. *Fix:* Set `.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`.
3. **Missing JWT filter & signature/expiry validation:** No `OncePerRequestFilter` validates `Authorization: Bearer <token>`. *Fix:* Add `JwtAuthenticationFilter` before `UsernamePasswordAuthenticationFilter`.
4. **Weak / hardcoded signing secret (`"secret123"`):** Trivial to brute-force and forge `ADMIN` tokens. *Fix:* Load a ≥ 256-bit random secret from an environment variable or secrets manager.
5. **Plain-text password storage (`NoOpPasswordEncoder`):** Exposes all passwords if the DB leaks. *Fix:* Use `BCryptPasswordEncoder` (or Argon2).
6. **Missing custom `401`/`403` handlers & CORS policy:** Clients may receive inconsistent HTML error pages or unrestricted cross-origin access. *Fix:* Configure `authenticationEntryPoint`, `accessDeniedHandler`, and explicit allowed CORS origins.
7. **Missing rate limiting, audit logging & token revocation:** No brute-force protection on `/api/auth/login` and no way to revoke leaked JWTs before `exp`. *Fix:* Add login rate limiting, security audit logs, and refresh-token rotation with revocation.

---

## 5. Security Review Checklist
- [x] At least one public endpoint and two+ protected endpoints configured
- [x] Role-based authorization enforced for `ADMIN` and `STUDENT`
- [x] Passwords hashed with `BCryptPasswordEncoder`
- [x] `SessionCreationPolicy.STATELESS` enabled
- [x] Signature and `exp` validated on every request (`401` on tampered/expired tokens)
- [x] Wrong role returns `403 Forbidden`
- [x] Secret externalized via `${JWT_SECRET:...}` environment variable
- [x] Integration tests (`JwtSecurityIntegrationTest`) passing

## Run & Test
```powershell
cd "Assignment\Assignment 7"
mvn -o test
mvn -o spring-boot:run
```
