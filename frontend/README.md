# MemConnect Frontend

React + TypeScript + Vite + Tailwind CSS v4. React Router handles page navigation, Lucide supplies icons, and Axios is prepared for the Spring Boot backend.

## Run locally

Requires Node.js 20.19+ or 22.12+ (a maintained newer release also works) and npm.

1. Extract the ZIP and open the `memconnect-frontend` folder in VS Code.
2. Run `npm ci`.
3. Copy `.env.example` to `.env` (optional for demo mode).
4. Run `npm run dev` and open the URL printed by Vite.
5. Run `npm run build` for TypeScript checking and a production build; `npm run preview` to preview it.

## Structure

- `src/components/ui.tsx`: shared inputs, buttons via Tailwind classes, search, dialog and icon tiles.
- `src/layouts/Layouts.tsx`: navigation, brand, footer and compact-screen layout.
- `src/pages/`: individual page components, grouped only when closely related.
- `src/data/demo.ts`: sample text from the design, independent of future server DTOs.
- `src/styles/index.css`: shared theme tokens and Tailwind utility compositions.
- `src/config/env.ts`, `endpoints.ts`: environment and future endpoint configuration.
- `src/services/api.ts`: shared Axios instance and in-memory JWT handling.
- `src/App.tsx`: route definitions.

## Routes

| Address              | Screen                                                                    |
| -------------------- | ------------------------------------------------------------------------- |
| /                    | Homepage                                                                  |
| /login               | Existing user                                                             |
| /register            | New user                                                                  |
| /forgot-password     | Password reset request (added per earlier requirement; no supplied frame) |
| /knowledge           | Knowledge base                                                            |
| /resources           | Resource directory                                                        |
| /forum               | Community forum                                                           |
| /dashboard           | Volunteer dashboard (public demo; not authentication)                     |
| /events/create       | Create event                                                              |
| /emergency           | Emergency contacts                                                        |
| /membuddy            | Membuddy                                                                  |
| /fundraising         | Fundraising hub                                                           |
| /fundraising/request | Request a Fund                                                            |

## Spring Boot integration

The frontend talks to the MemConnect Spring Boot API (`backend/README.md`, Swagger at `/swagger-ui.html`).

**Configuration** (`.env`, see `.env.example`; public build-time values, never secrets):

| Variable | Development | Production (Render) |
| --- | --- | --- |
| `VITE_APP_MODE` | `api` | `api` |
| `VITE_API_BASE_URL` | empty (uses the Vite proxy) | `https://memconnect-t51g.onrender.com` |
| `VITE_DEV_PROXY_TARGET` | `http://localhost:8080` or the live backend | not used |

Restart `npm run dev` after changing `.env`. On Render, redeploy with "Clear build cache" after changing a `VITE_*` value.

**Building blocks**

- `src/config/endpoints.ts`: all API paths.
- `src/types/api.ts`: TypeScript types for the API responses.
- `src/services/api.ts`: Axios client; adds `Authorization: Bearer <token>`; the token is kept in `sessionStorage` (survives a refresh, cleared when the tab closes) and removed on HTTP 401. `errorMessage(error)` gives a user-facing message.
- `src/auth/AuthContext.tsx`: `useAuth()` gives `user`, `signedIn`, `hasRole(...)`, `login()`, `startSession()`, `logout()`.
- `ValidatedForm` (`src/components/Forms.tsx`): pass `onSubmit={async (form) => ...}` to send the form; backend validation errors appear on the matching fields (`fieldMap` renames backend fields to input names) and other errors above the button.

The backend enforces all permissions and validation; the frontend only hides what a user can't do.
