# 🧇 Solid Waffle - Backend

Solid Waffle is a backend system for managing **projects**, their **associated tasks**, and enabling **real-time communication** through chat. Built using a microservices architecture with Node.js and TypeScript, the system is scalable, secure, and ready for modern applications.

---

## 🎯 Main Features

- 🗂️ Create and manage multiple **projects**
- ✅ Organize **tasks** under each project
- 💬 Built-in **real-time chat** per project
- 🔐 Secure **authentication** using OAuth and JWT
- ⚡ Fast performance using **MongoDB**, **Redis**, and **WebSockets**
- ☁️ Microservice architecture with **Docker**, **API Gateway**, and **NGINX**

---

## ⚙️ Stack Overview

| Feature          | Tech Used                       |
| ---------------- | ------------------------------- |
| Language         | Node.js + TypeScript            |
| Auth             | OAuth2, JWT                     |
| API Gateway      | Express + NGINX                 |
| Database         | MongoDB                         |
| Cache/Queue      | Redis                           |
| Realtime         | WebSocket + Redis Pub/Sub       |
| Containerization | Docker + Docker Compose         |
| Security         | Helmet, CORS, HTTPS, Rate Limit |

---

## 🧱 Microservice Architecture

```
backend/
├── api-gateway/           # Central access point and auth verifier
├── user-service/          # Handles OAuth, user profiles, JWT
├── project-service/       # CRUD for projects
├── task-service/          # CRUD for tasks, linked to projects
├── chat-service/          # WebSocket-based project chat
├── notification-service/  # Future: system notifications
├── config/                # Shared environment config
├── docker-compose.yml     # Service orchestration
├── nginx.conf             # NGINX reverse proxy config
```

---

## 🚀 Getting Started

### Prerequisites

- Node.js
- Docker + Docker Compose

### Installation

```bash
git clone https://github.com/your-user/solid-waffle.git
cd solid-waffle/backend
npm install
docker-compose up --build
```

---

## 🧪 Environment Setup

Each service uses its own `.env` file.

Example for `user-service`:

```env
PORT=3001
MONGO_URI=mongodb://mongo:27017/user-db
JWT_SECRET=your-jwt-secret
GOOGLE_CLIENT_ID=your-client-id
GOOGLE_CLIENT_SECRET=your-client-secret
```

---

## 🔐 Authentication Flow

1. User logs in via **Google OAuth**
2. `user-service` creates a user in MongoDB (if not exists)
3. A **JWT** is generated and returned to the frontend
4. JWT is sent in headers for all secured requests
5. `api-gateway` verifies the token and routes to the correct service

---

## 📦 Project-Based Features

| Function       | Service           | Description                         |
| -------------- | ----------------- | ----------------------------------- |
| Create project | `project-service` | Project title, members, description |
| Create task    | `task-service`    | Tasks linked to a specific project  |
| View tasks     | `task-service`    | Filter by project ID                |
| Chat           | `chat-service`    | Real-time messages by project room  |

---

## 🔁 Real-time Chat

- Users join chat rooms based on **project ID**
- WebSocket server manages message delivery
- Redis Pub/Sub supports message distribution in scale

---

## 🛡️ Security Features

- JWT validation at gateway
- CORS policies
- Helmet headers
- Input validation
- Rate limiting

---

## 🧪 Testing

Each service includes unit/integration tests.

```bash
# Example (inside project-service):
cd project-service
npm run test
```

---

## 📌 Tasks

### User Service
- [x] Configuração inicial do projeto
  - [x] Estrutura de pastas
  - [x] TypeScript e dependências
  - [x] Configuração do MongoDB
- [x] Autenticação
  - [x] Implementação do JWT
  - [x] Integração com Google OAuth
  - [x] Middleware de autenticação
- [x] Gerenciamento de Usuários
  - [x] CRUD de usuários
  - [x] Validação de dados
  - [x] Hash de senhas

### Project Service
- [x] Configuração inicial
  - [x] Estrutura do projeto
  - [x] MongoDB e TypeScript
  - [x] Integração com User Service
- [x] Gerenciamento de Projetos
  - [x] CRUD de projetos
  - [x] Gerenciamento de membros
  - [x] Permissões e roles
- [x] Integrações
  - [x] WebSocket para atualizações
  - [x] Notificações de mudanças

### Task Service
- [x] Configuração inicial
  - [x] Estrutura do projeto
  - [x] MongoDB e TypeScript
  - [x] Integração com Project Service
- [x] Gerenciamento de Tarefas
  - [x] CRUD de tarefas
  - [x] Sistema de prioridades
  - [x] Atribuição de responsáveis
- [x] Funcionalidades
  - [x] Filtros e busca
  - [x] Ordenação
  - [x] Status e progresso

### API Gateway
- [ ] Configuração inicial
  - [ ] Estrutura do projeto
  - [ ] Express.js e TypeScript
  - [ ] Configuração do Nginx
- [ ] Roteamento
  - [ ] Rotas para User Service
  - [ ] Rotas para Project Service
  - [ ] Rotas para Task Service
  - [ ] Rotas para Chat Service
- [ ] Segurança
  - [ ] Validação de JWT
  - [ ] Rate limiting
  - [ ] CORS
  - [ ] Headers de segurança

### Chat Service
- [ ] Configuração inicial
  - [ ] Estrutura do projeto
  - [ ] WebSocket e TypeScript
  - [ ] Redis para pub/sub
- [ ] Funcionalidades de Chat
  - [ ] Salas por projeto
  - [ ] Histórico de mensagens
  - [ ] Notificações em tempo real
- [ ] Integrações
  - [ ] Sistema de notificações
  - [ ] Cache de mensagens

### Notification Service
- [ ] Configuração inicial
  - [ ] Estrutura do projeto
  - [ ] Redis e TypeScript
  - [ ] WebSocket para notificações
- [ ] Sistema de Notificações
  - [ ] Notificações em tempo real
  - [ ] Notificações push
  - [ ] Preferências de notificação
- [ ] Integrações
  - [ ] Firebase Cloud Messaging
  - [ ] Email notifications

### Infraestrutura
- [ ] Docker
  - [ ] Configuração dos containers
  - [ ] Docker Compose
  - [ ] Volumes e networks
- [ ] CI/CD
  - [ ] GitHub Actions
  - [ ] Testes automatizados
  - [ ] Deploy automático
- [ ] Monitoramento
  - [ ] Logs centralizados
  - [ ] Métricas de performance
  - [ ] Alertas

---

## 🚀 Como Executar

### Pré-requisitos
- Node.js 18+
- MongoDB
- Redis (para Chat e Notification Services)
- Docker (opcional)

### Instalação

1. Clone o repositório
```bash
git clone https://github.com/seu-usuario/solid-waffle.git
cd solid-waffle/backend
```

2. Instale as dependências de cada serviço
```bash
# User Service
cd user-service
npm install

# Project Service
cd ../project-service
npm install

# Task Service
cd ../task-service
npm install
```

3. Configure as variáveis de ambiente
Crie um arquivo `.env` em cada serviço com as seguintes variáveis:

```env
# User Service
PORT=3001
MONGODB_URI=mongodb://localhost:27017/user-service
JWT_SECRET=seu-secret-aqui
GOOGLE_CLIENT_ID=seu-client-id
GOOGLE_CLIENT_SECRET=seu-client-secret

# Project Service
PORT=3002
MONGODB_URI=mongodb://localhost:27017/project-service
JWT_SECRET=seu-secret-aqui

# Task Service
PORT=3003
MONGODB_URI=mongodb://localhost:27017/task-service
JWT_SECRET=seu-secret-aqui
```

4. Inicie os serviços
```bash
# User Service
cd user-service
npm run dev

# Project Service
cd ../project-service
npm run dev

# Task Service
cd ../task-service
npm run dev
```

## 📚 Documentação da API

### User Service (Porta 3001)
- `POST /api/auth/register` - Registro de usuário
- `POST /api/auth/login` - Login com email/senha
- `POST /api/auth/google` - Login com Google
- `GET /api/users/me` - Obter perfil do usuário
- `PUT /api/users/me` - Atualizar perfil

### Project Service (Porta 3002)
- `POST /api/projects` - Criar projeto
- `GET /api/projects` - Listar projetos
- `GET /api/projects/:id` - Obter projeto
- `PUT /api/projects/:id` - Atualizar projeto
- `DELETE /api/projects/:id` - Deletar projeto
- `POST /api/projects/:id/members` - Adicionar membro
- `DELETE /api/projects/:id/members` - Remover membro

### Task Service (Porta 3003)
- `POST /api/tasks` - Criar tarefa
- `GET /api/tasks` - Listar tarefas
- `GET /api/tasks/:id` - Obter tarefa
- `PUT /api/tasks/:id` - Atualizar tarefa
- `DELETE /api/tasks/:id` - Deletar tarefa
- `PATCH /api/tasks/:id/status` - Atualizar status
- `PATCH /api/tasks/:id/assign` - Atribuir tarefa

## 🔒 Segurança

- Autenticação JWT
- Validação de dados
- Sanitização de inputs
- Rate limiting
- CORS configurado
- Headers de segurança

## 🧪 Testes

Para executar os testes de cada serviço:

```bash
# User Service
cd user-service
npm test

# Project Service
cd ../project-service
npm test

# Task Service
cd ../task-service
npm test
```

## 📝 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.
