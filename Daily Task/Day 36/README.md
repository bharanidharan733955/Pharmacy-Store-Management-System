# Day 36 — Swagger Demo, Q&A & Retrospective

## 1. 5-Minute Swagger Demo Script

**Start backend:**
```powershell
cd "Project\backend"
mvn -o spring-boot:run
```
**Open Swagger UI:** `http://localhost:8080/swagger-ui.html`  
**Health Check:** `http://localhost:8080/actuator/health`

| Time | Step | Endpoint / Action | What to Point Out |
|------|------|-------------------|-------------------|
| `0:00–0:45` | Architecture intro | Top-level Swagger tags | Clean layered Spring Boot API (`Controller → Service → Repository → PostgreSQL`), DTO separation, OpenAPI 3 docs. |
| `0:45–1:45` | Authenticate | `POST /api/auth/login` | Enter test credentials → copy JWT → click **Authorize** → paste `Bearer <token>`. Mention stateless JWT + RBAC (`ADMIN`, `PHARMACIST`, `CASHIER`). |
| `1:45–2:45` | Core CRUD | `GET /api/medicines` & `POST /api/medicines` | Show Bean Validation (`@Valid`), `201 Created`, and structured error format (`ErrorResponse` with `correlationId`). |
| `2:45–3:45` | Business logic | `GET /api/batches` & `POST /api/invoices` | Highlight FEFO batch allocation, prescription enforcement, GST calculation, and `@Transactional` rollback safety. |
| `3:45–4:30` | Monitoring & reports | `GET /api/dashboard/reports` & `GET /actuator/health` | Batch-wise COGS / Gross Profit analytics and Actuator health status (`UP`). |
| `4:30–5:00` | Wrap-up | Structured logs (`logs/pharmacy-backend.log`) | Show one log line with `corrId`, latency (`durationMs`), and zero passwords/PII. |

---

## 2. Two Practice Q&A Questions

**Q1. Why do you use DTOs instead of returning JPA entities directly from controllers?**  
Returning entities leaks internal database structure, risks accidental exposure of sensitive fields (like password hashes), and can cause lazy-loading serialization errors. DTOs define a strict API contract, allow Bean Validation (`@Valid`), and let the database schema evolve independently from REST clients.

**Q2. How do you trace a single failing request in production without logging sensitive data?**  
`CorrelationIdFilter` generates or propagates an `X-Correlation-Id` header on every request, stores it in SLF4J `MDC` (`corrId`), and returns it in the `ErrorResponse`. In logs, we record only operational fields (`method`, `path`, `status`, `durationMs`, error type/field names) and exclude passwords, JWT tokens, `Authorization` headers, and customer emails/PII.

---

## 3. Retrospective

### What Went Well
- Clean layered architecture with constructor dependency injection, DTO separation, and centralized `@ControllerAdvice` error handling.
- End-to-end security with stateless JWT authentication and role-based access control (`ADMIN`, `PHARMACIST`, `CASHIER`).
- Strong engineering hygiene: Swagger/OpenAPI docs, parameterized/Mockito/MockMvc tests, JaCoCo coverage (Assignment 8), structured Logback logging with MDC correlation IDs, and Actuator health/metrics endpoints.
- Accurate batch-wise Gross Profit & COGS tracking with `@Transactional` safety for stock and refund flows.

### What to Improve
- Remove hardcoded fallback DB password and JWT secret from `application.properties` and require environment variables in production.
- Add JaCoCo and automated static analysis (Checkstyle/SpotBugs) directly into `Project/backend/pom.xml` CI builds.
- Align the local Maven runtime JDK with the project target (JDK 21 LTS) to eliminate JDK 27 bytecode warnings in Mockito/JaCoCo.
- Expand integration test coverage for edge cases (concurrent FEFO checkout, role-denied `403` endpoints, and duplicate-email/refund paths).
