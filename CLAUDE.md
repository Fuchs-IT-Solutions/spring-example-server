# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

## Project Overview

**Spring Boot Task-Manager Showcase** — eine vollständige REST API für persönliche Aufgabenverwaltung (Todo-App).

Ziel: Showcase für moderne Spring Boot 3.4.x Features in gut lesbarem, dokumentiertem Code.

- **Java:** 21 (LTS)
- **Spring Boot:** 3.4.5
- **Build:** Maven
- **Datenbank:** H2 In-Memory (Standard), PostgreSQL (Profil)

---

## Architecture

### Schichten-Design (Layered Architecture)

```
Controller (@RestController) ↓
    Service (@Service, @Transactional) ↓
      Repository (JpaRepository) ↓
        JPA/Hibernate → H2/PostgreSQL
```

### Paketstruktur

```
com.fuchsitsolutions.taskmanager/
├── TaskManagerApplication.java
├── model/
│   ├── enums/TaskStatus.java         (TODO, IN_PROGRESS, DONE)
│   ├── Category.java                 (@Entity, 1:N mit Task)
│   └── Task.java                     (@Entity, N:1 mit Category)
├── dto/
│   ├── request/  (CreateTaskRequest, UpdateTaskRequest, Create/UpdateCategoryRequest)
│   └── response/ (TaskResponse, CategoryResponse, CategoryDetailResponse, ErrorResponse)
├── mapper/       (TaskMapper, CategoryMapper — manuell)
├── repository/   (TaskRepository, CategoryRepository)
├── service/      (TaskService, CategoryService)
├── controller/   (TaskController, CategoryController)
└── exception/    (Custom Exceptions + GlobalExceptionHandler)
```

### Datenmodell

**Category (1:N Task)**
- `id` (Long, PK), `name` (@NotBlank, UNIQUE), `description` (optional)
- `createdAt` (@CreationTimestamp)
- `tasks` (@OneToMany, cascade=ALL, orphanRemoval=true)

**Task (N:1 Category)**
- `id` (Long, PK), `title` (@NotBlank), `description` (optional)
- `status` (TaskStatus: TODO, IN_PROGRESS, DONE, default: TODO)
- `dueDate` (LocalDate, @FutureOrPresent, optional)
- `createdAt`, `updatedAt` (@CreationTimestamp, @UpdateTimestamp)
- `category` (@ManyToOne, LAZY, nullable)

---

## REST API Endpunkte

### Tasks — `/api/v1/tasks`

| Methode | Pfad                  | Beschreibung                           | Status  |
|---------|-----------------------|----------------------------------------|---------|
| GET     | `/`                   | Alle Tasks (optional `?status=TODO`)   | 200     |
| GET     | `/{id}`               | Task per ID                            | 200/404 |
| POST    | `/`                   | Task erstellen                         | 201/400 |
| PUT     | `/{id}`               | Task komplett aktualisieren            | 200/400/404 |
| PATCH   | `/{id}/status`        | Nur Status ändern                      | 200/400/404 |
| DELETE  | `/{id}`               | Task löschen                           | 204/404 |
| GET     | `/overdue`            | Überfällige Tasks (dueDate < heute)    | 200     |

**Request-Body Beispiel (POST/PUT):**
```json
{
  "title": "Spring Boot lernen",
  "description": "JPA und REST API implementieren",
  "status": "IN_PROGRESS",
  "dueDate": "2026-05-15",
  "categoryId": 1
}
```

### Categories — `/api/v1/categories`

| Methode | Pfad           | Beschreibung                     | Status      |
|---------|----------------|----------------------------------|-------------|
| GET     | `/`            | Alle Kategorien                  | 200         |
| GET     | `/{id}`        | Kategorie inkl. Tasks            | 200/404     |
| POST    | `/`            | Kategorie erstellen              | 201/400/409 |
| PUT     | `/{id}`        | Kategorie aktualisieren          | 200/400/404 |
| DELETE  | `/{id}`        | Kategorie löschen                | 204/404     |
| GET     | `/{id}/tasks`  | Tasks einer Kategorie            | 200/404     |

---

## Demonstrated Spring Boot Features

| Feature                                | Wo & Beschreibung                              |
|----------------------------------------|----------------------------------------------|
| `@RestController`, `@RequestMapping`   | Alle Controller                               |
| `@PathVariable`, `@RequestParam`       | URL-Parameter + Query-Parameter (z.B. `?status=`) |
| `@RequestBody` + `@Valid`              | Alle POST/PUT mit Validation                 |
| `@ResponseStatus`                      | 201 CREATED (POST), 204 NO_CONTENT (DELETE) |
| `@Entity`, `@Table`, `@Id`             | Task, Category                                |
| `@OneToMany`, `@ManyToOne`             | Category ↔ Task Beziehung                    |
| `@Enumerated(STRING)`                  | TaskStatus (nicht als Ordinal)               |
| `@CreationTimestamp`, `@UpdateTimestamp` | Automatisches Zeitstempel-Setting          |
| Custom JPQL `@Query`                   | TaskRepository (z.B. Status + Category Filter) |
| Validierungs-Constraints                | @NotBlank, @Size, @FutureOrPresent in DTOs |
| `@ControllerAdvice` + `@ExceptionHandler` | GlobalExceptionHandler für zentrale Error-Handling |
| `@Slf4j` + Logging                     | Alle Services und Controller (INFO/DEBUG)   |
| `@Transactional`                       | Service-Methoden mit DB-Writes              |
| H2 In-Memory + Console                 | `application.properties`, Browser: `/h2-console` |
| Spring Profiles                        | `application-postgres.properties` (PostgreSQL) |
| `data.sql`                             | Demo-Daten beim Start                        |

---

## Build & Run

### Prerequisites
- Java 21+
- Maven 3.8+

### Maven Commands

```bash
# Build (ohne Tests)
./mvnw clean package -DskipTests

# Build mit Tests
./mvnw clean package

# Run (entwicklung)
./mvnw spring-boot:run

# Run mit PostgreSQL Profil
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=postgres"

# Einzelnen Test laufen lassen
./mvnw test -Dtest=TaskControllerTest

# Spezifische Test-Methode
./mvnw test -Dtest=TaskControllerTest#testGetTaskById

# Clean (Lösche target/)
./mvnw clean
```

### Startup

```bash
./mvnw spring-boot:run
```

Server läuft auf `http://localhost:8080`

**H2-Datenbank Konsole:** http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:taskdb`
- User: `sa`
- Password: (leer)

### API testen (curl)

```bash
# Alle Tasks
curl http://localhost:8080/api/v1/tasks

# Alle Kategorien
curl http://localhost:8080/api/v1/categories

# Task erstellen
curl -X POST http://localhost:8080/api/v1/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Task",
    "description": "Demo",
    "status": "TODO",
    "dueDate": "2026-05-15"
  }'

# Task-Status ändern
curl -X PATCH http://localhost:8080/api/v1/tasks/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "DONE"}'
```

---

## Exception Handling

**Custom Exceptions:**
- `ResourceNotFoundException` (404) — Task/Category nicht gefunden
- `DuplicateResourceException` (409) — Category-Name bereits vergeben
- `InvalidStatusTransitionException` (400) — Ungültige Status-Transition

**GlobalExceptionHandler** (`GlobalExceptionHandler.java`) zentralisiert alle Exception-Handler:
- `MethodArgumentNotValidException` → 400 + Feldfehlerliste
- `HttpMessageNotReadableException` → 400 "Malformed JSON"
- Fallback `Exception` → 500

**Standard ErrorResponse:**
```json
{
  "timestamp": "2026-04-28T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task with id 99 not found",
  "path": "/api/v1/tasks/99",
  "fieldErrors": null
}
```

---

## Database Configuration

### H2 (Standard — In-Memory)
- **Datei:** `src/main/resources/application.properties`
- **Datenbank:** wird beim Start neu erstellt (`create-drop`)
- **Demo-Daten:** `src/main/resources/data.sql` (automatisch geladen)

### PostgreSQL (Optional via Profil)
- **Datei:** `src/main/resources/application-postgres.properties`
- **Aktivierung:** `--spring.profiles.active=postgres`
- **Setup:** lokal PostgreSQL starten, DB `taskmanager` erstellen

```bash
# PostgreSQL Profil
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=postgres"
```

---

## Logging

**Konfiguration in `application.properties`:**
```properties
logging.level.com.fuchsitsolutions.taskmanager=DEBUG
logging.level.org.springframework.web=INFO
logging.level.org.hibernate.SQL=DEBUG
```

**Verwendung in Code:**
```java
@Slf4j
public class TaskService {
    public TaskResponse createTask(CreateTaskRequest request) {
        log.debug("Creating task with title: {}", request.title());
        // ...
        log.info("Task created with id: {}", task.getId());
    }
}
```

---

## Testing

**Test-Framework:** JUnit 5 + Spring Test + MockMvc (enthalten via `spring-boot-starter-test`)

```bash
# Alle Tests
./mvnw test

# TaskControllerTest
./mvnw test -Dtest=TaskControllerTest

# Bestimmte Test-Methode
./mvnw test -Dtest=TaskControllerTest#testCreateTask
```

**Test-Klassen:**
- `controller/TaskControllerTest.java` — REST API Integration Tests (MockMvc)
- `controller/CategoryControllerTest.java` — REST API Integration Tests
- `service/TaskServiceTest.java` — Service Unit Tests (Mockito)
- `service/CategoryServiceTest.java` — Service Unit Tests

---

## Key Design Decisions

1. **Manueller Mapper statt MapStruct:** Bessere Lesbarkeit im Showcase; explizite Konvertierungslogik.

2. **Java Records für DTOs:** Modern, immutable, kompakt. Entities bleiben regular Classes (Hibernate-Anforderung).

3. **Lazy-Fetch auf `@ManyToOne`:** Verhindert N+1 Probleme. `CategoryDetailResponse` wird im Service explizit gebaut.

4. **PATCH nur für Status:** `PUT /tasks/{id}` (vollständiges Update) vs. `PATCH /tasks/{id}/status` (nur Status). REST-Semantik klar.

5. **Keine Bi-Direktionale Eager-Loads:** Vermeidet `LazyInitializationException` und macht die API vorbeugbar.

6. **H2 In-Memory Standard:** Zero-Setup für Entwicklung. PostgreSQL Profil für Produktion.

7. **Kein Security, kein Actuator:** Showcase-Fokus auf Core Features.

---

## Project Structure

```
spring-example-server/
├── CLAUDE.md                          (diese Datei)
├── pom.xml                            (Maven Config)
├── README.md                          (User Dokumentation)
│
├── src/main/java/com/fuchsitsolutions/taskmanager/
│   ├── TaskManagerApplication.java
│   ├── model/
│   ├── dto/
│   ├── mapper/
│   ├── repository/
│   ├── service/
│   ├── controller/
│   └── exception/
│
├── src/main/resources/
│   ├── application.properties
│   ├── application-postgres.properties
│   └── data.sql
│
└── src/test/java/com/fuchsitsolutions/taskmanager/
    ├── controller/
    └── service/
```

---

## Validation Rules

### Task (CreateTaskRequest / UpdateTaskRequest)
- `title`: @NotBlank, @Size(1-200) — Pflichtfeld
- `description`: @Size(max=2000) — optional
- `dueDate`: @FutureOrPresent — optional, muss in Zukunft/heute liegen
- `categoryId`: optional, muss existieren (per Service-Validierung)
- `status`: enum TODO|IN_PROGRESS|DONE — nur im PUT, nicht im POST

### Category (CreateCategoryRequest / UpdateCategoryRequest)
- `name`: @NotBlank, @Size(2-100), UNIQUE — Pflichtfeld
- `description`: @Size(max=500) — optional

---

## Future Enhancements (nicht implementiert)

- [ ] Spring Security + JWT Authentication
- [ ] Pagination/Sorting (`PagingAndSortingRepository`)
- [ ] OpenAPI/Swagger Dokumentation (`springdoc-openapi`)
- [ ] Change-Log (Hibernate Envers)
- [ ] Metrics (Micrometer/Actuator)
- [ ] Frontend (React/Vue)
- [ ] Docker Containerization

---

## Support

Für Fragen oder Probleme:
- Konsultiere die inline Code-Kommentare (sparsam, nur für "Why")
- Schaue in die Tests für Beispiele
- Nutze die H2-Console zum DB-Debugging
- Logs bei DEBUG-Level sind sehr aussagekräftig
