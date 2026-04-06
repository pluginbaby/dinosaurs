# AI Usage Explanation

## What AI was used for

Mostly for initial project setup: build configuration, dependency management, Kafka configuration, and boilerplate code generation. Finally, I generated a readme with instructions on how to run the application and a brief overview of the architecture.

## Suggestions that were discarded

Some business rules were originally placed in the service layer and had to be moved into the `Dinosaur` domain model itself. Endpoint routes were corrected to follow REST conventions, and several refactors were applied to improve naming and code organization.

## How generated code was validated

Integration tests were run using Testcontainers with real PostgreSQL and Kafka containers. Additionally, the application was started locally and all endpoints were tested manually.
