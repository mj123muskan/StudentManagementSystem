# Student Management System

A Spring Boot + JPA service for managing students, subjects, and their assignments.

## Tech stack

- Java 21, Spring Boot 3.3.x (Spring Web, Spring Data JPA, Bean Validation)
- Database: **PostgreSQL by default**; an in-memory **H2** quick-start profile is also provided
- Schema migrations: **Flyway** (`db/migration`); Hibernate is `validate`-only
- API docs: **OpenAPI / Swagger UI** (springdoc) at `/swagger-ui.html`
- Tests: JUnit 5 + Mockito + Spring MockMvc, plus a `@DataJpaTest` integration test
  (all run on H2 — no database setup needed)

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

### Default — PostgreSQL

The default configuration (`application.properties`) connects to PostgreSQL, so a
running Postgres instance is required. Create the database first:

```bash
createdb student_management        # or: psql -c "CREATE DATABASE student_management;"
mvn spring-boot:run
```

Connection defaults to `jdbc:postgresql://localhost:5432/student_management`
(user `postgres`, password `postgres`). Override without editing files via env vars:

```bash
DB_URL=jdbc:postgresql://localhost:5432/student_management \
DB_USERNAME=postgres DB_PASSWORD=secret \
mvn spring-boot:run
```

**Flyway** runs the migrations in `src/main/resources/db/migration` on startup to
create the `student`, `subject`, and `student_subject` tables. Hibernate is set to
`ddl-auto=validate`, so it only checks the entity mappings against that schema.

### Quick start — H2 (no database to install)

To run without setting up Postgres, activate the `h2` profile (in-memory database):

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
# H2 web console: http://localhost:8080/h2-console (JDBC URL jdbc:h2:mem:student_management)
```

## Run tests

The test suite uses H2, so it needs no running database:

```bash
mvn test
```

## API documentation (Swagger)

With the app running, interactive docs are available at:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI spec: <http://localhost:8080/v3/api-docs>

## APIs

| Method | Path                                             | Description                                          |
|--------|--------------------------------------------------|------------------------------------------------------|
| POST   | `/api/students`                                  | Add a new student                                    |
| PUT    | `/api/students/{studentId}`                      | Update a student                                     |
| GET    | `/api/students/{studentId}`                      | Get a single student with their subjects             |
| GET    | `/api/students`                                  | List students with subjects (**paginated**)          |
| POST   | `/api/students/{studentId}/subjects/{subjectId}` | Assign a subject to a student (writes xref)          |
| DELETE | `/api/students/{studentId}/subjects/{subjectId}` | Unassign a subject from a student (removes xref)     |
| POST   | `/api/subjects`                                  | Add a new subject                                    |
| DELETE | `/api/subjects/{subjectId}`                      | Delete a subject (blocked if assigned to a student)  |

The list endpoint is paginated via standard `?page=&size=&sort=` params, e.g.
`GET /api/students?page=0&size=20&sort=id`. It returns a page object with `content`
and `page` metadata (`size`, `number`, `totalElements`, `totalPages`). To keep
DB-level pagination correct, the subjects collection is loaded lazily and batched
(`@BatchSize`) rather than join-fetched.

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

# Get a single student with subjects
curl localhost:8080/api/students/1

# List students with subjects (paginated)
curl "localhost:8080/api/students?page=0&size=20&sort=id"

# Unassign subject 1 from student 1
curl -X DELETE localhost:8080/api/students/1/subjects/1

# Delete a subject (409 if assigned to any student)
curl -X DELETE localhost:8080/api/subjects/1
```

## Behavior notes

- Duplicate student email / subject name/code → `409 Conflict` (with a
  `DataIntegrityViolationException` backstop in case of a concurrent insert race).
- Unknown student/subject id → `404 Not Found`.
- Invalid request body (blank name/code, bad email, negative age) → `400 Bad Request`.
- Deleting a subject assigned to any student → `409 Conflict` (deletion blocked).
