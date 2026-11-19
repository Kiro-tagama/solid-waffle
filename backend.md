# Backend Overview

The backend has five TypeScript services supervised by PM2 in a single backend application container. Nginx is the public reverse proxy on port 5000. MongoDB and Redis run as supporting containers.

## Start the backend

From the repository root:

```bash
docker compose -f backend/docker-compose.yml up --build -d
```

On Windows, `start.bat` runs the same command. Nginx routes these prefixes to their respective services:

- `http://localhost:5000/user/`
- `http://localhost:5000/project/`
- `http://localhost:5000/task/`
- `http://localhost:5000/chat/` (WebSocket connections supported)
- `http://localhost:5000/notification/`

PM2 configuration and backend runtime files live under `backend/`. To view service logs or stop the stack:

```bash
docker compose -f backend/docker-compose.yml logs -f backend
docker compose -f backend/docker-compose.yml down
```

The API gateway has been removed. Nginx handles reverse proxying only; each service remains responsible for its own API behavior.
