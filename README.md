# Task & Project Tracker REST API (Jira Lite)

A robust Spring Boot 3.3.0 REST API implementing a lightweight Task & Project Tracker (Jira Lite). The project uses PostgreSQL for runtime, an in-memory H2 database for testing, and leverages modern design patterns (State, Strategy, Observer).

## Tech Stack
* **Java**: Version 17
* **Framework**: Spring Boot 3.3.0
* **Database**: PostgreSQL (runtime), H2 (testing)
* **Build System**: Gradle

## Setup & Running

### 1. Database Setup
Create a PostgreSQL database named `tasktracker_db`:
```sql
CREATE DATABASE tasktracker_db;
```
By default, the application connects to PostgreSQL on `localhost:5432` with username `postgres` and password `postgres`. These settings can be modified in [application.properties](src/main/resources/application.properties).

### 2. Start the Application
Execute the following command at the root of the project to start the server:
```cmd
.\gradlew bootRun
```
The server will start on port `8080`.

### 3. Run Tests
Verify compilation and run all unit/integration tests (using the in-memory H2 database profile):
```cmd
.\gradlew test
```

## Design Patterns

### 1. State Pattern
The `TaskStatus` enum manages status transitions (`TODO -> IN_PROGRESS -> DONE`) through a polymorphic `next()` method, preventing illegal transitions.

### 2. Strategy Pattern
The `TaskSortStrategy` interface defines sorting strategies, implemented by:
* `PrioritySortStrategy` - Sorts tasks by priority descending (HIGH -> MEDIUM -> LOW).
* `DueDateSortStrategy` - Sorts tasks by due date ascending (natural order), nulls last.

### 3. Observer Pattern
Using Spring's ApplicationEvent model, a `TaskCompletedEvent` is published when a task transitions to `DONE`. The `TaskCompletedEventListener` catches the event and logs the details.

## Endpoints

### Users
* `POST /api/users` - Create a user
* `GET /api/users` - Get all users
* `GET /api/users/{id}` - Get user by ID
* `DELETE /api/users/{id}` - Delete user

### Projects
* `POST /api/projects` - Create a project
* `GET /api/projects` - Get all projects
* `GET /api/projects/{id}` - Get project by ID
* `DELETE /api/projects/{id}` - Delete project

### Tasks
* `POST /api/tasks` - Create a task (defaults to status `TODO`)
* `GET /api/tasks/{id}` - Get task by ID
* `GET /api/tasks/project/{id}?sortBy=priority|dueDate` - Get tasks by project with optional sorting strategy
* `GET /api/tasks/user/{id}` - Get tasks assigned to a specific user
* `PATCH /api/tasks/{id}/advance` - Advance status of task (using State pattern)
* `PATCH /api/tasks/{taskId}/assign/{userId}` - Assign task to user
* `DELETE /api/tasks/{id}` - Delete task

## Postman Collection
A Postman collection covering all endpoints is exported and saved at `docs/postman-collection.json`.

## AI Use Statement
All source files, patterns, architectural layout, mappers, validation schemas, unit tests, and Postman collection files for this project were generated and structured in pair-programming collaboration with the AI assistant, Antigravity.
