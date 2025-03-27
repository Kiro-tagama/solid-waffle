# Project Management App

## Overview
This project is a project management application with real-time chat functionality. It is built using **microservices** architecture, where each service handles a different aspect of the application, such as user management, project management, task management, and communication via chat. Each microservice is developed with **Node.js** and **TypeScript**.

## Microservices

- **User Service**: Handles user authentication, registration, and profiles.
- **Project Service**: Manages projects, task assignments, deadlines, and project members.
- **Task Service**: Manages tasks, statuses, and deadlines.
- **Chat Service**: Provides real-time chat functionality for projects.
- **Notification Service**: Sends notifications about project or task updates.
- **API Gateway**: A gateway to route requests to the appropriate microservice.

## Running the Application

To run the project locally, use the following steps:

1. Build and start the services using Docker Compose:
    ```bash
    docker-compose up --build
    ```

2. The services will be available at the following URLs:
    - User Service: `http://localhost:5001`
    - Project Service: `http://localhost:5002`
    - Task Service: `http://localhost:5003`
    - Chat Service: `http://localhost:5004`
    - Notification Service: `http://localhost:5005`
    - API Gateway: `http://localhost:5000`

## Technologies Used

- **Node.js** with **TypeScript**
- **Express.js**
- **WebSocket** for real-time chat
- **Docker** for containerization
- **MongoDB** or **PostgreSQL** for data storage (you can choose the database)
- **JWT** for authentication
