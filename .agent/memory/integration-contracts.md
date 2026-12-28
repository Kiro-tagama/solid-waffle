# Integration Contracts (Observed)

**Status:** source-level inventory; no API contract tests were run. These are current implementation shapes and mismatches, not endorsed future contracts.

## User service behind Nginx `/user/`

Nginx strips `/user/` before forwarding. Express mounts router at `/auth`.

| Effective public route | Auth | Observed request/response |
|---|---|---|
| `POST /user/auth/register` | none | body `{ email, name, password }`; 201 `{ token, user: { id, email, name, provider } }` |
| `POST /user/auth/login` | none | body `{ email, password }`; 200 same response shape |
| `GET /user/auth/profile` | Bearer JWT | profile `{ id, email, name, provider }` |
| `DELETE /user/auth/user` | Bearer JWT | 204 |
| `POST /user/auth/users` and `/profiles` | Bearer JWT | body optional `{ filter }`; response `{ count, users }` |
| `GET /user/auth/google`, `/google/callback` | Passport flow | callback returns `{ token, user }`; Android exchange/deep link not implemented |

JWT signing source uses claim `{ userId }` and has a fallback secret. Task middleware currently reads claim `id` and has the same fallback; this is a known mismatch, not a settled contract.

## Project service behind Nginx `/project/`

`projectRoutes.ts` defines authenticated CRUD under `/` and `/:id`, plus member add/remove at `/:id/members`, but `project-service/src/app.ts` does not mount these routes. Mobile currently declares requests under plural `/projects` and supplies no Authorization header/interceptor for those methods.

## Task service behind Nginx `/task/`

Task app mounts `/api/tasks`; routes define authenticated CRUD at `/`, `/:id`, and status/assignment patches. Given Nginx prefix stripping, source-level external path would be `/task/api/tasks/...` if the app is running. The API model/controller and JWT claim mismatches require contract characterization.

## Chat and notifications

- Nginx proxies `/chat/` to chat service with WebSocket upgrade. Chat service accepts WebSocket connections on its HTTP server; message payload and room/auth contract require review.
- Notification service currently exposes only `GET /` health behavior. No notification API contract was observed.

## Android auth DTOs

Retrofit register/login send matching `{ name, email, password }` / `{ email, password }`; `AuthResponse` expects `{ token, user }`, with `Profile` fields id/name/email/provider. Android calls the user paths above. No token interceptor is observed; profile sends Bearer explicitly.
