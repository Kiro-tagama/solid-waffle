# Active Sprint — Sprint 0: Baseline and Contract Safety

**Status:** proposed by initial audit; no product implementation started. **Goal:** establish characterization and resolve the highest-risk auth, project availability, and Android session behaviors without broad refactoring.

## SW-001 — Characterize JWT identity and secret configuration

- **Problem:** user service emits JWT `{ userId }`; task middleware reads `id`. Both sides have a fallback secret.
- **Solution:** first add regression characterization for issued claims and protected task identity; agree on compatible claim handling and required production secret behavior. Make the smallest coordinated fix after evidence.
- **Owner:** Backend. **Collaborators:** Security, QA.
- **Dependencies:** inspect current tests and middleware/controller expectations.
- **Files:** `backend/user-service/src/controllers/authController.ts`, `backend/user-service/src/middleware/auth.ts`, `backend/task-service/src/middleware/auth.ts`, affected tests/config.
- **Acceptance:** valid user token yields the intended identity in protected task flow; invalid/missing token is rejected; production configuration cannot silently use a known fallback; user endpoints retain documented response shape.
- **Checks:** focused user/task tests, then service builds with type checking once baseline is available.
- **Status:** proposed.

## SW-002 — Restore/define project API runtime wiring

- **Problem:** project router is defined but not mounted; project auth middleware/dependency assumptions are unresolved.
- **Solution:** audit exact files/dependencies and current model/controller behavior, then wire the existing intended routes with tests while preserving their payloads.
- **Owner:** Backend. **Collaborators:** Architect, QA, Security.
- **Dependencies:** SW-004 contract inventory; no schema rewrite in this task.
- **Files:** `backend/project-service/src/app.ts`, `src/routes/projectRoutes.ts`, controller/model, package manifest, auth middleware if present.
- **Acceptance:** existing intended routes are reachable through service and proxy; protected routes enforce identity; happy paths and unauthorized behavior have regression tests; project service persistence choice is explicit.
- **Checks:** project service build and focused integration tests.
- **Status:** proposed.

## SW-003 — Characterize Android auth session actions

- **Problem:** profile refresh/logout are TODO paths invoked by Profile UI; startup error handling can make navigation decisions without a usable profile.
- **Solution:** inspect state transitions and add tests around refresh, logout, startup, and API failure; implement expected existing user flow without changing backend contract.
- **Owner:** Android Mobile. **Collaborators:** QA, Security.
- **Dependencies:** SW-001 only if token behavior changes.
- **Files:** `mobile/app/src/main/java/com/example/solidwaffleapp/ui/viewmodels/AuthViewModel.kt`, `data/repository/AuthRepository.kt`, `data/store/UserSessionStore.kt`, profile/navigation UI, tests.
- **Acceptance:** refresh uses stored Bearer token and has explicit outcomes; logout clears stored session and navigates predictably; network/server errors do not masquerade as a valid session; meaningful tests cover state and persistence boundaries.
- **Checks:** targeted Android tests and app compile.
- **Status:** proposed.

## SW-004 — Joint project/task contract map

- **Problem:** Android declares `/projects` while Nginx exposes `/project/`; task service mounts `/api/tasks` behind stripped `/task/`; project calls lack auth headers; model field shapes may differ.
- **Solution:** record actual route/payloads and consumers, then propose one compatible contract before changing either side.
- **Owner:** Architect. **Collaborators:** Backend, Android, QA.
- **Dependencies:** SW-002 source audit.
- **Files:** project/task route/controller/model files, `backend/nginx.conf`, Android `ApiService.kt` and DTOs.
- **Acceptance:** endpoint map has exact external paths, methods, auth and request/response shapes; mismatch decisions and compatibility strategy are documented; no silent API changes.
- **Checks:** contract tests to be specified with implementation task.
- **Status:** proposed.

## Sprint exit criteria

- Each accepted task has a reviewed diff and exact validation evidence.
- API and JWT compatibility is documented; schema changes are deferred unless necessary and migration-safe.
- Unfinished work remains active and unvalidated; no roadmap item is represented as delivered.
