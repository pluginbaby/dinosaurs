# 🦕 Dinosaurs Microservice

A Spring Boot microservice for managing dinosaurs (CRUD) with hexagonal architecture, Kafka messaging, H2 in-memory database, and Docker containerization.

## Architecture

This project follows **Hexagonal Architecture** (Ports & Adapters):

```
src/main/java/org/froneus/dinosaurs/
├── domain/
│   ├── model/          # Domain entities (Dinosaur, DinosaurStatus, DinosaurStatusEvent)
│   ├── exception/      # Domain exceptions
│   └── port/
│       ├── in/         # Input ports (use case interfaces)
│       └── out/        # Output ports (repository & event publisher interfaces)
├── application/
│   └── service/        # Use case implementations
└── infrastructure/
    ├── config/         # Kafka configuration
    └── adapter/
        ├── in/
        │   ├── rest/       # REST controller (input adapter)
        │   └── scheduler/  # Scheduled tasks (input adapter)
        └── out/
            ├── persistence/  # JPA repository (output adapter)
            └── messaging/    # Kafka producer & consumer (output adapter)
```

## Prerequisites

- **Java 17+**
- **Docker & Docker Compose**

## Running with Docker Compose

The simplest way to run everything (app + Kafka + Zookeeper):

```bash
docker-compose up --build
```

The application will be available at `http://localhost:8080`.

## Running Locally (Development)

1. Start Kafka (using Docker Compose for dependencies only):
   ```bash
   docker-compose up zookeeper kafka
   ```

2. Run the application:
   ```bash
   ./gradlew bootRun
   ```

## API Endpoints

### Create a Dinosaur
```bash
POST /dinosaur
Content-Type: application/json

{
  "name": "Tyrannosaurus Rex",
  "species": "Theropod",
  "discoveryDate": "1902-01-01T23:59:59",
  "extinctionDate": "2030-12-31T23:59:59"
}
```
Response: `201 Created`

### Get All Dinosaurs
```bash
GET /dinosaur
```
Response: `200 OK` with list of dinosaurs

### Get Dinosaur by ID
```bash
GET /dinosaur/{id}
```
Response: `200 OK` with dinosaur details

### Update a Dinosaur
```bash
PUT /dinosaur/{id}
Content-Type: application/json

{
  "name": "Updated Name",
  "species": "Updated Species",
  "discoveryDate": "1900-01-01T00:00:00",
  "extinctionDate": "2040-12-31T23:59:59"
}
```
Response: `200 OK`

### Delete a Dinosaur
```bash
DELETE /dinosaur/{id}
```
Response: `204 No Content`

## Business Rules

| Rule | Description |
|------|-------------|
| **Unique name** | Dinosaur names must be unique |
| **Date validation** | `discoveryDate` must be before `extinctionDate` |
| **Initial status** | New dinosaurs always start as `ALIVE` |
| **EXTINCT immutable** | Cannot modify a dinosaur with `EXTINCT` status |
| **Status values** | `ALIVE`, `ENDANGERED`, `EXTINCT` |

## Scheduler

A scheduled task runs **every 10 minutes** and:

1. Marks dinosaurs as **ENDANGERED** if their `extinctionDate` is within 24 hours and they are currently `ALIVE`.
2. Marks dinosaurs as **EXTINCT** if their `extinctionDate` has passed, regardless of current status.

## Messaging (Kafka)

When a dinosaur's status changes, a message is published to the `dinosaur-status-notifications` Kafka topic:

```json
{
  "dinosaurId": 1,
  "newStatus": "ENDANGERED",
  "timestamp": "2023-10-01T09:00:00"
}
```

A consumer listens on the same topic and logs received notifications.

## Running Tests

```bash
./gradlew test
```

### Test Types

- **Unit Tests**: Test domain logic and use cases with mocked dependencies (`DinosaurServiceTest`, `DinosaurSchedulerServiceTest`)
- **Integration Tests**: Full Spring Boot tests with Testcontainers for Kafka (`DinosaurControllerIntegrationTest`)

> **Note**: Integration tests require Docker to be running (Testcontainers spins up Kafka automatically).

## Tech Stack

| Technology | Purpose |
|-----------|---------|
| Spring Boot 4.0 | Application framework |
| Spring Data JPA | Data persistence |
| H2 Database | In-memory database |
| Apache Kafka | Event messaging |
| Testcontainers | Integration test infrastructure |
| JUnit 5 (Jupiter) | Testing framework |
| Lombok | Boilerplate reduction |
| Docker | Containerization |

