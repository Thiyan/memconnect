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

The API contract is not yet available. No paths, JSON DTOs, credentials, JWT claims, token response shape or role permissions are guessed. Demo forms do NOT send any calls. Local forum and Membuddy changes are held in React state and reset after navigating/unmounting or refreshing.

When the backend is ready:

1. Set the actual URL in `.env`:
   ```
   VITE_API_BASE_URL=<agreed Spring Boot API base URL>
   VITE_APP_MODE=api
   ```
   These are public build-time settings, never secrets. Restart the dev server after changing them.
2. Populate `src/config/endpoints.ts` with agreed paths.
3. Create typed request/response interfaces and service functions per feature in `src/services/`, based on actual backend DTOs. Import the shared `api` instance and call the agreed endpoints.
4. Implement login/register/reset, call `setAccessToken(token)` once the backend returns a verified login response, and clear the token on logout. The Axios interceptor attaches `Authorization: Bearer <token>`. On HTTP 401 it clears the token. No JWT is stored on disk and no fake JWT is generated. This scaffold deliberately doesn't implement persistence or refresh until the backend contract is known.
5. Connect authenticated application state, protected routes, loading/error states, and server-side authorization. Backend must enforce all permissions and validate input. Replace demo handlers and data with services. Simply changing VITE_APP_MODE does not connect UI forms.
6. Agree on CORS origins, HTTPS, refresh/logout, multipart uploads, validation, password policy and role mapping. Configure the Spring Boot server accordingly.
7. For production, configure SPA fallback to index.html for all frontend routes. Do not deploy the demo with real users or health information.

## Design and scope

Rebuilt as actual DOM and Tailwind layouts from the 11 screenshots supplied. The homepage illustration is cropped from the provided homepage export; replace with the original standalone image if available. No full screenshot is used as a page. Fonts, icons and colors are visually matched to screenshots; exact Figma variables and original icon vectors were unavailable. Design widths are preserved on desktop with responsive reflow on smaller screens. Common navigation added to screens whose exported header was blank; resource detail link corrected from the visibly broken vertical text. The fundraising request has its own route corresponding to the lower form in the export.

Earlier explicitly requested changes are incorporated: removed role choice from login; registration role, password/confirmation, consent checkboxes, optional attachment selection, edit/delete own posts and frontend validation. Legal terms/privacy content is not provided; consent controls are demo placeholders, not actual legal consent. Forgot password uses the existing auth styling. No unsupported approval, notification, resource article or contact data is fabricated; missing content is identified in UI. Only supplied English copy is available; language selector is disabled.

Sample numbers, fundraising amounts, dashboard data, and support messages are illustrative screenshot content. Verify emergency contact information before a real release. Membuddy is not a monitored chat. No live conversations, donations, messages, file uploads, submissions or account creation are performed.

## Verification

- Production build and TypeScript check passed.
- All 13 routes rendered in headless Chromium without runtime errors.
- At 1440px and 390px viewport widths, all routes passed horizontal-overflow checks.
- Smoke tests passed for creating, replying to and deleting a forum discussion; filtering resources; sending a local Membuddy preview message; and the login form's no-network notice.
- Screenshots were visually reviewed against the supplied exports; this is not a pixel-diff certification.
