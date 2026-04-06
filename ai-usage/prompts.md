# AI Prompts Log

This document records the prompts used during development with GitHub Copilot agent.

## Prompts Used

- Set up `build.gradle` with minimal dependencies for Spring Boot 4, Java 17, H2 in-memory database, JPA/Hibernate, Kafka, validation, and Lombok.
- Configure Kafka producer, consumer, and topic beans in a dedicated `KafkaConfig` class.
- Develop unit tests for `DinosaurService` and `DinosaurSchedulerService` using Mockito.
- Develop integration tests for the REST controller using `MockMvc` with `@EmbeddedKafka`.
- Develop container-based integration tests using Testcontainers with real PostgreSQL and Kafka containers.
- Refactor according to Hexagonal Architecture principles, separating domain, application, and infrastructure layers.
- Generate readme documentation with project overview, architecture, and setup instructions.
- Add dockerization with a `Dockerfile` and `docker-compose.yml` for the application, Kafka, and Zookeeper.