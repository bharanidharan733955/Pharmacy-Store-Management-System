# Assignment 9 — Logging and Monitoring

A standalone Spring Boot 3.3.4 (Java 21 target) project demonstrating SLF4J + Logback structured logging, MDC correlation IDs, log sanitization (no passwords, tokens, or PII), appropriate log levels, and a production monitoring checklist.

## Requirements Checklist

| # | Requirement | Implemented In |
|---|-------------|----------------|
| 1 | Add SLF4J logging to a Spring Boot application | `Assignment9Application`, `CorrelationIdFilter`, `DemoController`, `OrderService`, `GlobalExceptionHandler` + `logback-spring.xml` |
| 2 | Choose appropriate log levels (startup, validation failure, service failure) | Table below |
| 3 | Include request / correlation identifier in diagnostic logs | `CorrelationIdFilter` (`X-Correlation-Id` + SLF4J `MDC` `corrId`) |
| 4 | Review logs & remove passwords, tokens, and unnecessary PII | Sanitization audit below |
| 5 | Basic production monitoring checklist (availability, latency, errors, resource use) | Checklist section below |
| — | Submission deliverables | Sample sanitized log extract (`logs/assignment9.log`) + Monitoring checklist in this README |

## Log Levels Chosen

| Event | Level | Why | Source |
|-------|-------|-----|--------|
| Application startup | `INFO` | Confirms the service started and which port it bound without flooding logs. | `Assignment9Application.java` |
| Successful request / order / login | `INFO` | Normal operational milestones useful for auditing and tracing. | `OrderService.java`, `DemoController.java`, `CorrelationIdFilter.java` |
| Validation failure (`400`) & failed login (`401`) | `WARN` | Expected client errors or suspicious attempts — not a server crash, but worth tracking. | `GlobalExceptionHandler.java`, `DemoController.java` |
| Service failure (`500`) | `ERROR` | Unexpected failure requiring investigation, logged with `correlationId` and stack trace. | `GlobalExceptionHandler.java` |

## Sample Sanitized Log Extract

Captured directly from `logs/assignment9.log` during `mvn -o -f "Assignment\Assignment 9\pom.xml" test`:

```text
2026-12-30T08:50:32.213+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=N/A | thread=main | logger=c.a.l.Assignment9Application | event=application_started app=assignment9-logging-monitoring port=8099
2026-12-30T08:50:36.133+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=req-order-003 | thread=main | logger=c.a.logging.service.OrderService | event=order_created orderId=ORD-CF718E27 sku=MED-101 quantity=2
2026-12-30T08:50:36.266+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=req-order-003 | thread=main | logger=c.a.l.filter.CorrelationIdFilter | event=http_request method=POST path=/api/orders status=201 durationMs=924
2026-12-30T08:50:36.722+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=req-health-001 | thread=main | logger=c.a.l.filter.CorrelationIdFilter | event=http_request method=GET path=/actuator/health status=200 durationMs=126
2026-12-30T08:50:36.790+05:30 | WARN  | app=assignment9-logging-monitoring | corrId=req-val-004 | thread=main | logger=c.a.l.e.GlobalExceptionHandler | event=validation_failed path=/api/orders fields=[sku: sku is required, customerEmail: customerEmail must be valid, quantity: quantity must be >= 1]
2026-12-30T08:50:36.852+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=req-val-004 | thread=main | logger=c.a.l.filter.CorrelationIdFilter | event=http_request method=POST path=/api/orders status=400 durationMs=95
2026-12-30T08:50:36.908+05:30 | ERROR | app=assignment9-logging-monitoring | corrId=req-err-005 | thread=main | logger=c.a.l.e.GlobalExceptionHandler | event=service_failure path=/api/orders corrId=req-err-005 reason=Downstream inventory service unavailable for SKU=FAIL-SKU
com.assignment9.logging.exception.ServiceFailureException: Downstream inventory service unavailable for SKU=FAIL-SKU
	at com.assignment9.logging.service.OrderService.createOrder(OrderService.java:19)
	at com.assignment9.logging.controller.DemoController.createOrder(DemoController.java:50)
	...
2026-12-30T08:50:36.926+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=req-err-005 | thread=main | logger=c.a.l.filter.CorrelationIdFilter | event=http_request method=POST path=/api/orders status=500 durationMs=33
2026-12-30T08:50:37.005+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=req-login-002 | thread=main | logger=c.a.l.controller.DemoController | event=auth_login_success username=testuser
2026-12-30T08:50:37.073+05:30 | INFO  | app=assignment9-logging-monitoring | corrId=req-login-002 | thread=main | logger=c.a.l.filter.CorrelationIdFilter | event=http_request method=POST path=/api/auth/login status=200 durationMs=111
```

## Log Sanitization Review (What Was Removed / Excluded)

- **Passwords:** `LoginRequest.password` is never passed to any logger (verified: `testpass123` does not appear in `logs/assignment9.log`).
- **Tokens / Headers:** `Authorization` headers and generated tokens (`redacted-jwt-demo-token`) are never logged.
- **Personal Information (PII):** `OrderRequest.customerEmail` (`private.user@example.com`, `buyer@example.com`) is omitted from `event=order_created` and `event=service_failure` logs.
- **Rejected Validation Values:** `GlobalExceptionHandler` logs only field names and constraint messages (`customerEmail: customerEmail must be valid`), never the raw rejected input.
- **MDC Cleanup:** `CorrelationIdFilter` removes `correlationId` from `MDC` in a `finally` block so pooled servlet threads never leak another request's ID.

## Production Monitoring Checklist

### 1. Availability
- [ ] Poll `GET /actuator/health` continuously (expect HTTP `200`, `"status": "UP"`).
- [ ] Alert if health checks fail for 2–3 consecutive probes or the process restarts unexpectedly.
- [ ] Verify dependent services (database, downstream APIs) appear in authorized health details (`show-details=when_authorized`).
- [ ] Track uptime / SLA percentage (e.g., target ≥ 99.9%).

### 2. Latency
- [ ] Monitor request duration (`durationMs` in logs and `http.server.requests` metric via `/actuator/metrics`).
- [ ] Track **p50, p95, and p99** response times (not just averages).
- [ ] Alert when p95 latency exceeds SLO threshold (e.g., > 500 ms for API reads, > 1 s for writes).
- [ ] Watch slow database queries and downstream call timeouts.

### 3. Errors
- [ ] Track HTTP `4xx` rate (spikes in `400`/`401`/`403` indicate client bugs, misconfiguration, or brute-force attempts).
- [ ] Alert on HTTP `5xx` error rate (e.g., > 1% over 5 minutes).
- [ ] Monitor `ERROR` log volume and group exceptions using `corrId` to trace the full request path.
- [ ] Ensure logs remain free of passwords, tokens, and PII in centralized log storage.

### 4. Resource Use
- [ ] **CPU:** Monitor process and host CPU utilization; alert above ~80% sustained.
- [ ] **Memory / JVM:** Track heap usage, GC pause time, and `OutOfMemoryError` risk (`jvm.memory.used`, `jvm.gc.pause`).
- [ ] **Database Connections:** Watch connection pool active/pending counts (HikariCP saturation).
- [ ] **Disk Space:** Verify rolling log retention (`maxFileSize=5MB`, `maxHistory=14`, `totalSizeCap=100MB`) prevents disk exhaustion.

## How to Run & Verify

```powershell
mvn -o -f "Assignment\Assignment 9\pom.xml" test
```

Latest test run: **`5` tests run, `0` failures, `0` errors, `0` skipped** (`BUILD SUCCESS`).
