WorkPulse API
Option 2 — REST API Service for a Complex Domain
Distributed Systems — Final Project

Technologies:

Java 21
Spring Boot 3
Maven

How to run
mvn spring-boot:run
The server starts at http://localhost:8080
How to test
mvn test

Entities:

Project (id, name, description, deadline)
TeamMember (id, name, role, email)
Task (id, title, description, status, projectId, assigneeId)

Task statuses: TODO, IN_PROGRESS, DONE
Endpoints
Projects:

GET    /projects
GET    /projects/{id}
POST   /projects
PUT    /projects/{id}
DELETE /projects/{id}
GET    /projects/{id}/tasks
GET    /projects/{id}/tasks?status=IN_PROGRESS

Members:

GET    /members
GET    /members/{id}
POST   /members
PUT    /members/{id}
DELETE /members/{id}
GET    /members/{id}/tasks

Tasks:

GET    /tasks/{id}
POST   /tasks
PUT    /tasks/{id}
PATCH  /tasks/{id}/status?status=DONE
PATCH  /tasks/{id}/assign
DELETE /tasks/{id}
