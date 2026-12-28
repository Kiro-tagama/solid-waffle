# Architecture (As Inspected)

**Status:** source/configuration audit; runtime behavior not validated.

## Runtime topology

- `backend/docker-compose.yml` defines `backend`, `nginx`, `mongo`, and `redis` containers. Only Nginx publishes host port 5000. MongoDB 7 and Redis 7 use named volumes and health checks.
- `backend/Dockerfile` uses Node 22 and compiles all five service source trees into one image. It invokes `tsc --noCheck`; this emits JavaScript without providing type-check evidence.
- `backend/ecosystem.config.cjs` runs five PM2 fork processes on ports 5001–5005 in the same container.
- `backend/nginx.conf` proxies `/user/`, `/project/`, `/task/`, `/chat/`, and `/notification/`; trailing slash upstreams strip those prefixes. Chat has WebSocket upgrade headers.
- No `.github` workflow files were present in the inspected repository. CI/CD claims in the root README are unverified and contradicted by the current file inventory.

## Service boundaries observed

- User service: Express, Mongoose, Passport Google strategy, local register/login, JWT, profile/delete/list endpoints.
- Project service: project model/controller/routes exist, but `src/app.ts` only mounts a root health response; CRUD routes are not mounted in the app. Route imports reference auth middleware whose presence/dependency wiring must be resolved before this API can be considered live.
- Task service: Express, Mongoose, routes mounted under `/api/tasks`; CRUD/status/assignment handlers exist. Task model/controller field usage differs and requires characterization.
- Chat service: Express health/test HTTP routes plus `ws`; Mongo and Redis connection modules; WebSocket handler code persists/broadcasts messages. Authentication/room behavior needs validation.
- Notification service: root health route; route/controller/model/service files are placeholders in the inspected source.

## Client

Single-module Compose app with UI, ViewModel, API, repository, models, and DataStore packages. There is no DI framework. Generated example tests exist; they do not cover product flows.

## Architectural constraints

- Service ownership and API contracts are currently inconsistent; do not add shared business logic or messaging until ownership is explicit.
- Keep PM2 topology until a measured operational case supports changing it.
- Mongo/Redis/RabbitMQ/cloud/observability capabilities must be marked per actual implementation, not roadmap intent.
