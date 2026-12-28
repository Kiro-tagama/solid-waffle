# Integration Contracts

## Routes and services

- Nginx publishes `localhost:5000`, strips `/user/`, `/project/`, `/task/`, `/chat/`, and `/notification/` before forwarding to PM2 ports 5001–5005.
- Nginx also proxies `/projects` and `/projects/...` to Project Service without stripping the path for Android Retrofit compatibility.
- User routes are mounted at `/auth`: register/login, protected profile/delete/users/profiles, and Google OAuth when provider credentials exist.
- Project routes are mounted at `/` and require Bearer JWT. Owner/member checks are local to Project Service; responses expose IDs as strings and do not populate User records.
- Task routes are mounted at `/api/tasks`; project access and membership are checked by HTTP against `${PROJECT_SERVICE_URL}/:id`, forwarding Authorization and `X-Request-Id`.
- Chat keeps the existing demo contract: WebSocket `request_history` and `chat` messages use string `projectId`; `sender` is a display name. The schema accepts that and optional `senderId`.
- Notification has only a health route. Do not invent a delivery endpoint until a domain contract exists.
- Android project Retrofit methods target `/projects...` and send Authorization headers.

## JWT

- User signs HS256 tokens with `{ userId }`, using `JWT_SECRET` and 24-hour expiration.
- Project and Task verify HS256, accept canonical `userId` and legacy `id`, and require a configured secret.

## API logs

- All five Express services emit structured JSON `api_http` records on response completion with timestamp, request ID, method/URL, status, duration, and bounded request/response bodies.
- Secret-like fields (passwords, tokens, authorization, cookies, API keys, etc.) are redacted. Bodies are bounded to avoid unbounded log payloads. `X-Request-Id` is echoed; Task forwards it to Project Service.
- Chat logs WebSocket open/incoming/outgoing/close records. Follow container logs with `docker compose -f backend/docker-compose.yml logs -f backend`.

## Verification

- `backend/tests/route-smoke.mjs` is the local full-stack smoke command and passed 31 route checks against the running Compose stack.
- User Jest suite must run in the backend container with a test Mongo URI; host lacks the native bcrypt binding and host MongoDB endpoint.
- Android unit tests, connected instrumentation tests, and debug assemble were run and passed for the current source.
- The complete route inventory and outcomes are in `.agents/reports/project-url-map.md`.
