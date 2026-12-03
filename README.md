# Task Manager REST API

A clean, beginner-friendly **Task Manager REST API** built with **Spring Boot 3.2.x** and **Java 17**. It provides full CRUD operations, filtering by status and priority, task statistics, input validation, global exception handling, H2 in-memory database, and Swagger/OpenAPI documentation.

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Web** (RESTful APIs)
- **Spring Data JPA** (Database persistence)
- **H2 Database** (In-memory SQL database + H2 Console)
- **Bean Validation** (`jakarta.validation`)
- **Lombok** (Boilerplate reduction)
- **SpringDoc OpenAPI 2.5.0** (Swagger UI)
- **JUnit 5, Mockito & MockMvc** (Unit & Integration testing)

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/taskmanager/
│   │   ├── config/OpenApiConfig.java
│   │   ├── controller/TaskController.java
│   │   ├── dto/
│   │   │   ├── TaskRequest.java
│   │   │   ├── TaskResponse.java
│   │   │   └── TaskStatsResponse.java
│   │   ├── exception/
│   │   │   ├── ErrorResponse.java
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   └── ResourceNotFoundException.java
│   │   ├── model/
│   │   │   ├── Priority.java
│   │   │   ├── Task.java
│   │   │   └── TaskStatus.java
│   │   ├── repository/TaskRepository.java
│   │   ├── service/
│   │   │   ├── TaskService.java
│   │   │   └── TaskServiceImpl.java
│   │   └── TaskManagerApplication.java
│   └── resources/application.yml
└── test/java/com/example/taskmanager/
    ├── controller/TaskControllerTest.java
    └── service/TaskServiceImplTest.java
```

## How to Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/itsankitraj/task-manager-api.git
   cd task-manager-api
   ```

2. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

3. **Run tests**
   ```bash
   mvn test
   ```

4. **Access Swagger UI & H2 Console**
   - **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
   - **H2 Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
     - JDBC URL: `jdbc:h2:mem:taskdb`
     - Username: `sa`
     - Password: *(leave empty)*

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/tasks` | List all tasks (optional `?status=` and `?priority=` filters) |
| `GET` | `/api/tasks/{id}` | Get a task by ID |
| `POST` | `/api/tasks` | Create a new task |
| `PUT` | `/api/tasks/{id}` | Update an existing task |
| `DELETE` | `/api/tasks/{id}` | Delete a task |
| `GET` | `/api/tasks/stats` | Get task counts grouped by status |

## Sample Requests & Responses

### Create a Task (`POST /api/tasks`)

**Request:**
```json
{
  "title": "Learn Spring Boot",
  "description": "Build a Task Manager REST API",
  "priority": "HIGH",
  "status": "TODO"
}
```

**Response (`201 Created`):**
```json
{
  "id": 1,
  "title": "Learn Spring Boot",
  "description": "Build a Task Manager REST API",
  "priority": "HIGH",
  "status": "TODO",
  "createdAt": "2026-12-03T12:00:00",
  "updatedAt": "2026-12-03T12:00:00"
}
```

### Get Task Statistics (`GET /api/tasks/stats`)

**Response (`200 OK`):**
```json
{
  "totalTasks": 5,
  "todoCount": 2,
  "inProgressCount": 1,
  "doneCount": 2
}
```
