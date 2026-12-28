# Known Issues and Limits

**Updated:** 2026-12-28 after SW-015 runtime verification.

## Resolved in this work

- User-issued `{ userId }` JWTs now work through Project and Task services; HS256 and shared secret are configured.
- Project CRUD is mounted behind JWT auth, Project Mongo connection is configured, and owner/member access checks are runtime-tested.
- Nginx aliases `/projects` to Project Service; Android Project Retrofit methods send Authorization.
- Task fields and controller behavior are aligned. Cross-service project ownership/member checks use Project HTTP.
- Chat page URL, room key, sender display name, history and message persistence/broadcast work with the existing free-form chat contract.
- Per-service HTTP logs redact secret fields. Chat WebSocket frame logs are present.

## Remaining risks

- Chat remains unauthenticated and lets clients provide sender names; a secure identity contract is not implemented.
- Google OAuth cannot be verified without provider credentials. GitHub OAuth is not mounted.
- Notification currently exposes health only. Delivery behavior is undefined and intentionally not fabricated.
- TypeScript build scripts use `--noCheck`; explicit `npx tsc --noEmit` passed for all five services, but emit builds do not enforce type checks.
- `npm install` reported advisories in User, Project, and Task dependency trees (including critical items in User/Task). Review `npm audit` per service before production; no major dependency upgrades were applied.
- Logs are bounded and redact common secret field names but include nonsecret request/response values. Treat log storage and access as sensitive.
- Android keeps its existing hard-coded LAN base URL, and Android cleartext traffic policy remains as audited.
- Compose has Mongo/Redis health checks; dedicated backend/Nginx readiness probes, CI, migration process, RabbitMQ/outbox, and distributed production observability remain open.
- User Jest requires Docker for bcrypt and Mongo in this environment; host execution fails because native bcrypt binding and local Mongo host endpoint are unavailable.

## Scope

The complete initial audit remains at [backend-audit.md](../../.agents/reports/backend-audit.md). RabbitMQ, cloud deployment, FCM, AI integration, and production-grade telemetry are not implemented.
