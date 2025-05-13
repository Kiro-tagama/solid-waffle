# Database Documentation

## Entity Relationship Diagram

```mermaid
erDiagram
    User ||--o{ Project : owns
    User ||--o{ Project : is_member
    User ||--o{ Task : assigned_to
    User ||--o{ Message : sends
    User ||--o{ Message : receives
    Project ||--o{ Task : contains
    Project ||--o{ Message : has

    User {
        string id
        string name
        string email
        string password
        string provider
        string providerId
        date createdAt
    }

    Project {
        string id
        string name
        string description
        string ownerId
        date createdAt
    }

    Task {
        string id
        string title
        string description
        string projectId
        string assignedToId
        string status
        date dueDate
        date createdAt
    }

    Message {
        string id
        string senderId
        string receiverId
        string content
        string projectId
        date createdAt
    }
```

## Overview
The application uses MongoDB as its database system, with Mongoose as the ODM (Object Document Mapper). The database is structured around several key entities that work together to provide the application's functionality.

## Connection
- Database URI: `mongodb://mongo:27017/solidwaffle`
- Connection is managed through Mongoose

## Entities

### User
```typescript
{
  name: String (required),
  email: String (required, unique),
  password: String (required for local auth),
  provider: String (enum: ["local", "google", "github"]),
  providerId: String (for OAuth),
  createdAt: Date
}
```
Indexes:
- email
- providerId
- provider

### Project
```typescript
{
  name: String (required),
  description: String,
  owner: ObjectId (ref: "User", required),
  members: [ObjectId] (ref: "User"),
  createdAt: Date
}
```

### Task
```typescript
{
  title: String (required),
  description: String,
  projectId: ObjectId (ref: "Project", required),
  assignedTo: ObjectId (ref: "User"),
  status: String (enum: ["todo", "in-progress", "done"]),
  dueDate: Date,
  createdAt: Date
}
```

### Message
```typescript
{
  sender: ObjectId (ref: "User", required),
  receiver: ObjectId (ref: "User", required),
  content: String (required),
  projectId: ObjectId (ref: "Project"),
  createdAt: Date
}
```

### Notification
```typescript
{
  userId: ObjectId (ref: "User", required),
  type: String (enum: ["task_assigned", "project_invite", "message_received"]),
  message: String (required),
  read: Boolean (default: false),
  createdAt: Date
}
```

## Relationships

1. **User to Project (1:N)**
   - One user can own multiple projects
   - One user can be a member of multiple projects

2. **Project to Task (1:N)**
   - One project can have multiple tasks

3. **Project to Message (1:N)**
   - One project can have multiple messages

4. **User to Task (1:N)**
   - One user can be assigned to multiple tasks

5. **User to Message (1:N)**
   - One user can send multiple messages
   - One user can receive multiple messages

## Authentication
- Supports multiple authentication providers:
  - Local (email/password)
  - Google OAuth
  - GitHub OAuth

## Data Types
- ObjectId: MongoDB's unique identifier
- Date: Timestamp for creation and updates
- String: Text fields
- Boolean: Flag fields
- Enum: Restricted set of values for specific fields

## Indexes
The database uses indexes to optimize query performance:
- User email (unique)
- User providerId
- User provider 