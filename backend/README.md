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

## 📌 Roadmap

- [x] Project/task structure
- [ ] OAuth login with JWT
- [ ] Real-time chat
- [ ] Notifications (via Redis queue)
- [ ] CI/CD pipeline
- [ ] Swagger documentation

---

## 📄 License

MIT © 2025 Rodrigo Lopes
