# Project Context

**Status:** initial repository audit, 2026-12-28. Findings are source inspection only unless marked otherwise.

Solid Waffle is a project/task management product with a Kotlin Android client and a Node.js/TypeScript backend. The repository currently contains five service directories: user/auth, project, task, chat, and notification. Runtime infrastructure is Docker Compose with a single Node 22 backend container running all five processes under PM2, Nginx as the public reverse proxy, and MongoDB/Redis containers.

The mobile app is a single Android `:app` module using Jetpack Compose, Navigation Compose, Retrofit/Gson, OkHttp, coroutines, and Preferences DataStore. Login/register are connected to the user service. Home and task screens currently include mock data; project/task integration is incomplete.

Product direction includes secure auth, project/task collaboration, real-time chat, and notifications. RabbitMQ, OAuth completion on Android, CI/CD, observability, and AI integration are roadmap ideas, not established capabilities in the inspected repository.

See [architecture.md](architecture.md), [integration-contracts.md](integration-contracts.md), and [current-state.md](current-state.md) for implementation findings and limits.
