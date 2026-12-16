# MemConnect

MemConnect is a web platform for people affected by dementia. Family caregivers, volunteers, people living with early-stage dementia and healthcare professionals can find trusted care guides, connect with each other and locate local help.

Course project for **Web Engineering 2026w**, JKU Linz.

**Live demo:** _to be added_ · **Project board:** [GitHub Projects](../../projects)

## Modules

| Module | Status |
| --- | --- |
| Knowledge Base (care guides, search, categories) | Planned for the prototype |
| Community (forum, profiles) | Planned |
| Resource Directory (doctors, care centres, helplines) | Planned |
| AI assistant (RAG over the Knowledge Base) | Planned |
| Volunteer goals, hours and badges | Later |
| Fundraising Hub, newsletters | Stretch |

## Tech stack

- **Frontend:** React + TypeScript (Vite)
- **Backend:** Java 21, Spring Boot 3 (REST API under `/api/v1`). See the [backend README](backend/README.md)
- **Database:** PostgreSQL 16 with pgvector, schema managed by Flyway
- **DevOps:** Docker, GitHub Actions, Azure

## Repository structure

```
memconnect/
├── frontend/   React app
├── backend/    Spring Boot API (see backend/README.md)
├── infra/      docker-compose for local development
├── docs/       web model, mock-ups, architecture, screenshots, AI usage log
└── .github/    CI workflows, issue and pull request templates
```

## Run locally

**Option A – everything in Docker**

```bash
docker compose -f infra/docker-compose.yml up --build
```

Frontend: http://localhost:3000 · API: http://localhost:8080/api/v1/health

**Option B – for development**

```bash
# 1. Database
docker compose -f infra/docker-compose.yml up db

# 2. Backend (new terminal)
cd backend && mvn spring-boot:run

# 3. Frontend (new terminal)
cd frontend && npm install && npm run dev
```

Frontend: http://localhost:5173 (API calls are proxied to port 8080) · Swagger UI: http://localhost:8080/swagger-ui.html

Backend details (configuration, tests, structure, database migrations): [backend/README.md](backend/README.md).

Copy `.env.example` to `.env` for local settings. Never commit real secrets; CI and deployment read them from GitHub repository secrets.

## Demo accounts

_To be added once login is implemented (one account per role: caregiver, volunteer, person with dementia, doctor, admin)._

## How we work

- Scrum with two-week sprints; the backlog lives on the GitHub Projects board.
- `main` is protected: work on a branch (`feature/…`, `fix/…`, `docs/…`), open a pull request, get one review, and CI must pass.
- Commit messages reference the issue, e.g. `feat: article search (#12)`.
- Record any AI help in [docs/ai-usage.md](docs/ai-usage.md) (required for Exercise 13).

## Team

| Member | Role |
| --- | --- |
| Thiyan Arumugam | Product Owner, Project Manager, backend, AI assistant |
| Michael Baumgartner | Scrum Master, backend, DevOps |
| Simran Loach | UX, prototypes, frontend |
| Tauhidur Rahman Rana | Frontend lead, documentation |
| Dasuni Apeksha Wickramaarachchi | Requirements, QA, documentation |

## Disclaimer

MemConnect provides general information and community support. It is not medical advice.
