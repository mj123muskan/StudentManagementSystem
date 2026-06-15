# Student Management System

A Spring Boot + JPA service for managing students, subjects, and their assignments.

## Tech stack

- Java 17, Spring Boot 3.3.x (Spring Web, Spring Data JPA, Bean Validation)
- Database: PostgreSQL (prod profile) / H2 in-memory (default, runs out of the box)
- Tests: JUnit 5 + Mockito + Spring MockMvc

## Architecture (layered)

```
controller  ->  service (interface + impl)  ->  repository (Spring Data JPA)  ->  entity
   DTOs in/out          business rules              data access            student / subject
```

- **Controller layer** — `StudentController`, `SubjectController`: REST endpoints, request validation.
- **Business layer** — `StudentService`/`SubjectService` + impls: business rules and transactions.
- **Data layer** — `StudentRepository`, `SubjectRepository`, JPA entities `Student`, `Subject`.

The many-to-many relationship between students and subjects is stored in the
`student_subject` cross-reference (xref) table.

## Run

Default (H2, no setup needed):

```bash
mvn spring-boot:run
```

Against PostgreSQL:

```bash
# create a database named student_management, then:
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
# credentials overridable via DB_URL / DB_USERNAME / DB_PASSWORD env vars
```

## Run tests

```bash
mvn test
```

## APIs

| Method | Path                                         | Description                                          |
|--------|----------------------------------------------|------------------------------------------------------|
| POST   | `/api/students`                              | Add a new student                                    |
| PUT    | `/api/students/{studentId}`                  | Update a student                                      |
| POST   | `/api/students/{studentId}/subjects/{subjectId}` | Assign a subject to a student (writes xref)      |
| GET    | `/api/students`                              | List students with their subjects                    |
| POST   | `/api/subjects`                              | Add a new subject                                    |
| DELETE | `/api/subjects/{subjectId}`                  | Delete a subject (blocked if assigned to a student)  |

### Example requests

```bash
# Add a student
curl -X POST localhost:8080/api/students \
  -H 'Content-Type: application/json' \
  -d '{"name":"Alice","email":"alice@example.com","age":20}'

# Add a subject
curl -X POST localhost:8080/api/subjects \
  -H 'Content-Type: application/json' \
  -d '{"name":"Math","code":"MATH101"}'

# Assign subject 1 to student 1
curl -X POST localhost:8080/api/students/1/subjects/1

# List students with subjects
curl localhost:8080/api/students

# Delete a subject (409 if assigned to any student)
curl -X DELETE localhost:8080/api/subjects/1
```

## Behavior notes

- Duplicate student email / subject name → `409 Conflict`.
- Unknown student/subject id → `404 Not Found`.
- Invalid request body (blank name, bad email, negative age) → `400 Bad Request`.
- Deleting a subject assigned to any student → `409 Conflict` (deletion blocked).
