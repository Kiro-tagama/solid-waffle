# Backend Automation Scripts - Solid Waffle

## start.bat

**Location:** `C:\Users\rodri\orca\workspaces\solid-waffle\backend\start.bat`

**Purpose:** Starts the entire backend infrastructure using Docker Compose.

**What it does:**
1. Runs `docker compose -f backend\docker-compose.yml up --build -d`
2. Builds Docker images if needed (or uses cached layers)
3. Starts all services in detached mode
4. Verifies successful startup (exits with error if fails)
5. Outputs confirmation message: "Solid Waffle backend started behind Nginx on port 5000."

**When to use:**
- Initial setup of the development environment
- After making changes to Docker configuration
- When services need to be restarted
- Before running tests or development

**Manual equivalent commands:**
```powershell
cd C:\Users\rodri\orca\workspaces\solid-waffle\backend
docker compose -f backend\docker-compose.yml up --build -d
```

---

## start.sh

**Location:** `C:\Users\rodri\orca\waffle\backend\start.sh`

**Purpose:** Alternative startup script using Docker Compose (shell version).

**What it does:**
1. Changes to the `backend` directory
2. Runs `docker compose up -d`
3. Changes back to the original directory
4. Outputs "Backend Started"

**Note:** The script has commented-out lines for installing npm dependencies for each service. These are typically run once via `installBackend.bat`.

**When to use:**
- Unix/Linux/Mac environments
- When preferring shell scripts over Windows batch files
- Quick restart without rebuilding

**Manual equivalent commands:**
```bash
cd backend
docker compose up -d
cd ..
```

---

## installBackend.bat

**Location:** `C:\Users\rodri\orca\workspaces\solid-waffle\backend\backend\installBackend.bat`

**Purpose:** Installs npm dependencies and builds TypeScript for all services.

**What it does:**
1. Runs `npm install` at the root backend level
2. Iterates through all services: `user-service`, `project-service`, `task-service`, `chat-service`, `notification-service`
3. For each service:
   - Changes to service directory (`pushd "%%s"`)
   - Runs `npm install` to install dependencies
   - Runs `npx tsc --noCheck --rootDir src --outDir dist` to compile TypeScript
   - Returns to parent directory (`popd`)
4. Outputs confirmation: "Backend dependencies installed and built. Run start.bat from the repository root."

**When to use:**
- First time setting up the project
- After adding new npm dependencies
- When service code changes don't require full rebuild
- Before starting services for the first time

**Manual equivalent commands:**
```batch
cd backend
npm install
cd user-service
npm install
npx tsc --noCheck --rootDir src --outDir dist
cd ..
cd project-service
npm install
npx tsc --noCheck --rootDir src --outDir dist
cd ..
:: repeat for task-service, chat-service, notification-service
```

---

## Environment Setup

### .env vs .env.example

- **`.env`** (created in user-service): Contains actual configuration values
  - `NODE_ENV=development`
  - `JWT_SECRET=IGvH2MK5TnncsFuX5av1LzRvkwu/tN5I4O7DeCll7frACdYrhKPwHAb055JzCLSS`
  - Database connection strings
  - Service URLs

- **`.env.example`**: Template file with placeholder values
  - Used for documentation and deployment
  - Should NOT contain real secrets
  - Commit to version control

**Important:** The `.env` file must exist and contain valid values for the services to start. The docker-compose.yml references these environment variables.

---

## Service Ports and Connections

| Service | Port | Dependencies |
|---------|------|--------------|
| user-service | 3000 | MongoDB (user-service) |
| project-service | 5000 | MongoDB (project-service) |
| task-service | 5002 | MongoDB (task-service) |
| chat-service | 5003/5004 | MongoDB + Redis |
| notification-service | 5005 | (configurable) |
| Nginx | 5000 (external) | Routes to backend services |
| MongoDB | 27017 | All services |
| Redis | 6379 | chat-service |

---

## Development Workflow

1. **First time setup:**
   ```batch
   installBackend.bat    # Install deps and build
   start.bat             # Start Docker containers
   ```

2. **Daily development:**
   ```batch
   start.bat             # Start/stop services as needed
   ```

3. **Adding new dependencies:**
   ```batch
   installBackend.bat    # Reinstall and rebuild affected services
   ```

4. **Stopping services:**
   ```batch
   docker compose down   # Stop and remove containers
   ```

5. **Viewing logs:**
   ```batch
   docker compose logs -f    # Follow logs from all services
   docker compose logs user-service  # Service-specific logs
   ```