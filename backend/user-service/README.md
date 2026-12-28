# User Authentication Microservice / MicroserviÃ§o de AutenticaÃ§Ã£o de UsuÃ¡rios / ç”¨æˆ·è®¤è¯å¾®æœåŠ¡ / Benutzerauthentifizierungs-Mikrodienst / Microservitium Authentificationis Usuarii / ÐœÐ¸ÐºÑ€Ð¾ÑÐµÑ€Ð²Ð¸Ñ Ð°ÑƒÑ‚ÐµÐ½Ñ‚Ð¸Ñ„Ð¸ÐºÐ°Ñ†Ð¸Ð¸ Ð¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ñ‚ÐµÐ»ÐµÐ¹

## PortuguÃªs (BR)

### IntroduÃ§Ã£o
Este Ã© um microserviÃ§o de autenticaÃ§Ã£o que utiliza OAuth 2.0 com Google e JWT para gerenciar a autenticaÃ§Ã£o de usuÃ¡rios. O serviÃ§o Ã© projetado para ser integrado em uma arquitetura de microserviÃ§os e pode ser facilmente configurado com Nginx como proxy reverso.

### CaracterÃ­sticas
- AutenticaÃ§Ã£o via Google OAuth 2.0
- GeraÃ§Ã£o e validaÃ§Ã£o de tokens JWT
- Endpoints protegidos
- IntegraÃ§Ã£o com Nginx
- Suporte a CORS

### ConfiguraÃ§Ã£o
1. Instale as dependÃªncias:
```bash
npm install
```

2. Configure as variÃ¡veis de ambiente:
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variÃ¡veis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
JWT_SECRET=development-only-change-to-a-long-random-secret-before-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - VÃ¡ para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produÃ§Ã£o)
   - Copie o Client ID e Client Secret para o arquivo `.env`

4. Inicie o serviÃ§o:
```bash
npm run dev
```

### Endpoints
- `GET /auth/google` - Inicia o processo de autenticaÃ§Ã£o Google
- `GET /auth/google/callback` - Callback do Google OAuth
- `GET /profile` - Rota protegida que requer JWT
- `GET /` - Health check do serviÃ§o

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
   - Preencha as variÃ¡veis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
JWT_SECRET=development-only-change-to-a-long-random-secret-before-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - VÃ¡ para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produÃ§Ã£o)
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

## ä¸­æ–‡ (Chinese)

### ç®€ä»‹ (Introduction)
è¿™æ˜¯ä¸€ä¸ªä½¿ç”¨ Google OAuth 2.0 å’Œ JWT è¿›è¡Œç”¨æˆ·è®¤è¯ç®¡ç†çš„å¾®æœåŠ¡ã€‚è¯¥æœåŠ¡è®¾è®¡ç”¨äºŽé›†æˆåˆ°å¾®æœåŠ¡æž¶æž„ä¸­ï¼Œå¯ä»¥è½»æ¾é…ç½® Nginx ä½œä¸ºåå‘ä»£ç†ã€‚

### ç‰¹ç‚¹ (Features)
- Google OAuth 2.0 è®¤è¯ (Authentication)
- JWT ä»¤ç‰Œç”Ÿæˆå’ŒéªŒè¯ (Token Generation and Validation)
- å—ä¿æŠ¤çš„ç«¯ç‚¹ (Protected Endpoints)
- Nginx é›†æˆ (Nginx Integration)
- CORS æ”¯æŒ (CORS Support)

### è®¾ç½® (Setup)
1. å®‰è£…ä¾èµ– (Install dependencies):
```bash
npm install
```

2. é…ç½®çŽ¯å¢ƒå˜é‡ (Configure environment variables):
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variÃ¡veis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
JWT_SECRET=development-only-change-to-a-long-random-secret-before-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. é…ç½® Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - VÃ¡ para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produÃ§Ã£o)
   - Copie o Client ID e Client Secret para o arquivo `.env`

4. å¯åŠ¨æœåŠ¡ (Start the service):
```bash
npm run dev
```

### ç«¯ç‚¹ (Endpoints)
- `GET /auth/google` - å¯åŠ¨ Google è®¤è¯ (Initiate Google authentication)
- `GET /auth/google/callback` - Google OAuth å›žè°ƒ (Google OAuth callback)
- `GET /profile` - éœ€è¦ JWT çš„å—ä¿æŠ¤è·¯ç”± (Protected route requiring JWT)
- `GET /` - æœåŠ¡å¥åº·æ£€æŸ¥ (Service health check)

---

## Deutsch

### EinfÃ¼hrung
Dies ist ein Authentifizierungs-Mikrodienst, der OAuth 2.0 mit Google und JWT fÃ¼r die Benutzerauthentifizierung verwendet. Der Dienst ist fÃ¼r die Integration in eine Mikroservice-Architektur konzipiert und kann einfach mit Nginx als Reverse-Proxy konfiguriert werden.

### Funktionen
- Google OAuth 2.0 Authentifizierung
- JWT-Token-Generierung und -Validierung
- GeschÃ¼tzte Endpunkte
- Nginx-Integration
- CORS-UnterstÃ¼tzung

### Einrichtung
1. AbhÃ¤ngigkeiten installieren:
```bash
npm install
```

2. Umgebungsvariablen konfigurieren:
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variÃ¡veis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
JWT_SECRET=development-only-change-to-a-long-random-secret-before-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto oder selecione ein existentes
   - VÃ¡ para "APIs & Services" > "Credentials"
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
- `GET /profile` - GeschÃ¼tzte Route, die JWT erfordert
- `GET /` - Dienst-GesundheitsprÃ¼fung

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
   - Preencha as variÃ¡veis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
JWT_SECRET=development-only-change-to-a-long-random-secret-before-production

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

## Ð ÑƒÑÑÐºÐ¸Ð¹

### Ð’Ð²ÐµÐ´ÐµÐ½Ð¸Ðµ
Ð­Ñ‚Ð¾ Ð¼Ð¸ÐºÑ€Ð¾ÑÐµÑ€Ð²Ð¸Ñ Ð°ÑƒÑ‚ÐµÐ½Ñ‚Ð¸Ñ„Ð¸ÐºÐ°Ñ†Ð¸Ð¸, Ð¸ÑÐ¿Ð¾Ð»ÑŒÐ·ÑƒÑŽÑ‰Ð¸Ð¹ OAuth 2.0 Ñ Google Ð¸ JWT Ð´Ð»Ñ ÑƒÐ¿Ñ€Ð°Ð²Ð»ÐµÐ½Ð¸Ñ Ð°ÑƒÑ‚ÐµÐ½Ñ‚Ð¸Ñ„Ð¸ÐºÐ°Ñ†Ð¸ÐµÐ¹ Ð¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ñ‚ÐµÐ»ÐµÐ¹. Ð¡ÐµÑ€Ð²Ð¸Ñ Ñ€Ð°Ð·Ñ€Ð°Ð±Ð¾Ñ‚Ð°Ð½ Ð´Ð»Ñ Ð¸Ð½Ñ‚ÐµÐ³Ñ€Ð°Ñ†Ð¸Ð¸ Ð² Ð°Ñ€Ñ…Ð¸Ñ‚ÐµÐºÑ‚ÑƒÑ€Ñƒ Ð¼Ð¸ÐºÑ€Ð¾ÑÐµÑ€Ð²Ð¸ÑÐ¾Ð² Ð¸ Ð¼Ð¾Ð¶ÐµÑ‚ Ð±Ñ‹Ñ‚ÑŒ Ð»ÐµÐ³ÐºÐ¾ Ð½Ð°ÑÑ‚Ñ€Ð¾ÐµÐ½ Ñ Ð¸ÑÐ¿Ð¾Ð»ÑŒÐ·Ð¾Ð²Ð°Ð½Ð¸ÐµÐ¼ Nginx Ð² ÐºÐ°Ñ‡ÐµÑÑ‚Ð²Ðµ Ð¾Ð±Ñ€Ð°Ñ‚Ð½Ð¾Ð³Ð¾ Ð¿Ñ€Ð¾ÐºÑÐ¸.

### ÐžÑÐ¾Ð±ÐµÐ½Ð½Ð¾ÑÑ‚Ð¸
- ÐÑƒÑ‚ÐµÐ½Ñ‚Ð¸Ñ„Ð¸ÐºÐ°Ñ†Ð¸Ñ Ñ‡ÐµÑ€ÐµÐ· Google OAuth 2.0
- Ð“ÐµÐ½ÐµÑ€Ð°Ñ†Ð¸Ñ Ð¸ Ð²Ð°Ð»Ð¸Ð´Ð°Ñ†Ð¸Ñ JWT Ñ‚Ð¾ÐºÐµÐ½Ð¾Ð²
- Ð—Ð°Ñ‰Ð¸Ñ‰ÐµÐ½Ð½Ñ‹Ðµ ÑÐ½Ð´Ð¿Ð¾Ð¸Ð½Ñ‚Ñ‹
- Ð˜Ð½Ñ‚ÐµÐ³Ñ€Ð°Ñ†Ð¸Ñ Ñ Nginx
- ÐŸÐ¾Ð´Ð´ÐµÑ€Ð¶ÐºÐ° CORS

### ÐÐ°ÑÑ‚Ñ€Ð¾Ð¹ÐºÐ°
1. Ð£ÑÑ‚Ð°Ð½Ð¾Ð²Ð¸Ñ‚Ðµ Ð·Ð°Ð²Ð¸ÑÐ¸Ð¼Ð¾ÑÑ‚Ð¸:
```bash
npm install
```

2. ÐÐ°ÑÑ‚Ñ€Ð¾Ð¹Ñ‚Ðµ Ð¿ÐµÑ€ÐµÐ¼ÐµÐ½Ð½Ñ‹Ðµ Ð¾ÐºÑ€ÑƒÐ¶ÐµÐ½Ð¸Ñ:
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variÃ¡veis Ñ ÑÐ²Ð¾Ð¸Ð¼Ð¸ Ð·Ð½Ð°Ñ‡ÐµÐ½Ð¸ÑÐ¼Ð¸:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
JWT_SECRET=development-only-change-to-a-long-random-secret-before-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Ð—Ð°Ð¿ÑƒÑÑ‚Ð¸Ñ‚Ðµ ÑÐµÑ€Ð²Ð¸Ñ:
```bash
npm run dev
```

### Ð­Ð½Ð´Ð¿Ð¾Ð¸Ð½Ñ‚Ñ‹
- `GET /auth/google` - Ð˜Ð½Ð¸Ñ†Ð¸Ð¸Ñ€ÑƒÐµÑ‚ Ð¿Ñ€Ð¾Ñ†ÐµÑÑ Ð°ÑƒÑ‚ÐµÐ½Ñ‚Ð¸Ñ„Ð¸ÐºÐ°Ñ†Ð¸Ð¸ Google
- `GET /auth/google/callback` - Callback Ð´Ð»Ñ Google OAuth
- `GET /profile` - Ð—Ð°Ñ‰Ð¸Ñ‰ÐµÐ½Ð½Ñ‹Ð¹ Ð¼Ð°Ñ€ÑˆÑ€ÑƒÑ‚, Ñ‚Ñ€ÐµÐ±ÑƒÑŽÑ‰Ð¸Ð¹ JWT
- `GET /` - ÐŸÑ€Ð¾Ð²ÐµÑ€ÐºÐ° Ñ€Ð°Ð±Ð¾Ñ‚Ð¾ÑÐ¿Ð¾ÑÐ¾Ð±Ð½Ð¾ÑÑ‚Ð¸ ÑÐµÑ€Ð²Ð¸ÑÐ°

## User Service

ServiÃ§o de autenticaÃ§Ã£o e gerenciamento de usuÃ¡rios com suporte a OAuth e JWT.

## ConfiguraÃ§Ã£o do Ambiente

1. Instale as dependÃªncias:
```bash
npm install
```

2. Configure as variÃ¡veis de ambiente:
   - Copie o arquivo `.env.example` para `.env`
   - Preencha as variÃ¡veis com seus valores:
     ```
     # Server Configuration
     PORT=3001
     NODE_ENV=development

     # MongoDB Configuration
     MONGODB_URI=mongodb://localhost:27017/user-service
     MONGODB_TEST_URI=mongodb://localhost:27017/user-service-test

     # JWT Configuration
     JWT_SECRET=development-only-change-to-a-long-random-secret-before-production

     # Google OAuth Configuration
     GOOGLE_CLIENT_ID=your-google-client-id
     GOOGLE_CLIENT_SECRET=your-google-client-secret
     GOOGLE_CALLBACK_URL=http://localhost:3001/auth/google/callback
     ```

3. Configure o Google OAuth:
   - Acesse o [Google Cloud Console](https://console.cloud.google.com)
   - Crie um novo projeto ou selecione um existente
   - VÃ¡ para "APIs & Services" > "Credentials"
   - Crie uma nova credencial OAuth 2.0
   - Configure as URLs de redirecionamento autorizadas:
     - `http://localhost:3001/auth/google/callback` (desenvolvimento)
     - `https://seu-dominio.com/auth/google/callback` (produÃ§Ã£o)
   - Copie o Client ID e Client Secret para o arquivo `.env`

4. Inicie o serviÃ§o:
```bash
npm run dev
```

### Endpoints
- `GET /auth/google` - Inicia o processo de autenticaÃ§Ã£o Google
- `GET /auth/google/callback` - Callback do Google OAuth
- `GET /profile` - Rota protegida que requer JWT
- `GET /` - Health check do serviÃ§o

## Executando o ServiÃ§o

### Desenvolvimento
```bash
npm run dev
```

### ProduÃ§Ã£o
```bash
npm run build
npm start
```

### Testes
```bash
npm test
```

## Endpoints da API

### AutenticaÃ§Ã£o Local
- `POST /auth/register` - Registro de novo usuÃ¡rio
- `POST /auth/login` - Login com email/senha

### AutenticaÃ§Ã£o OAuth
- `GET /auth/google` - Iniciar autenticaÃ§Ã£o Google
- `GET /auth/google/callback` - Callback do Google OAuth

### Perfil do UsuÃ¡rio
- `GET /auth/profile` - Obter perfil do usuÃ¡rio (requer autenticaÃ§Ã£o)
- `DELETE /auth/user` - Deletar usuÃ¡rio (requer autenticaÃ§Ã£o)

## SeguranÃ§a

- Todas as senhas sÃ£o hasheadas usando bcrypt
- Tokens JWT sÃ£o usados para autenticaÃ§Ã£o
- Suporte a autenticaÃ§Ã£o OAuth 2.0
- ValidaÃ§Ã£o de dados de entrada
- ProteÃ§Ã£o contra ataques comuns (CSRF, XSS, etc.)

## Testes

O projeto inclui testes unitÃ¡rios e de integraÃ§Ã£o:
- Testes do serviÃ§o de usuÃ¡rio
- Testes das rotas de autenticaÃ§Ã£o
- Testes de integraÃ§Ã£o com MongoDB

Para executar os testes:
```bash
npm test
```

# ServiÃ§o de AutenticaÃ§Ã£o de UsuÃ¡rios

Este serviÃ§o fornece funcionalidades de autenticaÃ§Ã£o e gerenciamento de usuÃ¡rios, incluindo autenticaÃ§Ã£o local e OAuth.

## ConfiguraÃ§Ã£o

1. Instale as dependÃªncias:
```bash
npm install
```

2. Configure as variÃ¡veis de ambiente no arquivo `.env`:
```env
PORT=3000
NODE_ENV=development
MONGODB_URI=mongodb://localhost:27017/solid-waffle
JWT_SECRET=development-only-change-to-a-long-random-secret-before-production
JWT_EXPIRES_IN=1d
GOOGLE_CLIENT_ID=seu-client-id-google
GOOGLE_CLIENT_SECRET=seu-client-secret-google
GOOGLE_CALLBACK_URL=http://localhost:3000/api/auth/google/callback
```

## Endpoints da API

### AutenticaÃ§Ã£o Local

#### 1. Registro de UsuÃ¡rio
- **POST** `/auth/register`
- **Body:**
  ```json
  {
    "email": "usuario@exemplo.com",
    "name": "Nome do UsuÃ¡rio",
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
      "name": "Nome do UsuÃ¡rio",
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
      "name": "Nome do UsuÃ¡rio",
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
    "name": "Nome do UsuÃ¡rio",
    "provider": "local"
  }
  ```

#### 4. Deletar UsuÃ¡rio
- **DELETE** `/auth/user`
- **Resposta (204):** Sem conteÃºdo

### AutenticaÃ§Ã£o OAuth

#### 5. Login com Google
- **GET** `/auth/google`
- Redireciona para a pÃ¡gina de autenticaÃ§Ã£o do Google

#### 6. Callback do Google
- **GET** `/auth/google/callback`
- NÃ£o deve ser chamado diretamente
- **Resposta (200):**
  ```json
  {
    "token": "jwt-token",
    "user": {
      "id": "user-id",
      "email": "usuario@gmail.com",
      "name": "Nome do UsuÃ¡rio",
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

VocÃª pode usar o arquivo `http-tests.http` para testar a API. Este arquivo contÃ©m exemplos de todas as requisiÃ§Ãµes e pode ser usado com a extensÃ£o REST Client do VS Code.

Para usar:
1. Instale a extensÃ£o REST Client no VS Code
2. Abra o arquivo `http-tests.http`
3. Clique em "Send Request" acima de cada requisiÃ§Ã£o para testÃ¡-la
4. ApÃ³s fazer login, copie o token retornado e cole na variÃ¡vel `@authToken` no topo do arquivo
