# Solid Waffle Backend

The backend contains five TypeScript services. PM2 starts and supervises them from the backend directory inside one backend application container. Nginx is the public reverse proxy; MongoDB and Redis run as supporting containers.

## Start

From the repository root:

```bash
docker compose -f backend/docker-compose.yml up --build -d
```

The Nginx entrypoint is `http://localhost:5000`. It routes the `/user/`, `/project/`, `/task/`, `/chat/`, and `/notification/` prefixes to the matching service. The services also listen internally on ports 5001 through 5005.

On Windows, run `start.bat` from the repository root.

## Manage

```bash
# Follow PM2 and service output
docker compose -f backend/docker-compose.yml logs -f backend

# Stop the stack (named database volumes are retained)
docker compose -f backend/docker-compose.yml down
```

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

MongoDB and Redis service URLs are set in `ecosystem.config.cjs` for the backend container network. To add credentials or other deployment-specific values, provide environment variables through the Compose configuration or an environment file; do not commit secrets.
