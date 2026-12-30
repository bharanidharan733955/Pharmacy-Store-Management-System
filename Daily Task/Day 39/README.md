# Day 39 — Security Configuration Flaw Hunt

Review of **3 realistic AI-generated Spring Security configurations**, identifying security flaws (with severity & impact) and providing hardened fixes.

> **Note:** If your trainer gives specific snippets later, paste them into chat and I can audit those exact files too.

---

## Config 1 — Over-Permissive API & Disabled Protections

### Flawed AI-Generated Code
```java
@Bean
SecurityFilterChain chain(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(req -> {
            CorsConfiguration c = new CorsConfiguration();
            c.setAllowedOrigins(List.of("*"));
            c.setAllowCredentials(true);
            c.setAllowedMethods(List.of("*"));
            return c;
        }))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/admin/**").authenticated()
            .anyRequest().permitAll()
        );
    return http.build();
}
```

### Flaws Found
| # | Severity | Flaw | Risk |
|---|----------|------|------|
| 1 | **Critical** | `anyRequest().permitAll()` | Every unmapped endpoint is publicly exposed by default (fails open). |
| 2 | **Critical** | `/api/admin/**` uses `.authenticated()` instead of `.hasRole("ADMIN")` | Any logged-in `USER` can access admin endpoints (Broken Access Control / privilege escalation). |
| 3 | **High** | `allowedOrigins("*")` combined with `allowCredentials(true)` | Invalid/insecure CORS setup; allows untrusted origins to make credentialed requests if echoed dynamically. |
| 4 | **Medium** | No `SessionCreationPolicy.STATELESS` (if JWT API) and no custom `401`/`403` JSON handlers | Unnecessary server sessions or leaky default HTML error pages. |

### Fixed Version
```java
@Bean
SecurityFilterChain chain(HttpSecurity http,
                          AuthenticationEntryPoint entryPoint,
                          AccessDeniedHandler deniedHandler) throws Exception {
    http.csrf(csrf -> csrf.disable()) // safe ONLY for stateless Bearer-JWT APIs
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .cors(cors -> cors.configurationSource(req -> {
            CorsConfiguration c = new CorsConfiguration();
            c.setAllowedOrigins(List.of("https://app.example.com"));
            c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
            c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
            c.setAllowCredentials(true);
            return c;
        }))
        .exceptionHandling(ex -> ex
            .authenticationEntryPoint(entryPoint)
            .accessDeniedHandler(deniedHandler))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/auth/login", "/actuator/health").permitAll()
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated() // fail closed
        );
    return http.build();
}
```

---

## Config 2 — Weak Passwords & Hardcoded Secrets

### Flawed AI-Generated Code
```java
@Bean
PasswordEncoder passwordEncoder() {
    return NoOpPasswordEncoder.getInstance();
}

@Value("my-secret-123")
private String jwtSecret;

@Bean
UserDetailsService users() {
    return new InMemoryUserDetailsManager(
        User.withUsername("admin").password("admin").roles("ADMIN").build()
    );
}
```

### Flaws Found
| # | Severity | Flaw | Risk |
|---|----------|------|------|
| 1 | **Critical** | `NoOpPasswordEncoder` | Passwords are stored and compared in plaintext; DB leak exposes every password. |
| 2 | **Critical** | Hardcoded weak JWT secret `"my-secret-123"` | Secret is in Git history and too short (< 256 bits) — anyone can forge `ADMIN` tokens. |
| 3 | **High** | Default weak credentials `admin` / `admin` in `InMemoryUserDetailsManager` | Trivial brute-force/credential stuffing takeover. |
| 4 | **Medium** | No DB-backed `UserDetailsService` or account lock/active flag | Cannot revoke, rotate, or deactivate users cleanly. |

### Fixed Version
```java
@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
}

// Read secret from environment variable only (fail fast if missing or < 32 bytes)
@Value("${JWT_SECRET}")
private String jwtSecret;
```
Load users from the database via a custom `UserDetailsService` with BCrypt hashes and an `active`/`enabled` flag.

---

## Config 3 — Broken JWT & Actuator Exposure

### Flawed AI-Generated Code
```java
// In JwtFilter:
String token = header.substring(7);
Claims claims = Jwts.parser()
    .build()
    .parseSignedClaims(token) // missing verifyWith(key)
    .getPayload();
String role = request.getParameter("role"); // trusted from query param!
log.info("Authenticated token={} user={}", token, claims.getSubject());
```
```properties
management.endpoints.web.exposure.include=*
management.endpoint.health.show-details=always
```

### Flaws Found
| # | Severity | Flaw | Risk |
|---|----------|------|------|
| 1 | **Critical** | Missing signature verification (`verifyWith(key)`) | Forged or tampered JWTs are accepted. |
| 2 | **Critical** | Trusting `role` from query parameter instead of verified JWT claim | Any user can append `?role=ADMIN` to escalate privileges. |
| 3 | **High** | Logging raw JWT `token` | Anyone with log read access can hijack active user sessions. |
| 4 | **High** | Exposing all Actuator endpoints (`*`) and `show-details=always` | Leaks `/actuator/env`, heap dumps, beans, and internal config/secrets. |
| 5 | **Medium** | No `type=access` check or `SecurityContextHolder.clearContext()` on failure | Refresh tokens could be replayed as access tokens. |

### Fixed Version
```java
String token = header.substring(7);
try {
    Claims claims = Jwts.parser().verifyWith(secretKey).build()
        .parseSignedClaims(token).getPayload();
    if ("access".equals(claims.get("type", String.class))) {
        String username = claims.getSubject();
        String role = claims.get("role", String.class); // from verified token ONLY
        var auth = new UsernamePasswordAuthenticationToken(
            username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
        log.info("event=jwt_authenticated username={}", username); // no token!
    }
} catch (JwtException | IllegalArgumentException ex) {
    SecurityContextHolder.clearContext();
}
```
```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when_authorized
```
And restrict `/actuator/metrics/**` to `hasRole("ADMIN")`.
