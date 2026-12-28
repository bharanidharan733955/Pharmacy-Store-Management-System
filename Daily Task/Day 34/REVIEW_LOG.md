# Day 34 — Copilot CRUD Generation, REST + Validation Checklist Review & Fixes

> **Note:** Filed as **Day 34** (following Day 33; `Day 4` already exists).

## One-Shot Generation Prompt Used
> *"Generate a complete Spring Boot CRUD module for managing Library Members (`id`, `name`, `email`, `membershipType`, `age`, `active`) with entity, repository, service, and controller."*

---

## REST + Validation Review Checklist & 7 Issues Fixed

| # | Checklist Item | Issue Found in Raw Generated Code | Fix Applied in This Module |
| :--- | :--- | :--- | :--- |
| 1 | **Input Validation (`@Valid`)** | Controller accepted raw objects with no `@Valid`; DTO/entity had no `@NotBlank`, `@Email`, `@Pattern`, or `@Min`/`@Max`. | Created `MemberRequest` record with `@NotBlank`, `@Size`, `@Email`, `@Pattern(regexp = "STUDENT\|FACULTY\|PUBLIC")`, `@Min(5)`, `@Max(120)` and added `@Valid` on `POST`/`PUT`. |
| 2 | **DTO Separation** | Controller returned `MemberEntity` directly in request/response bodies. | Introduced separate `MemberRequest` and `MemberResponse` DTOs; entities stay internal to `service/` and `repository/`. |
| 3 | **Proper HTTP Status Codes** | `POST` returned `200 OK` without a `Location` header; `DELETE` returned `200 OK` with `"Deleted successfully"`. | `POST /api/members` returns **`201 Created` + `Location` header**; `DELETE /api/members/{id}` returns **`204 No Content`**. |
| 4 | **RESTful Resource URLs** | Used RPC-style endpoints (`GET /api/members/getAll`, `GET /api/members/delete/{id}`). | Replaced with resource-oriented endpoints: `GET /api/members`, `GET /api/members/{id}`, `POST /api/members`, `PUT /api/members/{id}`, `DELETE /api/members/{id}`. |
| 5 | **Constructor Dependency Injection** | Used field `@Autowired private MemberRepository repo;` and `@Autowired private MemberService service;`. | Replaced with `private final` fields and **Constructor DI** in both `MemberController` and `MemberService`. |
| 6 | **Centralized Error Handling (`@RestControllerAdvice`)** | Missing IDs threw raw `RuntimeException("Not found")` (`500 Internal Server Error`); validation failures returned default Spring error maps. | Added `MemberNotFoundException`, `DuplicateEmailException`, and `GlobalExceptionHandler` returning RFC 7807 **`ProblemDetail`** (`400` with `errors` list, `404`, `409`). |
| 7 | **Transactions & Business Integrity** | No `@Transactional` boundaries and no duplicate-email guard before `save()`/`update()`. | Added `@Transactional` / `@Transactional(readOnly = true)` in `MemberService` and checked `existsByEmailIgnoreCase` / `existsByEmailIgnoreCaseAndIdNot`. |

## Run & Verify
```powershell
cd "Daily Task\Day 34"
mvn -o test
```
