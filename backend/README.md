# MemConnect Backend

REST API for MemConnect, built with Spring Boot. All endpoints are under `/api/v1`.

## Tech stack

- Java 21, Spring Boot 3.5, Maven
- PostgreSQL 16 with pgvector (chatbot embeddings)
- Flyway for the database schema
- Spring Security (JWT is added by the Auth module)
- springdoc OpenAPI (Swagger UI)
- JUnit 5, MockMvc, H2 for tests

## Run locally

```bash
# 1. Start the database (from the repository root)
docker compose -f infra/docker-compose.yml up db

# 2. Start the API
cd backend
mvn spring-boot:run
```

| What | URL |
| --- | --- |
| Health check | http://localhost:8080/api/v1/health |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

### Configuration

Settings come from environment variables, with defaults that match `infra/docker-compose.yml`. See `.env.example` in the repository root.

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/memconnect` | Database connection |
| `DB_USER` / `DB_PASSWORD` | `memconnect` | Database login |
| `PORT` | `8080` | API port |
| `CORS_ORIGINS` | `http://localhost:5173` | Frontend origins allowed to call the API |
| `JWT_SECRET` | – | Signing key for login tokens (Auth module) |
| `LLM_API_KEY` | – | Chatbot LLM key (Chatbot module) |

## Tests

```bash
mvn test
```

Tests use an in-memory H2 database (profile `test`), so no PostgreSQL or Docker is needed. Flyway is turned off in tests because H2 doesn't support pgvector; Hibernate builds the tables from the entities instead.

## Project structure

The code is organised by feature. Each module has the usual layers inside it.

```
src/main/java/at/jku/memconnect/
├── config/          Security, CORS, Swagger, JPA auditing
├── common/          BaseEntity, exceptions, global error handler, health endpoint
├── category/        Shared categories (knowledge, resource, forum, fundraising)
├── article/         Knowledge Base
├── resource/        Resource Directory
├── emergency/       Emergency contacts
├── auth/            Registration, login, roles, password reset
├── forum/           Discussions and replies
├── profile/         User profiles, volunteering preferences
├── connection/      Relationship map
├── notification/    In-app notifications
├── membuddy/        MemBuddy live chat support
├── chatbot/         AI chatbot (RAG)
├── fundraising/     Fundraising campaigns and approvals
├── event/           Events and volunteers accepting them
├── volunteer/       Support requests, tasks, verified hours
└── gamification/    Points, badges, goals

Inside each module:
    controller/   REST controllers
    dto/          request and response records
    model/        JPA entities
    repository/   Spring Data repositories
    service/      business logic
```

## Database and Flyway

The schema is defined by SQL files in `src/main/resources/db/migration/`. On startup, Flyway runs every file that hasn't run yet, in version order, and records it in the `flyway_schema_history` table. Hibernate then checks that the entities match the tables (`ddl-auto: validate`).

| Migration | Contents |
| --- | --- |
| `V1__init.sql` | pgvector, `app_user`, `category`, `article`, `article_chunk`, `resource` |
| `V2__audit_columns.sql` | `created_at` / `updated_at` for `app_user` and `resource` |
| `V3__module_tables.sql` | Changes to V1 tables (user roles and registration fields, typed categories, resource categories) and new tables from the UI designs: `user_profile`, `volunteer_preference`, `password_reset_token`, `emergency_contact`, `post`, `comment`, `event`, `event_volunteer`, `support_request`, `volunteer_hours`, `badge`, `user_badge`, `membuddy_message`, `membuddy_reply`, `fundraising_campaign`, `notification`, `connection`, `points_entry`, `goal`, `vector_store` (chatbot embeddings), plus seed categories, emergency numbers and badges |

- To change the schema, add a new file `V<next number>__<description>.sql`.
- Never edit a migration that has already been merged; Flyway will refuse to start.
- Announce the next version number in the team chat before merging, so two branches don't both add the same `V<n>`.
- To reset your local database: `docker compose -f infra/docker-compose.yml down -v`.

## Error responses

Every error returns the same JSON shape:

```json
{
  "timestamp": "2026-12-15T20:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Article with id 42 not found",
  "path": "/api/v1/articles/42"
}
```

Validation errors also include `fieldErrors`. In code, throw `NotFoundException` (404), `BadRequestException` (400) or `ConflictException` (409).

## Contributing

Coding conventions (module ownership, entities, DTOs, tests) are in [CLAUDE.md](CLAUDE.md). Claude Code reads that file automatically.
