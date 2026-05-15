# Task Manager - Spring Boot Showcase

Eine vollständige REST API Showcase-Anwendung für persönliche Aufgabenverwaltung (Todo-App) mit moderner Spring Boot 3.4.x und Java 21.

**Zweck:** Demonstriert wichtige Spring Boot Features in gut lesbarem, produktionsreifen Code.

## Überblick

- **REST API** mit vollständiger CRUD-Funktionalität für Tasks und Kategorien
- **Persönliche Aufgabenverwaltung** mit Status-Tracking (TODO, IN_PROGRESS, DONE)
- **Kategorisierung** von Tasks
- **Fälligkeitsdatum** mit Validierung
- **Fehlerbehandlung** mit GlobalExceptionHandler
- **Logging** auf allen Schichten
- **Tests** mit JUnit 5, Mockito und MockMvc

## Features

### Tasks
- Erstelle, lese, aktualisiere und lösche Tasks
- Status-Verwaltung (TODO, IN_PROGRESS, DONE)
- Fälligkeitsdatum mit Validierung
- Kategorisierung
- Überfällige Tasks auflisten
- Query-Parameter für Status-Filter

### Kategorien
- Verwaltung von Task-Kategorien
- UNIQUE Constraint auf Namen
- Kaskadierendes Löschen von Tasks
- Kategoriedetails mit zugehörigen Tasks

## Technologie-Stack

| Komponente | Version |
|-----------|---------|
| Java | 21 (LTS) |
| Spring Boot | 3.4.5 |
| Maven | 3.8+ |
| H2 Database | Latest (Runtime) |
| PostgreSQL | Optional |
| Hibernate Validator | 8.x |
| Lombok | 1.18.x |

## Schnellstart

### 1. Projekt klonen
```bash
git clone <repo-url>
cd spring-example-server
```

### 2. Starten
```bash
./mvnw spring-boot:run
```

Server läuft auf `http://localhost:8080`

### 3. H2-Datenbank-Konsole
```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:taskdb
User: sa
Password: (leer)
```

## API-Endpunkte

### Tasks — `/api/v1/tasks`
```bash
# Alle Tasks
GET /api/v1/tasks

# Tasks mit Status-Filter
GET /api/v1/tasks?status=TODO

# Task per ID
GET /api/v1/tasks/1

# Task erstellen
POST /api/v1/tasks
Body: { "title": "...", "status": "TODO", "dueDate": "2026-05-15" }

# Task aktualisieren
PUT /api/v1/tasks/1
Body: { "title": "...", "status": "IN_PROGRESS" }

# Status ändern
PATCH /api/v1/tasks/1/status
Body: { "status": "DONE" }

# Task löschen
DELETE /api/v1/tasks/1

# Überfällige Tasks
GET /api/v1/tasks/overdue
```

### Kategorien — `/api/v1/categories`
```bash
# Alle Kategorien
GET /api/v1/categories

# Kategorie mit Tasks
GET /api/v1/categories/1

# Kategorie erstellen
POST /api/v1/categories
Body: { "name": "Lernen", "description": "..." }

# Kategorie aktualisieren
PUT /api/v1/categories/1
Body: { "name": "...", "description": "..." }

# Kategorie löschen
DELETE /api/v1/categories/1

# Tasks einer Kategorie
GET /api/v1/categories/1/tasks
```

## Maven Commands

```bash
# Build ohne Tests
./mvnw clean package -DskipTests

# Build mit Tests
./mvnw clean package

# Tests laufen
./mvnw test

# Einzelnen Test laufen
./mvnw test -Dtest=TaskControllerTest

# Spring Boot starten
./mvnw spring-boot:run

# PostgreSQL Profil aktivieren
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=postgres"
```

## Projektstruktur

```
src/main/
├── java/com/fuchsitsolutions/taskmanager/
│   ├── TaskManagerApplication.java
│   ├── model/
│   │   ├── Task.java
│   │   ├── Category.java
│   │   └── enums/TaskStatus.java
│   ├── dto/
│   │   ├── request/ (CreateTaskRequest, UpdateTaskRequest, ...)
│   │   └── response/ (TaskResponse, CategoryResponse, ErrorResponse)
│   ├── mapper/ (TaskMapper, CategoryMapper)
│   ├── repository/ (TaskRepository, CategoryRepository)
│   ├── service/ (TaskService, CategoryService)
│   ├── controller/ (TaskController, CategoryController)
│   └── exception/ (Custom Exceptions, GlobalExceptionHandler)
└── resources/
    ├── application.properties
    ├── application-postgres.properties
    └── data.sql (Demo-Daten)
```

## Spring Boot Features Demonstrated

✅ `@RestController`, `@RequestMapping` — REST-Endpoints  
✅ `@RequestBody` + `@Valid` — Request-Validierung  
✅ `@ResponseStatus` — HTTP Status Codes  
✅ `@Entity`, `@OneToMany`, `@ManyToOne` — JPA/Hibernate  
✅ `@Enumerated(STRING)` — Enums in der DB  
✅ `@CreationTimestamp`, `@UpdateTimestamp` — Automatische Timestamps  
✅ `JpaRepository` mit Custom `@Query` — JPQL  
✅ `@ControllerAdvice` + `@ExceptionHandler` — Exception-Handling  
✅ `@Transactional` — Datenbankoperationen  
✅ `@Slf4j` + Logging — SLF4J  
✅ H2 In-Memory + H2-Console — Development DB  
✅ Spring Profiles — PostgreSQL Alternative  
✅ `data.sql` — Demo-Daten  
✅ MockMvc + Mockito — Unit & Integration Tests  

## Datenmodell

### Category
```java
- id: Long (PK)
- name: String (UNIQUE, NOT NULL)
- description: String (optional)
- createdAt: LocalDateTime
- tasks: List<Task> (1:N Beziehung)
```

### Task
```java
- id: Long (PK)
- title: String (NOT NULL)
- description: String (optional)
- status: TaskStatus (TODO, IN_PROGRESS, DONE, default: TODO)
- dueDate: LocalDate (optional, @FutureOrPresent)
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
- category: Category (N:1 Beziehung, optional)
```

## Error Handling

Alle Errors folgen einem einheitlichen Format:

```json
{
  "timestamp": "2026-04-29T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task with id 99 not found",
  "path": "/api/v1/tasks/99",
  "fieldErrors": null
}
```

### Exception-Mapping
| Exception | HTTP Status |
|-----------|-------------|
| ResourceNotFoundException | 404 |
| DuplicateResourceException | 409 |
| MethodArgumentNotValidException | 400 |
| InvalidStatusTransitionException | 400 |
| Exception (Fallback) | 500 |

## Validierung

### Task-Validierung
- `title`: @NotBlank, @Size(1-200)
- `description`: @Size(max=2000)
- `dueDate`: @FutureOrPresent
- `status`: Enum (TODO, IN_PROGRESS, DONE)

### Category-Validierung
- `name`: @NotBlank, @Size(2-100), UNIQUE
- `description`: @Size(max=500)

## Logging

```properties
# Konfiguration in application.properties
logging.level.com.fuchsitsolutions.taskmanager=DEBUG
logging.level.org.springframework.web=INFO
logging.level.org.hibernate.SQL=DEBUG
```

Alle Services und Controller loggen wichtige Operationen auf INFO und DEBUG-Level.

## Datenbank-Profile

### H2 In-Memory (Standard)
```properties
spring.datasource.url=jdbc:h2:mem:taskdb
spring.jpa.hibernate.ddl-auto=create-drop
```

### PostgreSQL (Optional)
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=postgres"
```

Benötigt lokale PostgreSQL Instanz mit Datenbank `taskmanager`.

## Demo-Daten

Beim Start werden automatisch 3 Kategorien mit 8 Tasks geladen (via `data.sql`):
- **Lernen:** Spring Boot Grundlagen, JPA/Hibernate, Exception Handling
- **Arbeit:** Team Meeting, Code Review, Dokumentation
- **Persönlich:** Joggen, Buch lesen

## Tests

```bash
# Alle Tests laufen
./mvnw test

# Test-Abdeckung ansehen
./mvnw clean test jacoco:report
```

**Test-Typen:**
- **Integration Tests:** `*ControllerTest` mit MockMvc
- **Unit Tests:** `*ServiceTest` mit Mockito

## Convention Over Configuration

Dieses Projekt folgt Spring Boot Best Practices:
- Layered Architecture (Controller → Service → Repository)
- DTOs für API-Layer (trennt Entitäten von Schnittstelle)
- Mapper für Konvertierung
- Custom Exceptions für Business Logic
- GlobalExceptionHandler für zentrale Error-Handling

## Weitere Ressourcen

- **Spring Boot Docs:** https://spring.io/projects/spring-boot
- **JPA/Hibernate:** https://hibernate.org/orm/
- **Spring Data JPA:** https://spring.io/projects/spring-data-jpa
- **Validation:** https://beanvalidation.org/

## Lizenz

MIT License

## Kontakt

Fragen? Issues im Repository erstellen oder Entwickler kontaktieren.

---

**Viel Spaß mit dem Showcase! 🚀**
