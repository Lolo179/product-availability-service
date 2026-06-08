# AI Agent Instructions

## Project

This is a Java 21 Spring Boot 3 backend microservice named product-availability-service.

The service checks product availability for a specific store using a contract-first REST API.

## Architecture

Use pragmatic hexagonal architecture.

Layers:

- domain: pure business rules and domain models
- application: use cases, commands, results, ports
- infrastructure.in.rest: REST adapters and generated OpenAPI code
- infrastructure.out.persistence: database adapters
- infrastructure.config: Spring configuration

## Hard Rules

- Do not put business logic in controllers.
- Do not expose JPA entities through REST.
- Do not use OpenAPI generated DTOs in application or domain.
- Do not use Spring annotations in domain.
- Do not add Kafka unless explicitly requested.
- Do not add dependencies without explaining why.
- Do not create generic abstractions without current need.
- Do not generate implementation code when the task is only planning or reviewing.

## OpenAPI

- Contract-first.
- OpenAPI generated APIs and models must stay under infrastructure.in.rest.generated.
- REST adapter maps generated DTOs to application commands/results.
- Application layer must not import generated OpenAPI classes.

## Testing

- Unit tests for domain rules.
- Unit tests for application use cases.
- Controller tests for validation and HTTP semantics.
- Avoid tests that only verify mocks.
- Do not test getters/setters.
- Tests must verify behavior.

## Product Availability Rules

- Duplicated productIds are ignored.
- Response preserves order of first occurrence.
- HTTP 200 means technical success.
- item.status means functional product availability.
- reason is absent for AVAILABLE.
- reason is required for LIMITED, UNAVAILABLE and UNKNOWN.

## Before Modifying Code

For non-trivial changes:
1. inspect the project
2. summarize current state
3. propose plan
4. list files to modify
5. identify risks
6. wait for approval