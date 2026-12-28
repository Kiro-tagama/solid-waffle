# Solid Waffle URL Map

Snapshot: 2026-12-28. Paths below were checked against Express mounts, Nginx, Android Retrofit, and a local Compose smoke run (`backend/tests/route-smoke.mjs`).

## Base URLs

| Caller | Base URL | Notes |
|---|---|---|
| Browser / host | `http://localhost:5000/` | Nginx; only published backend port. |
| Compose internal | `http://backend:5001` to `:5005` | User, Project, Task, Chat, Notification in order. |
| Android | `http://192.168.1.6:5000/` | Existing source address; must resolve to host from device/emulator. |

Nginx strips `/user/`, `/project/`, `/task/`, `/chat/`, and `/notification/` before forwarding. `/projects` and `/projects/...` are explicit Project aliases and retain the full path; Project Service mounts its router at `/`. Nginx `GET /` is a plain-text proxy health response.

## User Service (`backend:5001`)

Nginx `/user/` is stripped; Express mounts auth routes under `/auth`.

| Method | Public path | Auth | Result |
|---|---|---|---|
| GET | `/user/` | None | User health JSON. |
| POST | `/user/auth/register` | None | Local registration; `{ token, user }`. |
| POST | `/user/auth/login` | None | Local login; `{ token, user }`. |
| GET | `/user/auth/profile` | Bearer JWT | Current user's profile. |
| DELETE | `/user/auth/user` | Bearer JWT | Delete current user; 204. |
| POST | `/user/auth/users` | Bearer JWT | List users; optional `{ filter }`. |
| POST | `/user/auth/profiles` | Bearer JWT | Same listing behavior. |
| GET | `/user/auth/google` | OAuth | Redirect; requires Google credentials. |
| GET | `/user/auth/google/callback` | OAuth | Callback; requires configured provider. |

No GitHub OAuth route is mounted. Local auth/profile/list/delete routes were exercised by tests and the smoke run.

## Project Service (`backend:5002`)

Public canonical `/projects` alias (also available under `/project/`, whose prefix is stripped). All domain routes require Bearer JWT.

| Method | Public path | Result |
|---|---|---|
| GET | `/project/health` | Project health JSON. |
| POST | `/projects` or `/project/` | Create project; owner becomes initial member. |
| GET | `/projects` or `/project/` | List projects visible to caller. |
| GET | `/projects/:id` or `/project/:id` | Read project as owner/member. |
| PUT | `/projects/:id` or `/project/:id` | Owner updates project. |
| DELETE | `/projects/:id` or `/project/:id` | Owner deletes project; 204. |
| POST | `/projects/:id/members` or `/project/:id/members` | Owner adds member (`{ userId }`). |
| DELETE | `/projects/:id/members` or `/project/:id/members` | Owner removes member (`{ userId }`). |

The complete lifecycle, member access, and owner restriction passed through `/projects` in the smoke run.

## Task Service (`backend:5003`)

Nginx strips `/task/`; Express mounts authenticated routes under `/api/tasks`. Creating/listing/reading/updating/deleting tasks checks project access through Project Service HTTP.

| Method | Public path | Result |
|---|---|---|
| GET | `/task/api/tasks?projectId=...` | List; optional `status`, `assignedTo`, `priority`. |
| POST | `/task/api/tasks` | Create task. |
| GET | `/task/api/tasks/:id` | Read task. |
| PUT | `/task/api/tasks/:id` | Update task. |
| DELETE | `/task/api/tasks/:id` | Delete task; 204. |
| PATCH | `/task/api/tasks/:id/status` | Update status (`todo`, `in-progress`, `done`). |
| PATCH | `/task/api/tasks/:id/assign` | Assign member (`{ assignedTo }`). |

All routes above were exercised with real User-issued JWTs, including Task-to-Project lookup.

## Chat Service (`backend:5004`)

| Protocol | Public path | Auth | Result |
|---|---|---|---|
| HTTP GET | `/chat/` | None | Chat health text. |
| HTTP GET | `/chat/site-test` | None | Bundled chat test page. |
| WebSocket | `ws://localhost:5000/chat/` | None | `request_history` with `projectId`; `chat` frame with `sender`, `content`, `projectId`; broadcasts to the matching room. |

The chat page builds its WebSocket URL from the current host. History request and message/broadcast were verified in the smoke run. The current demo protocol permits free-form sender names and room strings.

## Notification Service (`backend:5005`)

| Method | Public path | Auth | Result |
|---|---|---|---|
| GET | `/notification/` | None | Notification health text. |

No notification delivery route is implemented; no placeholder API was added.

## Android Retrofit

Base URL remains the existing configurable-host candidate `http://192.168.1.6:5000/`. User auth paths map to the routes above. Project Retrofit paths use `/projects...` and now pass `Authorization`; Nginx aliases those paths to Project Service. The Android test/build tasks passed in this workspace. No Task or Chat client declarations were found in the active Android main source.

## Verification record

- `backend/tests/route-smoke.mjs`: 32 checks passed, including current User, Project, Task, Chat HTTP and Chat WebSocket routes exercised with temporary test identities/data; temporary users and project/task data are cleaned up.
- Per-service automated tests and TypeScript checks passed; User tests ran inside the Docker backend container because host bcrypt binding and host MongoDB are unavailable.
- Docker Compose services are running. Notification exposes health only; OAuth requires provider credentials.
