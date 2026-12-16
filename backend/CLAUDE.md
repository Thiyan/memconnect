# MemConnect backend – conventions

Spring Boot 3.5, Java 21, Maven, PostgreSQL + pgvector, Flyway. This is a course prototype, not production.

## Structure (by feature, layers inside)
```
at.jku.memconnect
├── config/        Security, CORS, Swagger, JPA auditing
├── common/        BaseEntity, exceptions, GlobalExceptionHandler, HealthController
└── <module>/      see the module table below
    ├── controller/   @RestController, paths under /api/v1/<module>
    ├── dto/          Java records for requests/responses (never return entities)
    ├── model/        JPA entities, extend BaseEntity
    ├── repository/   Spring Data JPA interfaces
    └── service/      business logic, @Transactional
```

## Modules and owners
| Member | Modules (package `at.jku.memconnect.<module>`) |
| --- | --- |
| 1 Content | `category`, `article`, `resource`, `emergency` |
| 2 Users + Community | `auth`, `forum` (+ owns `config/SecurityConfig.java`) |
| 3 Profiles + Relationships | `profile`, `connection`, `notification` |
| 4 Support + AI | `membuddy`, `chatbot`, `fundraising` |
| 5 Volunteer + Gamification | `event`, `volunteer`, `gamification` |

Each module's `package-info.java` lists its tables (all created in `V3__module_tables.sql`).
Cross-module calls go through the other module's service (e.g. `NotificationService`, `PointsService`), never its repository.

## Rules
- Work only inside your own module package. Shared changes (config/, common/) go in a separate PR.
- `config/SecurityConfig.java` is edited only by the Auth owner (Member 2).
- Database schema is owned by Flyway: add a new `src/main/resources/db/migration/V<n>__<what>.sql`, never edit an existing one. `ddl-auto` is `validate`.
- Entities extend `common.model.BaseEntity` (table needs `id BIGSERIAL`, `created_at`, `updated_at TIMESTAMPTZ`). Lookup tables like `category` may skip it.
- Validate request DTOs with `@Valid` + jakarta constraints.
- Errors: throw `NotFoundException` (404), `BadRequestException` (400) or `ConflictException` (409); `GlobalExceptionHandler` returns the `ApiError` JSON.
- Lombok is available (`@Getter`, `@Setter`, `@RequiredArgsConstructor`); avoid `@Data` on entities.
- Tests: `@WebMvcTest` for controllers (add `@Import({SecurityConfig.class, CorsConfig.class})`), `@SpringBootTest @ActiveProfiles("test")` for integration (H2, Flyway off). Run `mvn test` before opening a PR.

## Run locally
```
docker compose -f infra/docker-compose.yml up db   # from repo root
cd backend && mvn spring-boot:run
```
Swagger UI: http://localhost:8080/swagger-ui.html
