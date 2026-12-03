# Kotlin API Test

A learning project implementing a task management REST API with Kotlin, Spring Boot, PostgreSQL, Gradle and Docker.

## Run locally

Install Docker with Compose, then run `docker compose up --build`. The API is available at http://localhost:8080.

## Endpoints

- GET /api/tasks
- GET /api/tasks/{id}
- POST /api/tasks (JSON: {"title":"Learn Kotlin","completed":false})
- PUT /api/tasks/{id} (same JSON format)
- DELETE /api/tasks/{id}
- GET /actuator/health

## Tests

With Java 21, Gradle 8.10.2 and Docker installed, run `gradle test`. Integration tests use PostgreSQL through Testcontainers.

This is a local learning API without authentication; do not expose it publicly without adding access controls. Database credentials in Compose are development-only.
