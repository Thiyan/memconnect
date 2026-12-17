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
| `JWT_SECRET` | dev-only value | Signing key for login tokens, at least 32 characters |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@memconnect.local` / – | Admin account created on startup if the password is set |
| `FRONTEND_URL` | `http://localhost:5173` | Used in password reset links |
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
| `V4__content_and_seed.sql` | Drops `emergency_contact` (emergency numbers are now resources), adds `opening_hours`, `is_emergency_number`, `emergency_level`, `sort_order` to `resource` and `sort_order` to `article`; seeds 3 Knowledge Base categories, 10 articles (summaries of alz.org pages) and Linz resources incl. emergency numbers 144, 133, 142 |

- To change the schema, add a new file `V<next number>__<description>.sql`.
- Never edit a migration that has already been merged; Flyway will refuse to start.
- Announce the next version number in the team chat before merging, so two branches don't both add the same `V<n>`.
- To reset your local database: `docker compose -f infra/docker-compose.yml down -v`.

## Authentication

Login uses JWT. Register or log in, then send the token with every protected request:

```
Authorization: Bearer <token>
```

In Swagger UI, click **Authorize** and paste the token (without "Bearer").

| Endpoint | Auth | Purpose |
| --- | --- | --- |
| `POST /api/v1/auth/register` | public | Create an account (registration form fields), returns a token |
| `POST /api/v1/auth/login` | public | Returns a token (valid 24 h) |
| `GET /api/v1/auth/me` | token | The logged-in user |
| `POST /api/v1/auth/forgot-password` | public | Creates a reset link (logged to the console in the prototype; no email is sent) |
| `POST /api/v1/auth/reset-password` | public | Sets a new password with the token from the link |

- **Roles:** CAREGIVER, VOLUNTEER, SPECIALIST, PATIENT (chosen at registration) and ADMIN.
- **Public without a token:** reading categories, articles, resources, emergency contacts, forum and fundraising campaigns. Everything else needs a token.
- **Admin account:** set `ADMIN_PASSWORD` (and optionally `ADMIN_EMAIL`, default `admin@memconnect.local`) and it is created on startup.

## Content: Knowledge Base, Resource Directory, Emergency Contacts

| Endpoint | Auth | Purpose |
| --- | --- | --- |
| `GET /api/v1/categories?type=KNOWLEDGE\|RESOURCE\|FORUM\|FUNDRAISING` | public | Categories with name, icon, colour, order |
| `POST/PUT/DELETE /api/v1/categories[/{id}]` | admin | Manage categories (delete fails with 409 while in use) |
| `GET /api/v1/articles?categoryId=&q=&page=0&size=10` | public | Knowledge topics in reading order; search title, summary and text |
| `GET /api/v1/articles/{id}` | public | Full article with its source link |
| `POST/PUT/DELETE /api/v1/articles[/{id}]` | admin | Manage articles |
| `GET /api/v1/resources?categoryId=&q=&near=&sort=relevance\|name&page=0&size=12` | public | Directory search; `near` = city or start of a postal code |
| `GET /api/v1/resources/categories` | public | Category chips with counts and the total |
| `GET /api/v1/resources/{id}` | public | One resource |
| `POST/PUT/DELETE /api/v1/resources[/{id}]` | admin | Manage resources (also emergency numbers) |
| `GET /api/v1/emergency-contacts` | public | Emergency numbers (resources with `emergencyNumber: true`) in display order |

Emergency numbers live in the Resource Directory (category Emergency, `emergencyNumber: true`, `emergencyLevel` URGENT = red button, SUPPORT = dark button). The Emergency Contacts page and the Emergency button read them from `/api/v1/emergency-contacts`, so there is one source of truth.

## Profiles and notifications

| Endpoint | Auth | Purpose |
| --- | --- | --- |
| `GET /api/v1/profile/me` | token | Your account, profile and volunteering preferences |
| `PUT /api/v1/profile/me` | token | Edit name, phone, address, postal code, city, language, bio, avatar link |
| `PUT /api/v1/profile/me/volunteer-preferences` | volunteer | Edit availability, weekly hours, preferred days |
| `GET /api/v1/profiles/{userId}` | token | Another member's public profile (name, role, city, bio; no contact details) |
| `GET /api/v1/notifications?unreadOnly=false&page=0&size=20` | token | Your notifications, newest first |
| `GET /api/v1/notifications/unread-count` | token | Unread count for the bell badge |
| `POST /api/v1/notifications/{id}/read` | token | Mark one as read |
| `POST /api/v1/notifications/read-all` | token | Mark all as read |
| `DELETE /api/v1/notifications/{id}` | token | Delete one |

Other users' notifications return 404. Modules create notifications with `NotificationService.notify(...)`.

## Events and volunteering

**Events** (`/api/v1/events`, logged in)

| Endpoint | Who | Purpose |
| --- | --- | --- |
| `GET /api/v1/events?scope=upcoming\|mine\|accepted&q=` | token | Events, soonest first, with `volunteersNeeded`, `volunteersAccepted`, `spotsLeft`, `acceptedByMe`, `canEdit` |
| `GET /api/v1/events/{id}` | token | One event |
| `POST /api/v1/events` | token | Create Event (`title`, `details`, `startsAt` ISO date-time, `location`, `contactInfo` email or phone, `attachmentUrl`, `volunteersNeeded`) |
| `PUT /api/v1/events/{id}` | organizer/admin | Edit an upcoming event |
| `POST /api/v1/events/{id}/cancel` | organizer/admin | Cancel; accepted volunteers are notified |
| `POST /api/v1/events/{id}/volunteers` | volunteer | Accept the event (409 when full or already accepted) |
| `DELETE /api/v1/events/{id}/volunteers/me` | volunteer | Withdraw |
| `GET /api/v1/events/{id}/volunteers` | organizer/admin | Who accepted |

**Support requests and tasks**

| Endpoint | Who | Purpose |
| --- | --- | --- |
| `POST /api/v1/support-requests` | token | Ask for help (`title`, `description`, optional `neededAt`, `location`) |
| `GET /api/v1/support-requests` | volunteer/admin | "Shared Support Requests": open requests, soonest first |
| `GET /api/v1/support-requests/mine` | token | Requests I created |
| `GET /api/v1/support-requests/{id}` | requester, assigned volunteer, volunteers while open, admin | One request |
| `PUT /api/v1/support-requests/{id}` / `POST .../cancel` | requester/admin | Edit (while open) / cancel |
| `POST /api/v1/support-requests/{id}/accept` | volunteer | Take the request; it becomes your task |
| `POST /api/v1/support-requests/{id}/release` | assigned volunteer | Hand it back (open again) |
| `POST /api/v1/support-requests/{id}/complete` | volunteer, requester or admin | Mark as done |

**Volunteer dashboard and hours** (`/api/v1/volunteer`)

| Endpoint | Who | Purpose |
| --- | --- | --- |
| `GET /api/v1/volunteer/dashboard` | volunteer | Stat cards: verified and pending hours, active tasks, upcoming events, open requests, badges |
| `GET /api/v1/volunteer/tasks` | volunteer | "Local Volunteer Tasks" with `taskStatus` PENDING / UPCOMING / COMPLETED |
| `POST /api/v1/volunteer/hours` | volunteer | Log hours for a past accepted event (`eventId`) or a completed task (`supportRequestId`) |
| `GET /api/v1/volunteer/hours` | volunteer | My logged hours |
| `GET /api/v1/volunteer/hours/pending-verification` | organizer, requester, admin | Hours waiting for my verification |
| `POST /api/v1/volunteer/hours/{id}/verify` / `reject` | organizer, requester, admin | Decide; the volunteer is notified. Verifying event hours marks the volunteer as attended |

Only verified hours count as "Verified Hours". `badgesEarned` on the dashboard is 0 until the Gamification module is added.

## MemBuddy

Caregivers and patients share what is on their mind; volunteers, specialists and admins reply, and both sides keep talking in one conversation until the author marks it done. Open conversations are visible to all helpers; done ones only to the author and the helpers who took part. Helpers see the author's first name only.

| Endpoint | Who | Purpose |
| --- | --- | --- |
| `GET /api/v1/membuddy/quick-messages` | token | Quick-message buttons |
| `POST /api/v1/membuddy/messages` | token | Send (`content`); all volunteers and specialists get a notification. Returns the message and the crisis numbers |
| `GET /api/v1/membuddy/messages/mine` | token | "Your messages" with replies and `crisisContacts` |
| `GET /api/v1/membuddy/messages/{id}` | author or helper | One conversation; once done, only the author and helpers who took part |
| `PUT /api/v1/membuddy/messages/{id}` | author | Edit (only while open and before a helper replies) |
| `DELETE /api/v1/membuddy/messages/{id}` | author | Delete |
| `POST /api/v1/membuddy/messages/{id}/done` / `reopen` | author | "Mark done" / reopen |
| `GET /api/v1/membuddy/requests` | volunteer, specialist, admin | Open messages you haven't joined yet, unanswered first |
| `GET /api/v1/membuddy/conversations` | volunteer, specialist, admin | Conversations you took part in, open or done |
| `POST /api/v1/membuddy/messages/{id}/replies` | author, volunteer, specialist, admin | Reply while open; a helper's reply notifies the author, the author's reply notifies the helpers in the conversation |

`crisisContacts` comes from the emergency numbers in the Resource Directory (144, 133, 142), so the screen can always show where to get urgent help.

## Fundraising Hub

MemConnect doesn't handle money: campaigns link to an external platform, and admins update the amount raised for the progress bar.

| Endpoint | Who | Purpose |
| --- | --- | --- |
| `GET /api/v1/fundraising/campaigns?categoryId=&q=&page=0&size=10` | public | Approved campaigns, newest first, with `goalAmount`, `raisedAmount`, `progressPercent` |
| `GET /api/v1/fundraising/campaigns/{id}` | public | One approved campaign (requester and admins also see pending/rejected) |
| `POST /api/v1/fundraising/campaigns` | token | Request a Fund (`title`, `requesterName`, `email`, `categoryId`, `goalAmount`, `description`, `linkUrl`); starts PENDING |
| `GET /api/v1/fundraising/my-campaigns` | token | My requests, any status |
| `PUT /api/v1/fundraising/campaigns/{id}` | requester | Edit while pending |
| `DELETE /api/v1/fundraising/campaigns/{id}` | requester (pending) or admin | Withdraw / delete |
| `GET /api/v1/fundraising/review?status=PENDING` | admin | Fundraising Approvals |
| `POST /api/v1/fundraising/campaigns/{id}/approve` / `reject` | admin | Decide, optional `{"note": "..."}`; the requester is notified |
| `PUT /api/v1/fundraising/campaigns/{id}/raised-amount` | admin | Update `raisedAmount` |

The requester's email is only shown to the requester and admins.

## Community Forum

| Endpoint | Auth | Purpose |
| --- | --- | --- |
| `GET /api/v1/forum/posts?categoryId=&q=&page=0&size=10` | public | Recent discussions, newest first; filter by category, search title and text |
| `GET /api/v1/forum/posts/{id}` | public | One discussion with its replies |
| `POST /api/v1/forum/posts` | token | Start a discussion (`title`, `body`, optional `categoryId`, `attachmentUrl`) |
| `PUT /api/v1/forum/posts/{id}` | author | Edit a discussion |
| `DELETE /api/v1/forum/posts/{id}` | author or admin | Delete a discussion and its replies |
| `POST /api/v1/forum/posts/{id}/comments` | token | Reply (`body`) |
| `DELETE /api/v1/forum/comments/{id}` | author or admin | Delete a reply |
| `GET /api/v1/forum/categories` | public | Forum categories with post counts |

Each post and reply has `canEdit` / `canDelete` flags for the logged-in viewer, so the frontend knows when to show the Edit and Delete buttons. Paged lists return `content`, `page`, `size`, `totalElements` and `totalPages`.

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
