# School API

A Spring Boot REST API for managing a school environment. The application models departments, employees, students, courses, authors, books, users, and passports. It is also used to demonstrate database migrations, Hibernate caching, and transaction management with PostgreSQL.

## Overview

This project is the continuation of the original `school-api` application. It uses Liquibase to manage database schema changes and Hibernate/JPA to map the application entities to the database.

The practical assignment focuses on four areas:

- **Database migrations:** versioned YAML changelogs, constraints, seed data, checksums, and rollback.
- **Hibernate caching:** second-level entity and collection caching, query caching, cache statistics, and cache eviction.
- **Transaction propagation:** `REQUIRED`, `REQUIRES_NEW`, and `MANDATORY` in employee transfer, audit logging, and course enrollment workflows.
- **Transaction isolation:** concurrent request demonstrations of non-repeatable reads, lost updates, and write skew.

## Technology stack

- Java
- Spring Boot
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL
- Liquibase
- JCache
- Ehcache
- Gradle

## Domain model

The application contains the following main domain entities:

| Entity | Description |
|---|---|
| `User` | Application user information |
| `Passport` | Passport information associated with a user |
| `Department` | A department in the organization |
| `Employee` | An employee assigned to a department |
| `Student` | A student enrolled in courses |
| `Course` | A course that students can enroll in |
| `Author` | A book author |
| `Book` | A book in the catalogue |
| `AuthorBook` | Association between authors and books |

The Liquibase changesets also introduce course capacity and audit-log data for the transaction demonstrations.

## Database and configuration

PostgreSQL is used as the relational database. The default local datasource configuration in `src/main/resources/application.yaml` is:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/school_db
    username: postgres
    password: 1111
```

Update these values to match your local PostgreSQL setup. Do not use real production credentials in a committed configuration file.

Liquibase is configured with:

```yaml
spring:
  liquibase:
    enabled: true
    change-log: classpath:db/changelog/db.changelog-master.yaml
    contexts: dev
```

Hibernate uses schema validation rather than creating or updating tables:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
```

Liquibase is responsible for schema changes. Hibernate validates that the entity mappings match the database schema when the application starts.

## Database migrations

Changelogs are stored under `src/main/resources/db/changelog/`.

```text
db/changelog/
├── db.changelog-master.yaml
└── changes/
    ├── 001-create-users-passports.yaml
    ├── 002-create-departments-employees.yaml
    ├── 003-create-students-courses.yaml
    ├── 004-create-authors-books.yaml
    ├── 005-tag-v1.0.yaml
    ├── 006-add-course-capacity.yaml
    ├── 007-create-audit-logs.yaml
    └── 100-seed-data.yaml
```

The master changelog includes the changesets in execution order. The seed-data changelog uses the `dev` context.

### Liquibase operations

Run Liquibase commands from the project root using the Gradle Liquibase tasks configured in the project:

```bash
./gradlew tasks
./gradlew update
./gradlew status
```

To roll back to the `v1.0` tag, use the rollback task exposed by the configured Gradle Liquibase plugin, or the Liquibase CLI:

```bash
liquibase rollback v1.0
liquibase update
```

The exact Gradle rollback task and its arguments depend on the plugin configuration in `build.gradle`.

**Migration rule:** never edit a changeset that has already been applied to a database. Add a new changeset for each subsequent schema change. Liquibase stores changeset checksums in `DATABASECHANGELOG` and uses them to detect modifications.

`DATABASECHANGELOGLOCK` prevents multiple application instances from applying migrations simultaneously. Liquibase acquires the lock before running changesets and releases it when migration execution finishes.

## Hibernate second-level cache

The assignment configures Hibernate's second-level cache through JCache and Ehcache.

The intended cache regions and strategies are:

| Entity / collection | Strategy | Cache region |
|---|---|---|
| `Department` | `READ_WRITE` | `departments` |
| `Course` | `READ_WRITE` | `courses` |
| `Author` | `READ_WRITE` | `authors` |
| `Book` | `NONSTRICT_READ_WRITE` | `books` |
| `AuthorBook` | `READ_WRITE` | `author-books` |
| `Author.authorBooks` | `READ_WRITE` | `author-authorBooks` |
| `Book.authorBooks` | `READ_WRITE` | `book-authorBooks` |

`User`, `Passport`, `Employee`, `Student`, and `AuditLog` are excluded from second-level caching. Employee salary values are updated during the concurrency exercises, so caching employees would make those demonstrations less appropriate.

The Ehcache configuration is located at `src/main/resources/ehcache.xml`. It should define the entity and collection regions, as well as Hibernate's `default-update-timestamps-region` and `default-query-results-region`.

### Cache API

The assignment defines these cache-management endpoints under the application's `/api` context:

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/cache/stats` | Read Hibernate cache statistics |
| `DELETE` | `/api/cache` | Evict all second-level cache entries |
| `DELETE` | `/api/cache/{region}` | Evict a selected entity cache region |
| `DELETE` | `/api/cache/stats` | Clear Hibernate statistics |

Cache behavior is demonstrated by comparing repeated entity lookups, query-cache results, and the effect of updates and bulk JPQL operations.

## Transaction propagation

The transaction examples use separate Spring service beans so that Spring's transactional proxy can apply the configured propagation behavior.

### `REQUIRED` — employee transfer

`POST /api/employees/{id}/transfer`

The employee's department change and salary increase participate in one transaction. If the resulting salary exceeds the configured limit of `10,000`, the operation fails and both changes are rolled back.

Example request body:

```json
{
  "departmentId": 2,
  "raisePercent": 15
}
```

### `REQUIRES_NEW` — audit logging

The audit operation runs in an independent transaction. A `SUCCESS` or `FAILED` audit record can therefore be committed independently of the employee transfer transaction. In particular, a failed transfer can roll back while its `FAILED` audit record remains stored.

### `MANDATORY` — course seat reservation

Course seat reservation requires an existing transaction and is intended to be called from the student enrollment workflow. A direct call without an active transaction is rejected. The demo endpoint is:

```text
POST /api/tx-demo/reserve-seat/{courseId}
```

The expected API response for this invalid transactional call is HTTP `409 Conflict`.

### Transaction concepts demonstrated

- `REQUIRED` joins an existing transaction or creates one when needed.
- `REQUIRES_NEW` suspends the current transaction and starts an independent transaction.
- `MANDATORY` requires a transaction to already exist.
- Transactional methods with different propagation requirements should be placed in separate Spring beans. Self-invocation bypasses the Spring proxy and does not apply the called method's transactional advice.

## Transaction isolation and concurrency

The isolation demonstrations use concurrent requests with a configurable delay. The delay allows another request to modify data while the first transaction is still active.

| Scenario | Endpoint | Isolation levels | Behavior demonstrated |
|---|---|---|---|
| Non-repeatable read | `GET /api/isolation/departments/{id}/salary-report?isolation=...&delayMs=8000` | `READ_COMMITTED` vs `REPEATABLE_READ` | Re-reading the department's average salary within one transaction |
| Lost update | `POST /api/isolation/employees/{id}/raise?amount=100&isolation=...&delayMs=8000` | `READ_COMMITTED` vs `REPEATABLE_READ` | Concurrent read-modify-write operations on an employee salary |
| Write skew | `POST /api/isolation/courses/{courseId}/enroll/{studentId}?isolation=...&delayMs=8000` | `REPEATABLE_READ` vs `SERIALIZABLE` | Concurrent course enrollments exceeding the course capacity |

For the non-repeatable-read demonstration, the service reads an aggregate salary value twice rather than re-reading a managed entity. This avoids the JPA first-level cache hiding the database isolation behavior.

### Concurrent test script

The assignment's concurrency script is:

```text
scripts/isolation-demo.sh
```

Run it from the project root:

```bash
bash scripts/isolation-demo.sh
```

The script should run both concurrent requests for each scenario and compare the weaker and stronger isolation levels. Requests must overlap in time; sending them sequentially does not demonstrate a concurrency anomaly.

## Running the application

1. Install the Java version required by the project's Gradle configuration.
2. Install and start PostgreSQL.
3. Create the database configured in `application.yaml` (default: `school_db`).
4. Update the datasource credentials in the local configuration.
5. From the project root, run the application using the Gradle wrapper:

```bash
./gradlew bootRun
```

If the repository does not include the Gradle wrapper, use the Gradle version configured for the project:

```bash
gradle bootRun
```

The application is configured to use port `8080`. The existing `application.yaml` sets the servlet context path to `/api`, so application endpoints are served beneath that context path.

## API testing

Use Postman or another HTTP client to test the REST endpoints. Keep requests organized into these collections/folders:

- Existing CRUD endpoints
- `Cache`
- `Transactions`
- `Isolation`

For the concurrency scenarios, use `scripts/isolation-demo.sh` or a concurrent JUnit test with `ExecutorService` and `CountDownLatch`. Two requests sent one after another are not sufficient.

## Key technical notes

- `ddl-auto: update` and `ddl-auto: create` should not be used. Liquibase owns schema evolution.
- Applied Liquibase changesets should remain immutable.
- The first-level cache belongs to a single persistence context; the second-level cache is shared across persistence contexts.
- Query-cache entries store query results/identifiers and work best when the associated entity data can be resolved from the second-level cache.
- PostgreSQL maps `READ_UNCOMMITTED` to `READ_COMMITTED`; dirty reads are not supported.
- PostgreSQL `REPEATABLE_READ` uses snapshot isolation. It prevents non-repeatable reads and phantom reads, but write-skew-style serialization anomalies can still occur.
- Optimistic locking with `@Version` and pessimistic locking with `PESSIMISTIC_WRITE` are alternative ways to protect concurrent updates without changing the transaction isolation level.

## Assignment scope

This repository is the continuation of the original `school-api` project and is intended to be submitted through the `feature/liquibase-cache-tx` branch as a Pull Request.
