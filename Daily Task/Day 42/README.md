# Day 42 — MockMvc Tests (200/201/400/401/403/404) & Testcontainers MySQL

## 1. Run MockMvc Tests Offline
```powershell
mvn -o -f "Daily Task\Day 42\pom.xml" test
```
Runs `BookApiMockMvcTest` verifying all 6 HTTP status codes: `200`, `201`, `400`, `401`, `403`, and `404`.

## 2. Run `@SpringBootTest` with Testcontainers MySQL
Requires **Docker Desktop running** and initial download of `org.testcontainers:mysql` + `org.testcontainers:junit-jupiter`:
```powershell
mvn -Ptestcontainers -f "Daily Task\Day 42\pom.xml" test -Dtest=BookMySqlTestcontainersIT
```
`BookMySqlTestcontainersIT` is excluded from the default offline Maven profile because only `testcontainers-bom` is pre-cached locally.
