# Solid Waffle Backend

The backend contains five TypeScript services. PM2 starts and supervises them from the backend directory inside one backend application container. Nginx is the public reverse proxy; MongoDB and Redis run as supporting containers.

## Start

From the repository root:

```bash
docker compose -f backend/docker-compose.yml up --build -d
```

The Nginx entrypoint is `http://localhost:5000`. It routes the `/user/`, `/project/`, `/task/`, `/chat/`, and `/notification/` prefixes to the matching service. The services also listen internally on ports 5001 through 5005.

See the [complete URL map](../.agents/reports/project-url-map.md) for public and internal URLs, Android Retrofit calls, mounted routes, declared-but-unavailable Project routes, and runtime probe results.

On Windows, run `start.bat` from the repository root.

## Manage

```bash
# Follow PM2 and service output
docker compose -f backend/docker-compose.yml logs -f backend

# Stop the stack (named database volumes are retained)
docker compose -f backend/docker-compose.yml down
```

## API request logs

All five services append one JSON record per completed HTTP request to `backend/logs/api-<service>.jsonl`; Docker mounts this directory so the files remain available on the host. The same records are also sent to container stdout. Each record includes method, path/query, status, duration, request ID, request body, and response body. Passwords, JWTs, cookies, secrets, and API keys are redacted; logged bodies are capped at 16 KB. Pass `X-Request-Id` to correlate calls across services. Follow container output with `docker compose -f backend/docker-compose.yml logs -f backend`. Chat WebSocket connections and incoming/outgoing frames continue to emit structured stdout records.

Run `node backend/tests/route-smoke.mjs` from the repository root while Compose is running to exercise the public HTTP routes and Chat WebSocket flow end to end.

PM2 restarts a service if it exits. `ecosystem.config.cjs` lists the managed services and their ports. The container installs each service's dependencies and compiles its TypeScript into `dist` before PM2 starts `dist/app.js`. The build scripts use TypeScript's `--noCheck` emit mode because existing type errors are present in project and task service sources.

## Services

| Service | Internal port | Responsibility |
| --- | ---: | --- |
| User | 5001 | Authentication and user management |
| Project | 5002 | Project management |
| Task | 5003 | Task management |
| Chat | 5004 | WebSocket chat; uses MongoDB and Redis |
| Notification | 5005 | Notifications |

The former Express API gateway has been removed. Nginx remains as a reverse proxy and routes requests to these services; it does not implement application APIs or authentication.

## Configuration

For local Compose startup, copy `backend/.env.example` to `backend/.env`. The local example uses development mode and a development-only JWT key. Production defaults to `NODE_ENV=production`; set a random `JWT_SECRET` of at least 32 characters before deployment. Production startup rejects development-prefixed, `your-` prefixed, and short secrets. Compose passes the shared JWT secret to User and Task and gives each MongoDB/Redis client the Compose service hostname. Do not commit `.env` or real credentials.
