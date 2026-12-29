# Project Structure Diagram - Solid Waffle Backend

```mermaid
%%{init: {'theme': 'base', 'themeVariables': { 'primaryColor': '#f8f9fa', 'primaryBorderColor': '#6c757d', 'secondaryColor': '#e9ecef', 'tertiaryColor': '#dee2e6', 'fontFamily': 'sans-serif' }}}%%

graph TD
    %% Root Level
    backend[Backend Root<br/>C:\\solid-waffle\\backend\\]
    docker_compose[docker-compose.yml]
    dockerfile[Dockerfile]
    nginx_conf[nginx.conf]
    ecosystem[ecosystem.config.cjs]
    start_bat[start.bat]
    start_sh[start.sh]
    install_bat[installBackend.bat]
    env_example[.env.example]
    readme[README.md]

    %% Services
    user_service[user-service]
    project_service[project-service]
    task_service[task-service]
    chat_service[chat-service]
    notification_service[notification-service]

    %% Database & Infrastructure
    mongo[MongoDB]
    redis[Redis]
    nginx[Nginx Reverse Proxy]

    %% Connections
    backend --> docker_compose
    backend --> dockerfile
    backend --> nginx_conf
    backend --> ecosystem
    backend --> start_bat
    backend --> start_sh
    backend --> install_bat
    backend --> env_example
    backend --> readme

    docker_compose -->|orchestrates| mongo
    docker_compose -->|orchestrates| redis
    docker_compose -->|orchestrates| backend_service[backend]
    docker_compose -->|orchestrates| nginx

    nginx -->|routes traffic| backend_service

    backend_service -->|contains| user_service
    backend_service -->|contains| project_service
    backend_service -->|contains| task_service
    backend_service -->|contains| chat_service
    backend_service -->|contains| notification_service

    %% Database connections
    user_service -->|USER_MONGODB_URI| mongo
    task_service -->|TASK_MONGODB_URI| mongo
    chat_service -->|CHAT_MONGO_URI| mongo
    project_service -->|PROJECT_MONGODB_URI| mongo
    chat_service -->|CHAT_REDIS_URL| redis

    %% Style classes
    classDef root fill:#e3f2fd,stroke:#1976d2,stroke-width:2px
    classDef service fill:#f3e5f5,stroke:#8e24aa,stroke-width:2px
    classDef infra fill:#e8f5e9,stroke:#388e3c,stroke-width:2px
    classDef config fill:#fff3e0,stroke:#f57c00,stroke-width:2px

    class backend,start_bat,start_sh,install_bat,env_example,readme root
    class user_service,project_service,task_service,chat_service,notification_service service
    class mongo,redis,nginx infra
    class docker_compose,dockerfile,nginx_conf,ecosystem config
```

**Project Architecture Overview**

```
Solid Waffle Backend Structure
├── Docker Environment (docker-compose.yml + Dockerfile)
│   ├── Services: backend, nginx, mongo, redis
│   └── Environment variables from .env file
│
├── Nginx Reverse Proxy (port 5000 → backend)
│   └── Configuration from nginx.conf
│
├── 5 Node.js Services
│   ├── user-service (PORT 3000)
│   ├── project-service
│   ├── task-service
│   ├── chat-service (WebSocket + Redis)
│   └── notification-service
│
├── Databases
│   ├── MongoDB (user, task, project, chat databases)
│   └── Redis (chat sessions, caching)
│
├── Configuration
│   ├── .env (production secrets & settings)
│   ├── .env.example (template)
│   ├── ecosystem.config.cjs (PM2 process manager)
│
└── Automation Scripts
    ├── start.bat - Starts Docker containers
    ├── start.sh - Alternative start script
    └── installBackend.bat - Installs dependencies & builds TypeScript
```

**Key Flows:**
1. **Development Start**: `installBackend.bat` → `start.bat` → Docker compose launches all services
2. **Service Communication**: Nginx routes external requests → Backend services → MongoDB/Redis
3. **Environment Config**: Each service reads from its `.env` file (based on `.env.example`)