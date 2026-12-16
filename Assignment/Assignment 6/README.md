# Assignment 6 — Student Record Management REST Service

## Architecture Overview
The service follows a clean layered Spring Boot architecture:
- **`controller/` (`StudentController`)**: Handles HTTP routing (`GET`, `POST`, `PUT`, `PATCH`, `DELETE` under `/api/students`), triggers `@Valid` Bean Validation, and exposes OpenAPI annotations.
- **`service/` (`StudentService`)**: Contains transactional business rules (duplicate email checks, partial updates, `ResourceNotFoundException`) and maps between JPA entities and DTOs.
- **`repository/` (`StudentRepository`)**: Spring Data JPA interface extending `JpaRepository<StudentEntity, Long>` with derived query methods.
- **`entity/` (`StudentEntity`)**: JPA entity mapped to the `students` table with uniqueness and nullability constraints.
- **`dto/`**: Separate request (`CreateStudentRequest`, `UpdateStudentRequest`, `PatchStudentRequest`) and response (`StudentResponse`, `ApiErrorResponse`) models with Jakarta Bean Validation and `@Schema` metadata.
- **`exception/` (`GlobalExceptionHandler`)**: Centralized `@RestControllerAdvice` translating validation errors (`400`), missing records (`404`), and duplicate emails (`409`) into structured JSON responses.
- **`config/` (`OpenApiConfig`)**: Configures OpenAPI 3 metadata and Swagger UI (`/swagger-ui.html`, `/v3/api-docs`).

## API Endpoints
| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/students` | List all students (optional `?department=`) | `200 OK` |
| `GET` | `/api/students/{id}` | Get student by ID | `200 OK` |
| `POST` | `/api/students` | Register a new student | `201 Created` |
| `PUT` | `/api/students/{id}` | Full replacement update | `200 OK` |
| `PATCH` | `/api/students/{id}` | Partial update (any subset of fields) | `200 OK` |
| `DELETE` | `/api/students/{id}` | Delete student record | `204 No Content` |

## Example Request & Response
**POST `/api/students`**
```json
{
  "name": "Aarav Sharma",
  "email": "aarav@college.edu",
  "department": "Computer Science",
  "semester": 5,
  "gpa": 8.75
}
```
**201 Created**
```json
{
  "id": 1,
  "name": "Aarav Sharma",
  "email": "aarav@college.edu",
  "department": "Computer Science",
  "semester": 5,
  "gpa": 8.75,
  "active": true
}
```
**400 Bad Request (Bean Validation)**
```json
{
  "timestamp": "2026-12-16T14:25:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields.",
  "path": "/api/students",
  "validationErrors": {
    "email": "Email must be a valid email address",
    "gpa": "GPA cannot exceed 10.0"
  }
}
```

## Run & Test Commands
```powershell
cd "Assignment\Assignment 6"
mvn -o test
mvn -o spring-boot:run
```
Swagger UI: `http://localhost:8086/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8086/v3/api-docs`
