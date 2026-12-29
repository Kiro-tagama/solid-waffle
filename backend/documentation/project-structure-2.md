# SOLID WAFFLE
## Backend Architecture & Technical Documentation

# Container Architecture

O segundo nível apresenta os principais containers da aplicação e suas relações.

A organização segue três camadas:

1. Entrada e roteamento.
2. Processamento de negócio.
3. Persistência de dados.

## Backend Architecture Diagram

```mermaid
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#172554','primaryTextColor':'#ffffff','primaryBorderColor':'#3b82f6','lineColor':'#64748b','secondaryColor':'#312e81','tertiaryColor':'#e0f2fe','fontFamily':'Inter, sans-serif'}}}%%

C4Container
    title SOLID WAFFLE | Backend Container Architecture

    UpdateLayoutConfig($c4ShapeInRow="3", $c4BoundaryInRow="1")

    Person(user, "Platform User", "Usuário da plataforma")

    System_Boundary(sw, "SOLID WAFFLE PLATFORM") {

        Container(nginx, "API Gateway", "Nginx", "Reverse proxy e roteamento HTTP/HTTPS")

        Boundary(services, "APPLICATION LAYER") {
            Container(userSvc, "User Service", "Node.js", "Gerenciamento de usuários")
            Container(projectSvc, "Project Service", "Node.js", "Gerenciamento de projetos")
            Container(taskSvc, "Task Service", "Node.js", "Gerenciamento de tarefas")
            Container(chatSvc, "Chat Service", "Node.js", "Comunicação e mensagens")
            Container(notifySvc, "Notification Service", "Node.js", "Gerenciamento de notificações")
        }

        Boundary(data, "DATA LAYER") {
            ContainerDb(mongo, "MongoDB", "MongoDB", "Persistência dos dados")
            ContainerDb(redis, "Redis", "Redis", "Cache e suporte ao Chat")
        }
    }

    Rel(user, nginx, "Acessa", "HTTPS")

    Rel(nginx, userSvc, "Routes requests")
    Rel(nginx, projectSvc, "Routes requests")
    Rel(nginx, taskSvc, "Routes requests")
    Rel(nginx, chatSvc, "Routes requests")
    Rel(nginx, notifySvc, "Routes requests")

    Rel(userSvc, mongo, "User data")
    Rel(projectSvc, mongo, "Project data")
    Rel(taskSvc, mongo, "Task data")
    Rel(chatSvc, mongo, "Chat data")
    Rel(chatSvc, redis, "Cache / Messaging")

    UpdateElementStyle(user, $bgColor="#2563eb", $fontColor="#ffffff", $borderColor="#60a5fa")

    UpdateElementStyle(nginx, $bgColor="#0e7490", $fontColor="#ffffff", $borderColor="#22d3ee")

    UpdateElementStyle(userSvc, $bgColor="#312e81", $fontColor="#ffffff", $borderColor="#818cf8")
    UpdateElementStyle(projectSvc, $bgColor="#312e81", $fontColor="#ffffff", $borderColor="#818cf8")
    UpdateElementStyle(taskSvc, $bgColor="#312e81", $fontColor="#ffffff", $borderColor="#818cf8")
    UpdateElementStyle(chatSvc, $bgColor="#312e81", $fontColor="#ffffff", $borderColor="#818cf8")
    UpdateElementStyle(notifySvc, $bgColor="#312e81", $fontColor="#ffffff", $borderColor="#818cf8")

    UpdateElementStyle(mongo, $bgColor="#14532d", $fontColor="#ffffff", $borderColor="#4ade80")
    UpdateElementStyle(redis, $bgColor="#9f1239", $fontColor="#ffffff", $borderColor="#fb7185")
```

## Service Responsibilities

| Service | Responsabilidade |
|---|---|
| User Service | Usuários e gerenciamento de contas |
| Project Service | Criação e gerenciamento de projetos |
| Task Service | Criação, atualização e gerenciamento de tarefas |
| Chat Service | Comunicação e mensagens |
| Notification Service | Processamento e distribuição de notificações |

## Data Layer

### MongoDB

Banco de dados principal da aplicação.

Responsável pela persistência dos dados dos microsserviços.

Conexões previstas:

- User Service → `USER_MONGODB_URI`
- Project Service → `PROJECT_MONGODB_URI`
- Task Service → `TASK_MONGODB_URI`
- Chat Service → `CHAT_MONGO_URI`

### Redis

Responsável pelo armazenamento temporário e suporte às operações do Chat Service.

Conexão:

- Chat Service → `CHAT_REDIS_URL`

> A utilização de um MongoDB compartilhado não implica compartilhamento irrestrito de coleções. Cada serviço deve manter a propriedade dos seus dados.

---

# Infrastructure Architecture

A infraestrutura é responsável pela inicialização, execução e comunicação entre os containers e processos da aplicação.

## Infrastructure Diagram

```mermaid
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#172554','primaryTextColor':'#ffffff','primaryBorderColor':'#3b82f6','lineColor':'#64748b','fontFamily':'Inter, sans-serif'}}}%%

flowchart TB

    subgraph DEPLOY["DEPLOYMENT ENVIRONMENT"]
        direction TB

        subgraph DOCKER["DOCKER ENVIRONMENT"]
            direction LR
            COMPOSE["Docker Compose"]
            API["Backend Services"]
            MONGO[("MongoDB")]
            REDIS[("Redis")]
            NGINX["Nginx Proxy"]
        end

        subgraph CONFIG["RUNTIME CONFIGURATION"]
            direction LR
            PM2["PM2 Ecosystem"]
            ENV["Environment Variables"]
            DOCKERFILE["Dockerfile"]
        end

        subgraph STARTUP["STARTUP & SETUP"]
            direction LR
            BAT["start.bat"]
            SH["start.sh"]
            INSTALL["installBackend.bat"]
        end
    end

    COMPOSE --> API
    COMPOSE --> MONGO
    COMPOSE --> REDIS
    COMPOSE --> NGINX

    PM2 -.-> API
    ENV -.-> API
    DOCKERFILE -.-> API

    BAT -.-> API
    SH -.-> API
    INSTALL -.-> API

    classDef docker fill:#172554,stroke:#3b82f6,color:#ffffff,stroke-width:2px
    classDef runtime fill:#312e81,stroke:#818cf8,color:#ffffff,stroke-width:2px
    classDef startup fill:#164e63,stroke:#22d3ee,color:#ffffff,stroke-width:2px

    class COMPOSE,API,MONGO,REDIS,NGINX docker
    class PM2,ENV,DOCKERFILE runtime
    class BAT,SH,INSTALL startup

    style DEPLOY fill:#f1f5f9,stroke:#64748b,color:#0f172a
    style DOCKER fill:#dbeafe,stroke:#3b82f6,color:#172554
    style CONFIG fill:#ede9fe,stroke:#8b5cf6,color:#312e81
    style STARTUP fill:#cffafe,stroke:#0891b2,color:#164e63
```

## Infrastructure Components

| Arquivo | Responsabilidade |
|---|---|
| `docker-compose.yml` | Orquestração dos containers |
| `Dockerfile` | Definição da imagem da aplicação |
| `nginx.conf` | Configuração do proxy reverso |
| `ecosystem.config.cjs` | Configuração dos processos PM2 |
| `.env.example` | Modelo de variáveis de ambiente |
| `start.bat` | Inicialização em Windows |
| `start.sh` | Inicialização em Linux |
| `installBackend.bat` | Instalação e preparação do backend |

**Observação:** o diagrama representa as relações conceituais da infraestrutura. A utilização efetiva de PM2 dentro ou fora dos containers deve seguir a configuração real de implantação.

---

# Component Architecture

O terceiro nível detalha a organização interna dos microsserviços.

Cada serviço deve possuir responsabilidades bem definidas, evitando que regras de negócio, acesso a dados e transporte HTTP fiquem acoplados.

## Suggested Service Structure

```text
task-service/
├── src/
│   ├── controllers/
│   │   └── TaskController.js
│   │
│   ├── services/
│   │   └── TaskService.js
│   │
│   ├── repositories/
│   │   └── TaskRepository.js
│   │
│   ├── models/
│   │   └── Task.js
│   │
│   ├── routes/
│   │   └── task.routes.js
│   │
│   ├── middlewares/
│   ├── config/
│   ├── utils/
│   └── app.js
│
├── tests/
├── .env.example
├── Dockerfile
└── package.json
```

Essa é uma estrutura de referência, não uma afirmação de que todos esses diretórios já existem.

