# Completed Tasks

## SW-AUDIT-000 — Initial audit and multi-agent foundation

- **Status:** completed for audit/documentation scope on 2026-12-28.
- **Owner:** Orchestrator; read-only audit collaborators: Backend, Android Mobile, Infrastructure & DevOps.
- **Result:** inspected repository inventory, core runtime/build config, user/project/task/chat/notification app entry points, Android API/session/navigation files, existing tests, and project docs. Created role briefs, operating workflow, evidence-based memory, known issues, contracts, templates, backlog, and a proposed first Sprint.
- **Files:** `.agent/**` only.
- **Validation:** source inspection and agent read-only reports. No builds, tests, container startup, or device validation were run.
- **Limit:** this does not establish that current services compile or run; all product fixes are still pending.

## SW-AUDIT-001 — Full Backend Foundation Audit

- **Status:** completed 2026-12-28.
- **Owner:** Orchestrator. **Collaborators:** Architect, Backend, Database, Messaging, DevOps, Security, QA, Documentation.
- **Result:** created `.agents/reports/backend-audit.md`, updated project memory, and completed read-only audits of all five services and runtime configuration. Architect and QA reviewed the report.
- **Validation:** source/config review, then SW-001 follow-up checks and running Compose HTTP probes. Exact limits/results are in the report.
- **Branch:** local `backend` created from `00bc25d`; no remote mutation.
- **Limit:** phases 1–7 and remaining backlog tasks are not complete.

## SW-001 — Align User and Task JWT identity and runtime ports

- **Status:** completed 2026-12-28.
- **Owner:** Orchestrator/Backend. **Collaborators:** Architect, Security, QA.
- **Result:** preserved User `{userId}` tokens and responses; Task accepts canonical `userId` and legacy `id`, validates Bearer/identity, pins HS256, and requires configured JWT secret. Compose passes the secret and service-host URLs; PM2 ports align with Nginx. Added six Task auth/config tests and fixed User test setup ordering, picture typing/schema, and ObjectId parameter typing.
- **Validation:** Task `npm.cmd test` passed 6 tests; User `npm.cmd run build` and `npx.cmd tsc --noEmit` passed. User integration tests remain blocked by unavailable bcrypt native module and local MongoDB. Task strict typecheck still has existing controller/model/app errors. Compose was started; proxy health and a temporary User-token-to-Task-auth probe passed. QA reviewed implementation and evidence.
- **Security:** npm audit found 4 production advisories in User (1 high, 3 critical) and 2 critical in Task. Mongoose-version remediation remains open.
- **Limit:** Task membership/CRUD behavior and production Compose secret handling were not fully tested.

## SW-014 — Map project URLs and mounted API routes

- **Status:** completed 2026-12-28.
- **Owner:** Orchestrator. **Collaborators:** documentation follow-up; source map cross-checked against runtime probes.
- **Result:** created `.agents/reports/project-url-map.md` and linked it from `backend/README.md`. Mapped Nginx prefix rewriting, internal service ports, every mounted backend HTTP route, declared-but-unmounted Project routes, Chat WebSocket URL, Android Retrofit URLs, and route/auth status.
- **Validation:** source inspection of Express mounts, Nginx, and Retrofit; local runtime probe results included from SW-001. No code or API behavior was changed for this task.
- **Key mismatch:** Android calls `/projects`, while Nginx proxies `/project/`; Project CRUD routes are not mounted and currently only health at `/project/` responds.

## SW-015 — Restore and verify declared API routes

- **Status:** completed 2026-12-28.
- **Owner:** Orchestrator. **Collaborators:** Backend Agent (Project Service), Architect review, QA review, Android Mobile.
- **Result:** mounted and authenticated Project CRUD; added Nginx `/projects` aliases and Android auth headers; routed Task project/membership checks through Project Service HTTP; aligned Task schema fields and bound Express handlers; aligned Chat persistence with the existing free-form room/name WebSocket protocol; added structured request/response logging across all five services and WebSocket frame logging for Chat; added `backend/tests/route-smoke.mjs`.
- **Validation:** 32 full-stack smoke checks passed through local Compose, including mounted HTTP routes, both Project aliases, and Chat WebSocket history/send. User Jest passed 16 tests in Docker; Project 2, Task 9, Chat 2, Notification 2 tests passed; all five service typechecks passed. Android unit tests, connected instrumentation tests, and debug assemble passed. Docker services remain running.
- **Limits:** Google OAuth requires provider credentials. Notification has only health because no notification domain API exists. The Chat demo remains unauthenticated as before. Existing dependency audit advisories and broad foundation phases remain open.
