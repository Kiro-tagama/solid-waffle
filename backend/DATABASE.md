# Estrutura do Banco de Dados

Este documento descreve a estrutura do banco de dados do sistema, que utiliza MongoDB como banco de dados principal, implementado em uma arquitetura de microserviços.

## Diagrama do Banco de Dados

```mermaid
classDiagram
    class User {
        +String name
        +String email
        +String password
        +String provider
        +String providerId
        +String picture
        +Date createdAt
        +Date updatedAt
    }

    class Project {
        +String name
        +String description
        +ObjectId owner
        +ObjectId[] members
        +Date createdAt
    }

    class ProjectTasks {
        +ObjectId projectId
        +Task[] tasks
        +Date createdAt
        +Date updatedAt
    }

    class Task {
        +String title
        +String description
        +ObjectId assignedTo
        +ObjectId createdBy
        +String status
        +String priority
        +Date dueDate
        +Date createdAt
        +Date updatedAt
    }

    Project "1" -- "1" ProjectTasks : contains
    User "1" -- "*" Project : owns
    User "*" -- "*" Project : is member of
    User "1" -- "*" Task : creates
    User "1" -- "*" Task : is assigned to
```

## Visão Geral

O sistema é composto por três serviços principais, cada um com seu próprio modelo de dados:

1. User Service
2. Project Service
3. Task Service

## Modelos de Dados

### User Service

O serviço de usuários gerencia as informações dos usuários do sistema.

```typescript
interface IUser {
    name: string;          // Nome do usuário
    email: string;         // Email (único)
    password?: string;     // Senha (opcional, depende do provider)
    provider: string;      // Método de autenticação ('local', 'google', 'github')
    providerId?: string;   // ID do provider (para OAuth)
    picture?: string;      // URL da foto do perfil
    createdAt: Date;       // Data de criação
    updatedAt: Date;       // Data de atualização
}
```

**Índices:**
- `email`: Índice único para busca rápida por email
- `providerId`: Índice para autenticação OAuth
- `provider`: Índice para filtragem por método de autenticação

### Project Service

O serviço de projetos gerencia os projetos e o chat.

```typescript
interface IProject {
    name: string;                    // Nome do projeto
    description?: string;            // Descrição do projeto
    owner: ObjectId;                 // Referência ao usuário dono
    members: ObjectId[];             // Lista de membros do projeto
    createdAt: Date;                 // Data de criação
}
```

### Task Service

O serviço de tarefas gerencia as tarefas organizadas por projeto.

```typescript
interface IProjectTasks {
    projectId: ObjectId;             // ID do projeto
    tasks: ITask[];                  // Lista de tarefas do projeto
    createdAt: Date;                 // Data de criação
    updatedAt: Date;                 // Data de atualização
}

interface ITask {
    title: string;                   // Título da tarefa
    description?: string;            // Descrição da tarefa
    assignedTo?: ObjectId;           // Usuário responsável
    createdBy: ObjectId;             // Usuário que criou
    status: 'TODO' | 'IN_PROGRESS' | 'DONE';
    priority: 'LOW' | 'MEDIUM' | 'HIGH';
    dueDate?: Date;                  // Data de entrega
    createdAt: Date;                 // Data de criação
    updatedAt: Date;                 // Data de atualização
}
```

**Relacionamentos:**
- `projectId`: Referência ao modelo Project
- `tasks`: Array de tarefas do projeto

## Características do Banco de Dados

### Timestamps Automáticos
- Todos os modelos incluem campos `createdAt` e `updatedAt`
- Atualização automática do `updatedAt` através de middleware

### Validações
- Campos obrigatórios são marcados com `required: true`
- Enums são usados para restringir valores possíveis
- Validações condicionais (ex: senha obrigatória apenas para provider 'local')

### Índices
- Índices são criados para campos frequentemente consultados
- Índices únicos para campos que devem ser únicos (ex: email)
- Índice no `projectId` para consultas rápidas de tarefas

## Boas Práticas Implementadas

1. **Referências Cruzadas**
   - Uso de `ObjectId` para referências entre coleções
   - Relacionamentos bem definidos entre modelos
   - Documentos embutidos para dados fortemente relacionados (chat)
   - Agrupamento eficiente de tarefas por projeto

2. **Validação de Dados**
   - Schemas com tipos e validações
   - Enums para valores predefinidos
   - Campos opcionais claramente marcados

3. **Performance**
   - Índices estratégicos para consultas comuns
   - Estrutura otimizada para queries frequentes
   - Dados embutidos para reduzir joins
   - Consultas mais rápidas para tarefas por projeto

4. **Manutenibilidade**
   - Interfaces TypeScript para type safety
   - Documentação clara dos modelos
   - Estrutura consistente entre serviços

## Considerações de Uso

1. **Consultas**
   - Use os índices criados para otimizar consultas
   - Evite consultas que não utilizem índices
   - Utilize os relacionamentos definidos para joins
   - Aproveite a estrutura agrupada das tarefas para consultas mais eficientes

2. **Atualizações**
   - Respeite as validações definidas nos schemas
   - Mantenha as referências consistentes
   - Utilize os timestamps para rastreamento
   - Atualize tarefas usando operadores de array do MongoDB

3. **Segurança**
   - Valide dados antes de inserir/atualizar
   - Respeite as permissões definidas
   - Mantenha as senhas seguras

## Exemplos de Uso

### Criar um Projeto com Chat
```typescript
const project = new Project({
    name: "Novo Projeto",
    description: "Descrição do projeto",
    owner: userId,
    members: [userId]
});
await project.save();
```

### Criar Tarefas para um Projeto
```typescript
const projectTasks = new ProjectTasks({
    projectId: projectId,
    tasks: [{
        title: "Primeira Tarefa",
        description: "Descrição da tarefa",
        assignedTo: userId,
        createdBy: userId,
        status: "TODO",
        priority: "MEDIUM"
    }]
});
await projectTasks.save();
```

### Adicionar uma Tarefa ao Projeto
```typescript
await ProjectTasks.findOneAndUpdate(
    { projectId: projectId },
    {
        $push: {
            tasks: {
                title: "Nova Tarefa",
                description: "Descrição da tarefa",
                assignedTo: userId,
                createdBy: userId,
                status: "TODO",
                priority: "MEDIUM"
            }
        }
    },
    { upsert: true }
);
``` 