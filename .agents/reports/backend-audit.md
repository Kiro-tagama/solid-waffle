# Backend Audit — Solid Waffle

**Date:** 2026-12-28
**Scope:** source/configuration inspection of the five backend services and shared runtime.
**Status:** initial audit was source-only. SW-001 follow-up includes build/test/typecheck results and a Compose/HTTP check; claims below distinguish those checks from behavior that remains unvalidated.

## Repository and branch context

The requested branch name `backend` was not present in the local or remote branch inventory at audit start. A local `backend` branch was created from `00bc25d` (`Kiro-tagama/backend-padrao`); no remote branch was created or changed. Project memory already existed under `.agent/`; this report is written at the requested `.agents/reports/backend-audit.md` path.

## 1. What is implemented

### Runtime and shared infrastructure

- `backend/docker-compose.yml` defines one backend container, Nginx, MongoDB 7, and Redis 7. Mongo and Redis have container health checks and named data volumes. Only Nginx publishes a host port (5000); backend ports 5001–5005 are exposed internally.
- `backend/ecosystem.config.cjs` configures one PM2 fork process per service, with autorestart. At audit time it did not set `PORT`, although Compose exposes 5001–5005 and Nginx targets those ports. SW-001 now assigns per-service PM2 ports 5001–5005; this fixes listener/proxy reachability without changing standalone defaults.
- `backend/nginx.conf` maps `/user/`, `/project/`, `/task/`, `/chat/`, and `/notification/` to ports 5001–5005. Trailing slash `proxy_pass` targets strip those prefixes. `/chat/` has WebSocket upgrade headers.
- `backend/Dockerfile` installs dependencies separately and compiles each service into `dist`; compiler invocation includes `--noCheck`.
- No RabbitMQ configuration or implementation was found. No CI workflow was found in the repository inventory. Redis is used by chat for list-based recent history, not as a general service integration layer.

### User Service

- Files follow a small `src/{config,controllers,middleware,models,routes,services,tests}` layout. Entry point is `src/app.ts`; it configures Express, Passport, MongoDB, mounts `/auth`, defines `GET /`, and listens unless `NODE_ENV=test`.
- `UserService` owns user lookup/create/delete/list operations. `User` has unique email and provider identity fields. Register hashes passwords with bcrypt; login checks local credentials. JWTs contain `{ userId }` and expire after 24 hours.
- Routes defined under `/auth`: `POST /register`, `POST /login`, `GET /profile`, `DELETE /user`, `POST /users`, `POST /profiles`, `GET /google`, and `GET /google/callback`. Nginx makes these externally `/user/auth/...` routes.
- Google Passport configuration is present and conditional on OAuth credentials. No complete Android OAuth exchange is evidenced in backend source. The app starts `mongoose.connect()` on import; test files also independently connect, drop the database, and close connections while `src/tests/setup.ts` lifecycle hooks are empty. Parallel test execution could interfere with database state; this is a source-level risk, not a proven failure.
- Tests exist in `src/tests/auth.test.ts` and `src/tests/userService.test.ts`, using Jest/Supertest and Mongo-related setup. Their presence does not establish that they pass.

### Project Service

- Files include `src/app.ts`, `routes/projectRoutes.ts`, `controllers/ProjectController.ts`, and `models/Project.ts`. The intended router defines authenticated create/list/get/update/delete and member add/remove operations.
- The current app only configures CORS/JSON, responds to `GET /`, and listens. It does not import or mount the CRUD router. No database connection setup appears in the app.
- Project schema stores owner and members as ObjectIds with a User reference. Controller contains ownership/member checks and direct Mongoose operations, including population of owner/member references. No User model registration in this service was found, so populate resolution needs runtime characterization.
- No project tests were found.

### Task Service

- Entry point `src/app.ts` connects Mongoose, mounts `/api/tasks`, defines root health behavior and a generic error handler, and listens. Routes define authenticated create/list/get/update/delete and status/assignment patch operations.
- `TaskController` contains CRUD, project membership, assignment, and status logic alongside persistence access. The service includes local `Task` and `Project` Mongoose models.
- No task tests were found in the inspected tree, although package scripts declare Jest. Task app logs a Mongo connection failure and continues to listen, so listening does not establish database readiness.

### Chat Service

- `src/app.ts` creates an HTTP and WebSocket server, connects Mongo and Redis before listening, and exposes `GET /` and `GET /site-test`.
- `src/websocket/handlers.ts` parses `chat` and `request_history` messages, writes recent messages to Redis and Mongo, and broadcasts by comparing `ws.currentProject` with the message `projectId`.
- `Message` schema declares `senderId` and `projectId` as ObjectIds, `content`, and `createdAt`; indexes cover project/time and sender. Redis list entries expire after one day.
- Separate local-test files exist but use a different protocol path/handler and are not evidence that the production WebSocket contract works.
- No chat tests were found.

### Notification Service

- `src/app.ts` starts Express and answers `GET /` with a status string. Placeholder `routes`, `controllers`, `models`, and `services` files are present but do not provide a notification behavior in the inspected implementation.
- No notification tests or persistence/messaging implementation were found.

## 2. What was validated

- Inspected service source trees, package manifests, TypeScript configs, existing user tests, Dockerfile, Compose, PM2, and Nginx configuration. Follow-up verification for SW-001 is recorded below.
- Compared route mounts with proxy prefixes, JWT producer/consumer claims, task controller fields with task schema, and chat payload handling with the message schema.
- Architect review independently assessed the service boundaries and sequencing recommendations.
- SW-001 focused tests and TypeScript checks are recorded in the post-audit section. This does not prove Compose startup, database connectivity, or end-to-end proxy behavior.

## 3. What was not validated

- At audit time, no build/typecheck/test/runtime command had been run. During SW-001 follow-up, focused build/test/typecheck commands were run as recorded below. Compose startup, Mongo/Redis connection, HTTP request, OAuth flow, and WebSocket request remain unvalidated.
- JWT interoperability, authorization outcomes, database query behavior, shutdown behavior, Redis fallback, and Nginx routing were not exercised.
- Runtime behavior under production environment variables, multiple instances, dependency outage, or real mobile requests was not validated.
- No claim is made that listed endpoints are currently operational unless their runtime path is explicitly described as mounted in source.

## 4. Problems identified

### API, identity, and service boundaries

1. **Nginx upstream ports did not match service listeners:** at audit time PM2 set no per-app `PORT`, while the service defaults were 3001 (User), 3002 (Project), 3002 (Task), 3004 (Chat), and 3005 (Notification). Nginx targeted 5001–5005, so requests could not reach the apps. SW-001 now assigns per-service PM2 ports matching Nginx; runtime reachability remains unvalidated.
2. **JWT claim mismatch (resolved in SW-001):** User Service signs `userId`; Task middleware previously read `id`. Active source now resolves `userId` and retains legacy `id` support. Both services now require `JWT_SECRET` and reject the known placeholder class in production.
3. **Project routes are unavailable through the current app wiring:** `project-service/src/app.ts` does not mount `projectRoutes`. The route imports `../middleware/auth`, but that middleware file is absent in the service tree.
4. **Project dependencies are incomplete for the source:** Project model/controller use Mongoose, but the package manifest does not declare it. The route imports a missing auth middleware; no existing JWT implementation in that service was verified. Build outcome was not tested.
5. **Task model/controller mismatch:** Controller uses `project`, `createdBy`, and `priority`; the `Task` schema declares `projectId`, `assignedTo`, `status`, `dueDate`, and `createdAt`. Controller behavior therefore needs characterization before any schema/API reconciliation.
6. **Task queries a project-owned collection through a duplicate local model:** Task service defines its own Project model and checks membership against it. Project service does not currently expose an operational API or its own database wiring. Data ownership and source of truth are unclear.
7. **Proxy and client contracts are inconsistent:** Project paths are exposed under singular `/project/` at Nginx, while the Android client has been documented as requesting plural `/projects`; task paths include `/api/tasks` after Nginx strips `/task/`. Authentication headers and DTO compatibility need a joint contract decision.

### Security and input handling

7. **Resolved in SW-001:** User/Task no longer fall back to `your-secret-key`; they require `JWT_SECRET` and production rejects short or development/`your-` prefixed examples. Compose now propagates the configured shared secret. Rotation of any deployed known fallback secret still requires re-login.
8. Several handlers perform only truthy/type checks. User filters build regular expressions from request strings without escaping. Chat accepts JSON based on presence of a `type` property and does not establish sender identity, project authorization, or complete payload shape. All five apps call `cors()` without an explicit policy; no rate-limiting or security-header middleware was observed. This is a configuration gap in source, not a demonstrated exploit.
9. Project controller error responses may include raw error values; task handlers also serialize caught error details. Production information disclosure needs review.
10. Chat has no evident WebSocket authentication. `currentProject` is not set by the production connection/message handlers, yet broadcast delivery depends on it. History requests are based on client-supplied project identifiers.

### Persistence and cache

11. Chat client/demo payload uses `sender`, while the model requires `senderId`; the client uses a free-form project name while the model declares `projectId` as ObjectId. Directly passing the payload into `Message.create` is likely incompatible; no request was run to confirm.
12. Chat writes Redis before Mongo. A Mongo write failure can leave unpersisted data in the Redis history list. Cache hits suppress Mongo reads; Mongo fallback sorts on `timestamp`, but the schema declares `createdAt`.
13. Chat Redis/Mongo clients have no application timeout/fallback policy evident. Startup failure exits chat, and explicit signal-driven connection cleanup is absent.
14. User schema has a unique email declaration plus explicit email index, which appears redundant. `UserService` assigns `picture`, but the user interface/schema did not declare it at audit time; SW-001 added the field to the interface/schema to match existing assignment and test expectations.
15. Mongo connection lifecycle and readiness are inconsistent: user starts connection from app import and logs connection failure without preventing listen; task starts a connection in app setup; chat gates listen on successful Mongo/Redis; notification has no database connection. No common timeout, readiness, or graceful shutdown pattern exists.

### Type safety, tests, and operations

16. All inspected service build scripts and Docker compilation use `tsc --noCheck`, so the build command does not provide TypeScript correctness evidence. Service scripts/configs vary; package type declarations are inconsistent.
17. User has tests but the suite did not pass in follow-up: the Jest setup hook was moved to `setupFilesAfterEnv`, then one run lacked the native bcrypt binary because dependency install scripts were disabled; a UserService-only run timed out connecting to local MongoDB. Existing tests do not characterize task JWT interoperability, project/task/chat behavior, malformed input, or OAuth. Project/chat/notification have no meaningful tests; Task now has six unit-level JWT/config tests. Chat and notification test scripts still explicitly fail with “no test specified.”
18. **Compose configuration corrected in SW-001:** it now explicitly passes the shared JWT secret and Mongo/Redis URLs using Compose service hostnames. These settings have not been verified in a running Compose stack.
19. Compose has Mongo and Redis health checks only. There are no backend/Nginx health checks or explicit app readiness endpoints. PM2 process liveness is not dependency readiness.
20. Docker installs packages without lockfile-backed reproducibility. Root `.gitignore` excludes package lock files. Backend install scripts and Compose filename behavior need platform verification.
21. Root and backend documentation contain planned or stale claims (service docs, broad tests/CI, model relationships) that do not consistently match source.
22. `npm audit --omit=dev --package-lock=false` reports 4 production advisories for User (1 high, 3 critical) and 2 critical for Task, including MongoDB driver advisories. Suggested fixes include a Mongoose major upgrade; no dependency versions were changed in SW-001.

## 5. Regression risks

- Repairing project route wiring can expose previously unreachable APIs and requires deciding authentication middleware and token contract first.
- Changing JWT claims or removing fallback secrets can invalidate tokens or break existing task callers; retain response shape and characterize compatibility before rollout.
- Correcting task schema/controller fields can change stored document shape and API payloads. Do not rename/remove fields or migrate data without a compatibility and migration plan.
- Removing Task's local Project model or adding HTTP calls can change availability, latency, and authorization behavior. Project ownership and membership semantics must be agreed first.
- Chat payload, room selection, authentication, and history fixes affect the WebSocket protocol and persisted messages. Keep legacy clients/data in scope and add contract characterization before changing handlers.
- Adding cache, RabbitMQ, or outbox behavior before defining ownership and delivery semantics risks stale or duplicated notifications and additional failure modes.
- Moving Mongo startup out of module import and adding graceful shutdown can affect existing tests and PM2 lifecycle; cover those paths as part of a focused change.

## 6. Recommended improvements and sequencing

1. **Resolve working branch context:** the local `backend` branch was created from the provided workspace commit; no remote branch was available or changed.
2. **Establish P0 contract safety:** characterize JWT claim consumers and secret configuration; decide a backward-compatible token transition and fail-safe production configuration; wire Project routes only after its auth middleware/dependencies are explicit.
3. **Document exact HTTP and WebSocket contracts:** include external Nginx paths, auth, request/response shapes, persisted identifiers, and Android callers. Coordinate API changes with Android.
4. **Clarify data ownership:** define which service owns projects/tasks and how Task checks membership. Avoid direct collection duplication; choose HTTP for immediate authorization or a justified event/read model after project behavior exists.
5. **Create a type-check baseline per service:** remove `--noCheck` only with diagnostics and scoped fixes. Standardize build/typecheck/test scripts incrementally rather than applying one structure mechanically.
6. **Centralize input validation and safe errors:** validate request/environment/event payloads at boundaries, preserve existing response contracts where possible, and stop exposing raw internal errors.
7. **Improve persistence lifecycle and health:** define per-service Mongo URIs/ownership, explicit Compose environment wiring, connection timeouts, readiness, and graceful shutdown. Keep migration changes additive and non-destructive.
8. **Characterize and then repair chat:** authenticate the socket, validate messages and project access, align `senderId`/project identifiers, define cache consistency/fallback, and test multi-client room delivery and history.
9. **Define notification semantics before implementation:** no domain behavior currently exists to justify a specific notification event or persistence model.
10. **Adopt RabbitMQ only for a proven asynchronous flow:** architect review found no justified initial event flow yet. First define notification behavior and delivery guarantees; then pilot a versioned event with unique ID, correlation, bounded retry, DLQ, idempotent consumer, and shutdown handling. Consider outbox only where database commit and durable publication must be atomic.
11. **Add deterministic builds and operational checks:** lockfile-backed installs, meaningful QA coverage, health/readiness checks, and CI after the build/test commands are reliable.

## Agent reviews

- Architect Agent reviewed service boundaries and recommended contract/data ownership work before RabbitMQ or broad refactors.
- Backend Agent audited user, project, and task services.
- Database/Messaging/DevOps review audited chat, notification, and deployment/persistence configuration.
- QA Agent reviewed the initial report for evidence and regression claims; corrections were incorporated. The subsequent SW-001 implementation is separately tracked below.



## Post-audit implementation update — SW-001 (2026-12-28)

- Preserved User Service's issued `{ userId }` claim and public `{ token, user }` response. Task middleware now resolves `userId`, retains legacy `id` token support, validates identity and Bearer syntax, and pins verification to HS256.
- Removed active-source `your-secret-key` fallbacks. Both services require `JWT_SECRET`; production rejects short and development/`your-` sample secrets. Compose defaults `NODE_ENV` to production, and the local example sets development mode. Compose passes a shared secret and service-host Mongo/Redis URLs from `backend/.env`; safe setup guidance is in `backend/.env.example` and `backend/README.md`.
- PM2 now assigns User/Project/Task/Chat/Notification ports 5001/5002/5003/5004/5005, aligning current app listeners with Nginx and Compose.
- Added six Task authentication/configuration tests. `npm.cmd test` in `backend/task-service` passed (build still uses `--noCheck`). `npm.cmd run build` and `npx.cmd tsc --noEmit` passed in `backend/user-service`.
- `npx.cmd tsc --noEmit` in Task still fails on pre-existing TaskController/app typing and model mismatches; the JWT middleware diagnostic itself was cleared.
- The User Jest harness was corrected from `setupFiles` to `setupFilesAfterEnv`. The full suite still did not pass: one attempt hit missing native bcrypt binary (dependencies were installed with scripts disabled), and the UserService-only suite timed out connecting to unavailable local MongoDB.
- User schema typing/persistence was aligned with existing `picture` assignment and tests; `getUserById` now accepts the ObjectId value already used by its existing test.
- `npm audit --omit=dev --package-lock=false` reports 4 production advisories in User (1 high, 3 critical) and 2 critical in Task, including MongoDB driver advisories. Fix recommendations include a Mongoose major upgrade; dependency remediation remains open for a Database/Backend-reviewed follow-up.
- Architect reviewed the port mapping and approved the additive PM2 configuration change. Security reviewed JWT compatibility and the secret transition policy. QA reviewed the code and runtime evidence; the report qualifies the Task `404` as reaching project lookup rather than proving membership logic.
- Compose stack is running with a generated local JWT key stored in ignored `backend/.env`. GET `/`, `/user/`, `/project/`, `/chat/`, and `/notification/` returned 200 through Nginx. GET `/task/api/tasks` returned 401 without a token. A temporary user registered through `/user/auth/register`, received a JWT, and reached the protected Task route's project lookup (`404` for a deliberately nonexistent but valid ObjectId project); the temporary user was removed with the same JWT (`204`). The live request proves the User-issued token passed Task auth middleware; the unit test proves `userId` maps to `req.user.id`. Neither check validates full task CRUD or project membership behavior.
- MongoDB and Redis containers reported healthy; all five PM2 services came online in logs. Project API remains health-only/unmounted. No destructive migration or remote branch change was performed.
