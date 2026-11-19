# Solid Waffle 🧇

Um projeto de estudo completo que implementa uma aplicação de gerenciamento de projetos com arquitetura moderna e tecnologias atuais.

## 🚀 Visão Geral

O Solid Waffle é uma aplicação completa que demonstra a implementação de conceitos modernos de desenvolvimento de software, incluindo:

- Arquitetura de Microserviços
- Desenvolvimento Mobile Nativo
- Comunicação em Tempo Real
- Autenticação e Autorização
- Containerização
- CI/CD

## 🏗️ Arquitetura

### Backend (Node.js + TypeScript)
- **Nginx reverse proxy**: Routes requests to backend services managed by PM2.
- **User Service**: Autenticação e gerenciamento de usuários
- **Project Service**: Gerenciamento de projetos
- **Task Service**: Gerenciamento de tarefas
- **Chat Service**: Comunicação em tempo real via WebSocket
- **Notification Service**: Sistema de notificações

### Mobile (Kotlin + Android)
- Interface nativa Android
- Material Design
- Integração com serviços backend
- Suporte a notificações push

### Infraestrutura
- Docker para containerização
- Nginx como proxy reverso
- MongoDB para persistência de dados
- Redis para cache e pub/sub
- WebSocket para comunicação em tempo real

## 🛠️ Tecnologias Principais

### Backend
- Node.js
- TypeScript
- Express
- MongoDB
- Redis
- WebSocket
- JWT
- OAuth 2.0
- Docker
- Nginx

### Mobile
- Kotlin
- Android SDK
- Material Design
- Retrofit
- WebSocket
- Firebase Cloud Messaging

## 🚀 Como Executar

### Backend
```bash
# Build and start the backend container plus MongoDB and Redis
docker compose -f backend/docker-compose.yml up --build -d
```

### Mobile
```bash
# Abrir o projeto no Android Studio
cd mobile
# Sincronizar e executar
```

## 📚 Documentação

Cada serviço possui sua própria documentação detalhada:

- [User Service](backend/user-service/README.md)
- [Project Service](backend/project-service/README.md)
- [Task Service](backend/task-service/README.md)
- [Chat Service](backend/chat-service/README.md)
- [Notification Service](backend/notification-service/README.md)

## 🧪 Testes

Cada serviço possui seus próprios testes unitários e de integração:

```bash
# Executar testes do backend
cd backend
npm test

# Executar testes do mobile
cd mobile
./gradlew test
```

## 🔄 CI/CD

O projeto utiliza GitHub Actions para:
- Testes automatizados
- Build e deploy
- Análise de código
- Geração de documentação

## 📝 Licença

Este projeto é open source e está sob a licença MIT.

## 👥 Contribuição

Contribuições são bem-vindas! Por favor, leia o guia de contribuição antes de submeter um PR.

## 🎯 Objetivos de Estudo

Este projeto foi criado para estudar e demonstrar:

1. Arquitetura de Microserviços
2. Desenvolvimento Mobile Nativo
3. Comunicação em Tempo Real
4. Autenticação e Autorização
5. Containerização
6. CI/CD
7. Testes Automatizados
8. Documentação
9. Boas Práticas de Código
10. Padrões de Projeto
