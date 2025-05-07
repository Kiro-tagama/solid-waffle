# User Authentication Microservice / Microserviço de Autenticação de Usuários / 用户认证微服务 / Benutzerauthentifizierungs-Mikrodienst / Microservitium Authentificationis Usuarii / Микросервис аутентификации пользователей

## Português (BR)

### Introdução
Este é um microserviço de autenticação que utiliza OAuth 2.0 com Google e JWT para gerenciar a autenticação de usuários. O serviço é projetado para ser integrado em uma arquitetura de microserviços e pode ser facilmente configurado com Nginx como proxy reverso.

### Características
- Autenticação via Google OAuth 2.0
- Geração e validação de tokens JWT
- Endpoints protegidos
- Integração com Nginx
- Suporte a CORS

### Configuração
1. Instale as dependências:
```bash
npm install
```

2. Configure as variáveis de ambiente:
```bash
cp .env.example .env
```
Edite o arquivo `.env` com suas credenciais do Google OAuth.

3. Inicie o serviço:
```bash
npm run dev
```

### Endpoints
- `GET /auth/google` - Inicia o processo de autenticação Google
- `GET /auth/google/callback` - Callback do Google OAuth
- `GET /profile` - Rota protegida que requer JWT
- `GET /` - Health check do serviço

---

## English

### Introduction
This is an authentication microservice that uses OAuth 2.0 with Google and JWT for user authentication management. The service is designed to be integrated into a microservices architecture and can be easily configured with Nginx as a reverse proxy.

### Features
- Google OAuth 2.0 authentication
- JWT token generation and validation
- Protected endpoints
- Nginx integration
- CORS support

### Setup
1. Install dependencies:
```bash
npm install
```

2. Configure environment variables:
```bash
cp .env.example .env
```
Edit the `.env` file with your Google OAuth credentials.

3. Start the service:
```bash
npm run dev
```

### Endpoints
- `GET /auth/google` - Initiates Google authentication
- `GET /auth/google/callback` - Google OAuth callback
- `GET /profile` - Protected route requiring JWT
- `GET /` - Service health check

---

## 中文 (Chinese)

### 简介 (Introduction)
这是一个使用 Google OAuth 2.0 和 JWT 进行用户认证管理的微服务。该服务设计用于集成到微服务架构中，可以轻松配置 Nginx 作为反向代理。

### 特点 (Features)
- Google OAuth 2.0 认证 (Authentication)
- JWT 令牌生成和验证 (Token Generation and Validation)
- 受保护的端点 (Protected Endpoints)
- Nginx 集成 (Nginx Integration)
- CORS 支持 (CORS Support)

### 设置 (Setup)
1. 安装依赖 (Install dependencies):
```bash
npm install
```

2. 配置环境变量 (Configure environment variables):
```bash
cp .env.example .env
```
使用您的 Google OAuth 凭据编辑 `.env` 文件。
(Edit the `.env` file with your Google OAuth credentials)

3. 启动服务 (Start the service):
```bash
npm run dev
```

### 端点 (Endpoints)
- `GET /auth/google` - 启动 Google 认证 (Initiate Google authentication)
- `GET /auth/google/callback` - Google OAuth 回调 (Google OAuth callback)
- `GET /profile` - 需要 JWT 的受保护路由 (Protected route requiring JWT)
- `GET /` - 服务健康检查 (Service health check)

---

## Deutsch

### Einführung
Dies ist ein Authentifizierungs-Mikrodienst, der OAuth 2.0 mit Google und JWT für die Benutzerauthentifizierung verwendet. Der Dienst ist für die Integration in eine Mikroservice-Architektur konzipiert und kann einfach mit Nginx als Reverse-Proxy konfiguriert werden.

### Funktionen
- Google OAuth 2.0 Authentifizierung
- JWT-Token-Generierung und -Validierung
- Geschützte Endpunkte
- Nginx-Integration
- CORS-Unterstützung

### Einrichtung
1. Abhängigkeiten installieren:
```bash
npm install
```

2. Umgebungsvariablen konfigurieren:
```bash
cp .env.example .env
```
Bearbeiten Sie die `.env`-Datei mit Ihren Google OAuth-Anmeldeinformationen.

3. Dienst starten:
```bash
npm run dev
```

### Endpunkte
- `GET /auth/google` - Startet die Google-Authentifizierung
- `GET /auth/google/callback` - Google OAuth-Callback
- `GET /profile` - Geschützte Route, die JWT erfordert
- `GET /` - Dienst-Gesundheitsprüfung

---

## Latin

### Introductio
Hoc est microservitium authentificationis quod OAuth 2.0 cum Google et JWT ad administrationem authentificationis utentium utitur. Servitium in architectura microservitiorum integrari potest et facile cum Nginx ut procuratore inverso configurari potest.

### Notae
- Authentificatio Google OAuth 2.0
- Generatio et validatio signorum JWT
- Termini protecti
- Integratio Nginx
- Auxilium CORS

### Configuratio
1. Dependentias installe:
```bash
npm install
```

2. Variabiles ambientes configura:
```bash
cp .env.example .env
```
Edita file `.env` cum tuis testimoniis Google OAuth.

3. Servitium incipe:
```bash
npm run dev
```

### Termini
- `GET /auth/google` - Initiat authentificationem Google
- `GET /auth/google/callback` - Callback Google OAuth
- `GET /profile` - Via protecta quae JWT requirit
- `GET /` - Inspectio sanitatis servitii 

## Русский

### Введение
Это микросервис аутентификации, использующий OAuth 2.0 с Google и JWT для управления аутентификацией пользователей. Сервис разработан для интеграции в архитектуру микросервисов и может быть легко настроен с использованием Nginx в качестве обратного прокси.

### Особенности
- Аутентификация через Google OAuth 2.0
- Генерация и валидация JWT токенов
- Защищенные эндпоинты
- Интеграция с Nginx
- Поддержка CORS

### Настройка
1. Установите зависимости:
```bash
npm install
```

2. Настройте переменные окружения:
```bash
cp .env.example .env
```
Отредактируйте файл `.env` с вашими учетными данными Google OAuth.

3. Запустите сервис:
```bash
npm run dev
```

### Эндпоинты
- `GET /auth/google` - Инициирует процесс аутентификации Google
- `GET /auth/google/callback` - Callback для Google OAuth
- `GET /profile` - Защищенный маршрут, требующий JWT
- `GET /` - Проверка работоспособности сервиса 