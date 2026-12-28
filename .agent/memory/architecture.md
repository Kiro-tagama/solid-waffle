# Architecture (Inspected and Runtime-Checked)

**Snapshot:** 2026-12-28. Current code and route behavior are captured in [project-url-map.md](../../.agents/reports/project-url-map.md).

## Runtime topology

- `backend/docker-compose.yml` runs backend, Nginx, MongoDB 7, and Redis 7. Nginx publishes host port 5000; Mongo and Redis use named volumes and health checks.
- Node 22 container compiles the five services and runs PM2. Ports 5001–5005 map User, Project, Task, Chat, Notification.
- Nginx strips service prefixes; plural `/projects` aliases proxy to Project for Android compatibility. Chat forwards WebSocket upgrades.
- All Compose services were observed running; Mongo and Redis healthy.

## Service contracts

- User owns identity and issues HS256 `{ userId }` JWTs using shared `JWT_SECRET`.
- Project owns project records and authorization. User records are not populated across service boundaries; API returns string IDs.
- Task owns task records. It validates project visibility and membership through Project Service HTTP, forwarding Authorization and request ID.
- Chat keeps the current demo contract with string room keys and free-form sender display names. It persists through Mongo and Redis and broadcasts by room.
- Notification currently has only a health endpoint. Do not infer a delivery contract.

## Logging

- Each Express service logs one bounded JSON request/response record at response completion, including request ID, path, status, duration, and sanitized bodies.
- Secret-like body/query/header values are redacted and bodies are size-capped. Chat also logs WebSocket open, incoming/outgoing frame, and close events.

## Client

- Android is a separate Compose app with Retrofit, OkHttp, coroutines, and DataStore. It targets User auth and Project routes. Existing project Retrofit methods send Authorization and now map through Nginx `/projects` aliases.
- There is no active Android Task client declaration. The browser chat test page uses same-host WebSocket URLs.

## Still open

- Service build scripts currently emit with `tsc --noCheck`; explicit typecheck passes, but builds do not enforce it.
- Shared validation/error conventions, Redis resilience and cache policy, RabbitMQ/outbox, production observability, CI, and dependency remediation remain open.
- Keep implementation claims aligned to runtime behavior; audit context and unresolved risks are in `backend-audit.md` and `known-issues.md`.
