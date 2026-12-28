# Known Issues

All findings below are from source/configuration inspection on 2026-12-28. They have not been runtime or build validated in this audit.

## Critical contract/availability risks

1. **JWT identity mismatch:** user service signs `{ userId }`; task middleware reads `decoded.id`. Protected task handlers can receive an undefined identity. See `backend/user-service/src/controllers/authController.ts` and `backend/task-service/src/middleware/auth.ts`.
2. **Project API not mounted:** `project-service/src/app.ts` does not import/mount the CRUD router. The router references `../middleware/auth`; verify that source file exists and dependencies are declared before treating routes as operational. Mobile also requests plural `/projects`, while Nginx maps singular `/project/`.
3. **Task data model/controller mismatch:** controller accesses fields such as project/creator/priority while the task model defines projectId/status/dueDate. Auth and persistence behavior need tests before reconciliation.
4. **Android profile/logout incomplete:** `AuthViewModel` has TODO implementations for refresh/logout while `ProfileScreen` invokes them. Startup and error routing need characterization.

## Security and environment

- User service and task middleware contain a fallback JWT secret `your-secret-key`; production must not silently rely on it.
- Android API base URL is hard-coded to a LAN IP in `ApiClient.kt`; Android manifest allows cleartext traffic.
- Google OAuth callback is present in backend, but the Android OAuth button currently navigates within the login flow instead of completing browser/deep-link token exchange. GitHub OAuth is not observed.
- Chat WebSocket message validation, authentication, and room selection need review; audit found no evident code setting the selected project room.

## Build, tests, and operations

- Service build scripts and Dockerfile use TypeScript `--noCheck`; type correctness is not verified.
- Only user service has substantive Jest/Supertest tests in the inspected tree; task test script has no discovered test files; project/chat/notification scripts are absent or placeholder-failing.
- Root README claims service READMEs, CI/CD, and broad test coverage not present in the file inventory. Mobile README is effectively empty; backend README documents the current PM2 topology.
- No `.github` workflows were present.
- Compose has Mongo/Redis health checks but no backend/Nginx health checks.
- `backend/installBackend.sh` runs default `docker compose up -d` from backend while the checked-in compose file is named `docker-compose.yml`; verify platform Compose behavior and align the script.
- Root `.gitignore` ignores package-lock/yarn lock files, so dependency installs are not currently lockfile-reproducible.
- `backend/database.md` describes shared model fields/relations that differ from service source models; use as historical context, not source of truth.

## Scope note

RabbitMQ, observability/tracing, FCM, Room/offline synchronization, cloud deployment, and product AI integration are not evidenced as implemented in the inspected repository.
