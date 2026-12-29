# Solid Waffle Backend - Documentation

This folder contains documentation and diagrams for the Solid Waffle backend project, using the **C4 Model** (Context, Container, Component) for software architecture visualization.

## Files

### `project-structure.mmd`
**C4 Model Diagram** - Uses the C4 (Context, Container, Component) architectural modeling methodology. Shows the Solid Waffle backend at three levels of detail:

- **C4 Context**: System in context with users and external systems
- **C4 Container**: Docker services, databases, and infrastructure components
- **C4 Component**: Internal components within key services

Can be visualized in:
- GitHub/GitLab markdown preview (with Mermaid enabled)
- [Mermaid Live Editor](https://mermaid.live) - supports C4 model syntax
- [VS Code](https://code.visualstudio.com/) with [Mermaid extension](https://marketplace.visualstudio.com/items?itemName=DavidAnson.vscode-mermaid)
- Other Mermaid-compatible renderers

### `bat-instructions.md`
Detailed instructions for the batch/shell scripts used to manage the backend:
- `start.bat` - Docker Compose startup
- `start.sh` - Shell alternative
- `installBackend.bat` - Dependencies and TypeScript build
- Environment setup and development workflow

### `database.md` *(existing)*
Database schema and connection configuration details

### `project-url-map.md` *(existing)*
API endpoint mapping and URL structure

## How to View the C4 Mermaid Diagram

### Option 1: VS Code
1. Install "Mermaid Markdown Syntax Highlighting" extension
2. Open `.mmd` files for live C4 model preview

### Option 2: Online
1. Go to [https://mermaid.live](https://mermaid.live)
2. Select "C4 Context", "C4 Container", or "C4 Component" as the diagram type
3. Copy the content of `project-structure.mmd`
4. View the rendered C4 architecture diagram

### Option 3: GitHub/GitLab
1. Commit and push the `.mmd` file
2. View in markdown with Mermaid rendering enabled (C4 model supported)

### Option 4: Dedicated C4 Tools
- [Structurizr](https://structurizr.com/) - C4 model platform
- [PlantUML C4 Plantcutter](https://github.com/plantuml/plantuml-c4-plantcutter)
- Custom Mermaid-to-HTML converters

## C4 Model Overview

The C4 Model provides a **hierarchical approach** to software architecture:

| C4 Level | Purpose | What It Shows |
|----------|---------|---------------|
| **C4 Context** (Level 1) | "A map of my system landscape" | One box representing your system, with users and external systems around it, and arrows showing interactions |
| **C4 Container** (Level 2) | "The high-level technology choice" | The "containers" running within your system boundary (e.g., Docker services, databases, external APIs) and their relationships |
| **C4 Component** (Level 3) | "How a container's internal structure is organized" | Groups of internal components (classes, packages, etc.) within each container, and their relationships |

**Solid Waffle Backend C4 Application:**

- **Context**: Developer/Client → Solid Waffle Backend API → External Databases/Redis
- **Container**: 5 Node.js services + MongoDB + Redis + Nginx (all Dockerized)
- **Component**: Individual controllers, services, middleware within each TypeScript service

**Benefits of C4 for This Project:**
- Clear separation of concerns between infrastructure, services, and data
- Consistent terminology across team members
- Easier to maintain as services grow or new ones are added
- Independent views for different audiences (developers, ops, executives)

## Project Structure Summary

The Solid Waffle backend consists of:

1. **5 Node.js services** (user, project, task, chat, notification) - TypeScript on Node.js
2. **MongoDB** - Four databases: user, task, project, chat
3. **Redis** - Chat sessions, caching, pub/sub
4. **Nginx** - Reverse proxy on port 5000
5. **Docker** - Container orchestration via docker-compose.yml
6. **PM2** - Process management (ecosystem.config.cjs)
7. **C4 Model Documentation** - Architectural diagrams at multiple levels

All services are configured via `.env` files based on `.env.example` templates.

## Quick Start

```batch
:: First time setup
installBackend.bat
start.bat

:: Daily development
start.bat

:: Stop services
docker compose down
```

## C4 Diagram Quick Reference

| View | Command/Action | Shows |
|------|---------------|-------|
| **C4 Context** | View Mermaid "C4 Context" | System landscape, external users, high-level interactions |
| **C4 Container** | View Mermaid "C4 Container" | Docker services, databases, infrastructure, service relationships |
| **C4 Component** | View Mermaid "C4 Component" | Internal service structure, controllers, middleware, repositories |