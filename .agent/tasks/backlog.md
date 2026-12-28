# Backlog

Prioritized from the initial source audit; items are proposals until moved to active and accepted.

| Priority | ID | Objective | Primary role | State |
|---|---|---|---|---|
| P0 | SW-001 | Characterize and align JWT claim/secret handling across user and task services | Backend + Security + QA | Completed; see completed.md |
| P0 | SW-002 | Make project service route/auth/persistence wiring explicit and test its public behavior | Backend + Architect + QA | Completed in SW-015 |
| P0 | SW-003 | Resolve Android profile refresh/logout behavior and test auth session flows | Android + QA | Proposed |
| P1 | SW-004 | Define project/task API contract and align Nginx, services, DTOs, and Android auth | Backend + Android + Architect | Completed in SW-015 |
| P1 | SW-005 | Characterize task model/controller authorization and persistence fields before reconciliation | Backend + Database + QA | Completed in SW-015 |
| P1 | SW-006 | Replace hard-coded Android API environment and review release transport policy | Android + Security | Proposed |
| P1 | SW-007 | Validate chat authentication, room selection, payload validation, and persistence behavior | Backend + Security + Database + QA | Partially completed: runtime contract fixed; auth/security follow-up open |
| P1 | SW-008 | Establish real TypeScript type-check build and baseline diagnostics per service | Backend + QA | Proposed |
| P2 | SW-009 | Correct setup/docs, deterministic dependency installation, and Compose health/readiness | DevOps + Documentation | Proposed |
| P2 | SW-010 | Establish CI after deterministic build/test commands are agreed | DevOps + QA | Proposed |
| P2 | SW-011 | Define notification service scope and first real contract | Architect + Backend + Documentation | Proposed |
| P1 | SW-013 | Resolve production npm audit advisories in User and Task without unreviewed Mongoose major changes | Database + Backend + Security + QA | Proposed |
| P3 | SW-012 | Assess RabbitMQ pilot, observability, cloud, and AI use cases | Messaging + DevOps + Architect + AI | Roadmap |
| P1 | SW-014 | Map all project URLs and mounted API routes | Orchestrator + Documentation | Completed |
| P0 | SW-015 | Restore and verify existing API routes and cross-service flows | Orchestrator + Backend + Android + QA | Completed |
