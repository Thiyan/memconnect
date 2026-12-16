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

Each module's `package-info.java` lists its tables (created in `V3__module_tables.sql`, changed in later migrations).
Categories: other modules use `CategoryService.require(id, CategoryType.X)` to validate a category id.
Cross-module calls go through the other module's service (e.g. `NotificationService`, `PointsService`), never its repository.

## Rules
- Work only inside your own module package. Shared changes (config/, common/) go in a separate PR.
- `config/SecurityConfig.java` is edited only by the Auth owner (Member 2).
- Database schema is owned by Flyway: add a new `src/main/resources/db/migration/V<n>__<what>.sql`, never edit an existing one. `ddl-auto` is `validate`.
- Entities extend `common.model.BaseEntity` (table needs `id BIGSERIAL`, `created_at`, `updated_at TIMESTAMPTZ`). Lookup tables like `category` may skip it.
- Validate request DTOs with `@Valid` + jakarta constraints.
- Errors: throw `NotFoundException` (404), `BadRequestException` (400) or `ConflictException` (409); `GlobalExceptionHandler` returns the `ApiError` JSON.
- Lombok is available (`@Getter`, `@Setter`, `@RequiredArgsConstructor`); avoid `@Data` on entities.
- Tests: `@WebMvcTest` for controllers (add `@Import({SecurityConfig.class, CorsConfig.class, JwtConfig.class})` and `@WithMockUser` for protected endpoints), `@SpringBootTest @ActiveProfiles("test")` for integration (H2, Flyway off). Run `mvn test` before opening a PR.

## Auth in other modules
- Logged-in user: inject `auth.security.CurrentUser` → `id()`, `role()`, `isAdmin()`, `get()` (entity).
- Link entities to users with `@ManyToOne User` from `auth.model.User`.
- Admin-only endpoints: `@PreAuthorize("hasRole('ADMIN')")`; other roles: `hasRole('VOLUNTEER')`, etc.
- Public GET paths are listed in `SecurityConfig.PUBLIC_GET`; everything else needs a token.
- Integration tests get a token by calling `/api/v1/auth/register` (see `AuthControllerTest`).

## Notifications from other modules
- Inject `notification.service.NotificationService` and call `notify(recipientUserOrId, NotificationType.X, "Short title", "/frontend/path")` inside your own `@Transactional` method.
- `NotificationType` values match the DB check constraint; adding a type needs a new migration.

## Run locally
```
docker compose -f infra/docker-compose.yml up db   # from repo root
cd backend && mvn spring-boot:run
```
Swagger UI: http://localhost:8080/swagger-ui.html
