# Day 31 — Books API Swagger UI & Exported `openapi.json`

## Features Added
1. **Swagger UI & OpenAPI 3 (`springdoc-openapi-starter-webmvc-ui:2.6.0`)**:
   - `OpenApiConfig` sets title, version, description, contact, license, and local server URL (`http://localhost:8090`).
   - Full `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`, `@Schema`, and `@ExampleObject` annotations on models, DTOs, `BookController`, and `AuthorController`.
   - Documents `200`, `201` (+ `Location`), `204`, `400 ProblemDetail` (field errors list), and `404 ProblemDetail`.
2. **Exported `openapi.json`**:
   - Generated automatically by `Day31OpenApiExportTest` into `Daily Task/Day 31/openapi.json`.

## Run & Export
```powershell
cd "Daily Task\Day 31"
mvn -o test
mvn -o spring-boot:run
```
- **Swagger UI:** `http://localhost:8090/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8090/v3/api-docs`

## Validate `openapi.json`
- **CLI (Redocly / Spectral):**
  ```powershell
  npx @redocly/cli lint openapi.json
  ```
- **Online:** Paste or import `openapi.json` into [Swagger Editor](https://editor.swagger.io/).
