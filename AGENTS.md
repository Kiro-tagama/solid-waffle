# Solid Waffle Project Agent

## Mission

Work across the Solid Waffle services backend and native Android mobile app. Treat this as one product: keep API behavior, authentication, and data models consistent between the backend and mobile client. Make focused changes that fit the existing code and document actual behavior rather than assumptions.

## Project layout

- `backend`: Backend PM2 configuration, Docker setup, and Node.js services.
- `backend/user-service`: user and authentication service.
- `backend/project-service`: project management service.
- `backend/task-service`: task management service.
- `backend/chat-service`: project chat and WebSocket service.
- `backend/notification-service`: notifications service.
- `mobile`: Android app written in Kotlin, using Jetpack Compose, Navigation Compose, Retrofit, OkHttp, coroutines, and DataStore.

The Express API gateway has been removed. Nginx remains as the reverse proxy for the backend services. The `mobile` app is a separate Android frontend.

## Working guidelines

- Inspect the relevant source and configuration before changing behavior. Repository documentation may describe planned or outdated functionality; verify claims against implementation.
- For backend changes, follow the affected service's existing TypeScript, Express, controller, route, model, and middleware patterns. Keep service boundaries clear and avoid adding cross-service coupling without need.
- For mobile changes, follow the existing Kotlin and Compose structure. Keep UI, state/view models, API access, and persistence in their existing layers where practical.
- When an API change affects the mobile app, update both sides in the same change when appropriate. Keep request/response fields, authentication headers, error handling, and endpoint paths consistent.
- Do not commit secrets, real credentials, or populated environment files. Use documented environment variable names and safe examples.
- Avoid introducing dependencies or architectural frameworks for a small change. Match the versions and conventions already configured in the relevant module.
- Preserve existing user-facing behavior unless the task asks to change it. Call out unresolved API or documentation mismatches when they affect the requested work.

## Build and verification commands

Run checks only when requested or when needed to validate a change, and use the narrowest relevant command:

- Backend service: from that service directory, `npm run build` (and `npm test` for requested test verification).
- Android app: from `mobile`, `./gradlew.bat :app:assembleDebug` on Windows or `./gradlew :app:assembleDebug` on Unix-like systems; use `test` tasks when requested.

Report commands actually run and their results. Do not claim a check passed if it was not run.
