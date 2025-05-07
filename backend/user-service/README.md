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
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variáveis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=your-super-secret-jwt-key-change-in-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - Vá para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produção)
   - Copie o Client ID e Client Secret para o arquivo `.env`

4. Inicie o serviço:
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
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variáveis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=your-super-secret-jwt-key-change-in-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - Vá para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produção)
   - Copie o Client ID e Client Secret para o arquivo `.env`

4. Start the service:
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
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variáveis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=your-super-secret-jwt-key-change-in-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. 配置 Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - Vá para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produção)
   - Copie o Client ID e Client Secret para o arquivo `.env`

4. 启动服务 (Start the service):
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
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variáveis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=your-super-secret-jwt-key-change-in-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto oder selecione ein existentes
   - Vá para "APIs & Services" > "Credentials"
   - Crie eine neue Zredential OAuth 2.0
   - Configure die URLs von Weiterleitungen autorisiert:
     - `http://localhost:3001/auth/google/callback` (Entwicklung)
     - `https://seu-dominio.com/auth/google/callback` (Produktion)
   - Kopieren Sie die Client ID und Client Secret in die Datei `.env`

4. Dienst starten:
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
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variáveis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=your-super-secret-jwt-key-change-in-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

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
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variáveis с своими значениями:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=your-super-secret-jwt-key-change-in-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Запустите сервис:
```bash
npm run dev
```

### Эндпоинты
- `GET /auth/google` - Инициирует процесс аутентификации Google
- `GET /auth/google/callback` - Callback для Google OAuth
- `GET /profile` - Защищенный маршрут, требующий JWT
- `GET /` - Проверка работоспособности сервиса 

## User Service

Serviço de autenticação e gerenciamento de usuários com suporte a OAuth e JWT.

## Configuração do Ambiente

1. Instale as dependências:
```bash
npm install
```

2. Configure as variáveis de ambiente:
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variáveis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=your-super-secret-jwt-key-change-in-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - Vá para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produção)
   - Copie o Client ID e Client Secret para o arquivo `.env`

4. Inicie o serviço:
```bash
npm run dev
```

### Endpoints
- `GET /auth/google` - Inicia o processo de autenticação Google
- `GET /auth/google/callback` - Callback do Google OAuth
- `GET /profile` - Rota protegida que requer JWT
- `GET /` - Health check do serviço

## Executando o Serviço

### Desenvolvimento
```bash
npm run dev
```

### Produção
```bash
npm run build
npm start
```

### Testes
```bash
npm test
```

## Endpoints da API

### Autenticação Local
- `POST /auth/register` - Registro de novo usuário
- `POST /auth/login` - Login com email/senha

### Autenticação OAuth
- `GET /auth/google` - Iniciar autenticação Google
- `GET /auth/google/callback` - Callback do Google OAuth

### Perfil do Usuário
- `GET /auth/profile` - Obter perfil do usuário (requer autenticação)
- `DELETE /auth/user` - Deletar usuário (requer autenticação)

## Segurança

- Todas as senhas são hasheadas usando bcrypt
- Tokens JWT são usados para autenticação
- Suporte a autenticação OAuth 2.0
- Validação de dados de entrada
- Proteção contra ataques comuns (CSRF, XSS, etc.)

## Testes

O projeto inclui testes unitários e de integração:
- Testes do serviço de usuário
- Testes das rotas de autenticação
- Testes de integração com MongoDB

Para executar os testes:
```bash
npm test
```

# Serviço de Autenticação de Usuários

Este serviço fornece funcionalidades de autenticação e gerenciamento de usuários, incluindo autenticação local e OAuth.

## Configuração

1. Instale as dependências:
```bash
npm install
```

2. Configure as variáveis de ambiente no arquivo `.env`:
```env
PORT=3000
NODE_ENV=development
MONGODB_URI=mongodb://localhost:27017/solid-waffle
JWT_SECRET=seu-segredo-jwt
JWT_EXPIRES_IN=1d
GOOGLE_CLIENT_ID=seu-client-id-google
GOOGLE_CLIENT_SECRET=seu-client-secret-google
GOOGLE_CALLBACK_URL=http://localhost:3000/api/auth/google/callback
```

## Endpoints da API

### Autenticação Local

#### 1. Registro de Usuário
- **POST** `/auth/register`
- **Body:**
  ```json
  {
    "email": "usuario@exemplo.com",
    "name": "Nome do Usuário",
    "password": "senha123"
  }
  ```
- **Resposta (201):**
  ```json
  {
    "token": "jwt-token",
    "user": {
      "id": "user-id",
      "email": "usuario@exemplo.com",
      "name": "Nome do Usuário",
      "provider": "local"
    }
  }
  ```

#### 2. Login
- **POST** `/auth/login`
- **Body:**
  ```json
  {
    "email": "usuario@exemplo.com",
    "password": "senha123"
  }
  ```
- **Resposta (200):**
  ```json
  {
    "token": "jwt-token",
    "user": {
      "id": "user-id",
      "email": "usuario@exemplo.com",
      "name": "Nome do Usuário",
      "provider": "local"
    }
  }
  ```

### Rotas Protegidas

Todas as rotas abaixo requerem o token JWT no header:
```
Authorization: Bearer seu-token-jwt
```

#### 3. Obter Perfil
- **GET** `/auth/profile`
- **Resposta (200):**
  ```json
  {
    "id": "user-id",
    "email": "usuario@exemplo.com",
    "name": "Nome do Usuário",
    "provider": "local"
  }
  ```

#### 4. Deletar Usuário
- **DELETE** `/auth/user`
- **Resposta (204):** Sem conteúdo

### Autenticação OAuth

#### 5. Login com Google
- **GET** `/auth/google`
- Redireciona para a página de autenticação do Google

#### 6. Callback do Google
- **GET** `/auth/google/callback`
- Não deve ser chamado diretamente
- **Resposta (200):**
  ```json
  {
    "token": "jwt-token",
    "user": {
      "id": "user-id",
      "email": "usuario@gmail.com",
      "name": "Nome do Usuário",
      "provider": "google",
      "picture": "url-da-foto"
    }
  }
  ```

## Testes

Para executar os testes:
```bash
npm test
```

## Testando a API

Você pode usar o arquivo `http-tests.http` para testar a API. Este arquivo contém exemplos de todas as requisições e pode ser usado com a extensão REST Client do VS Code.

Para usar:
1. Instale a extensão REST Client no VS Code
2. Abra o arquivo `http-tests.http`
3. Clique em "Send Request" acima de cada requisição para testá-la
4. Após fazer login, copie o token retornado e cole na variável `@authToken` no topo do arquivo 