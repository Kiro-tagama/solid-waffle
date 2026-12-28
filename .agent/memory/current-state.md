# Current State

**Snapshot:** 2026-12-28, local branch `backend` based on `00bc25d`. No remote branch changed. SW-AUDIT-001, SW-001, SW-014, and SW-015 are complete. Local Compose is running at `http://localhost:5000` for frontend checks.

## Implemented and verified

- User, Project, Task, Chat, and Notification run under PM2 ports 5001–5005 behind Nginx port 5000.
- User JWT `{ userId }` and legacy Task/Project `{ id }` compatibility use HS256 and shared `JWT_SECRET`.
- Project CRUD is mounted and authenticated; owner/member authorization is enforced. `/projects` and `/project/...` both route to Project Service.
- Task routes are authenticated and check project access via Project Service HTTP. Task schema/controller fields and Express handler binding are aligned.
- Chat WebSocket supports the existing UI's string room ID and display-name contract; Redis/Mongo persistence and room broadcast were exercised.
- All five services emit structured HTTP request/response logs with IDs, duration and redaction. Chat also logs WebSocket frames.
- Route map: [project-url-map.md](../../.agents/reports/project-url-map.md). Full audit: [backend-audit.md](../../.agents/reports/backend-audit.md).

## Validation

- Full-stack `backend/tests/route-smoke.mjs`: 32 checks passed against Compose, including User, Project, Task, Chat HTTP, Chat WebSocket, member access and forbidden-owner cases.
- Backend tests: User 16, Project 2, Task 9, Chat 2, Notification 2 passed. All five `npx tsc --noEmit` checks passed.
- Android `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest`, and `:app:assembleDebug` passed.
- User Jest ran in the backend container because host bcrypt native binding and host MongoDB are unavailable.

## Remaining limits and next work

- Google OAuth requires provider credentials. Notification currently implements only health; no delivery contract exists.
- Chat remains unauthenticated as in the existing demo; access hardening needs a separate contract decision.
- Build scripts still use TypeScript `--noCheck` for emit; strict typecheck succeeds currently but build does not enforce it.
- Dependency audit advisories remain. Broader phases for shared validation/error conventions, resilient Redis, RabbitMQ/outbox, CI/CD, and production observability are open.
- See `.agent/tasks/backlog.md`; do not describe RabbitMQ, migrations, CI, or AI integration as implemented.
