# ADR 001 · Modular backend with Spring MVC

**Status** Accepted

## Context

Public registration creates an account, a customer and a subscription ticket. Failure to issue the ticket must roll back the entire registration. The exercise requires JPA or Hibernate and separate containers for the backend and frontend.

## Decision

Package Angular and the Spring Boot API separately. Organize the backend around identity, customers, queue management and billing within one process. Controllers adapt HTTP requests and application services define transaction boundaries. Share infrastructure for the authenticated actor, pagination and error handling.

JPA and JDBC make blocking calls. Spring MVC accommodates them directly. WebFlux would require isolating these calls from event loop threads. Running each capability as a microservice would also require coordinating failures across processes.

Every module follows the same layout. `domain` holds business rules and error catalogs and depends only on Java. `application` holds the use cases, called directly by controllers, and `application/port` the outbound interfaces they need. `adapter/inbound/http` maps generated requests with MapStruct. `adapter/outbound` implements the ports with JDBC, JPA, SMTP or Spring Security. `shared` contains cross-module pieces and `configuration` composes them. Spring's `@Service` and `@Transactional` are accepted in the application layer. Inbound interfaces are omitted because each would have a single implementation.

Each error is an enum constant that binds its code, HTTP status and public message. Common errors live in [CommonError](../../Backend/src/main/java/com/managementcustomerservice/shared/domain/CommonError.java), and business errors in the domain package of their module. `Problem` only accepts a catalog entry.

## Consequences and verification

The backend scales and ships as one unit. A common database supports local transactions but makes cross-module dependencies easy to introduce. [Customers.register](../../Backend/src/main/java/com/managementcustomerservice/customer/application/Customers.java) calls identity and issues a subscription ticket through the queue port within the registration transaction.

Force a duplicate identification number during registration and verify that neither a new account nor an extra ticket remains.

[ArchitectureTest](../../Backend/src/test/java/com/managementcustomerservice/ArchitectureTest.java) enforces the layers and keeps adapters private to their module. [ErrorCatalogTest](../../Backend/src/test/java/com/managementcustomerservice/shared/adapter/inbound/http/ErrorCatalogTest.java) compares the catalog with the contract.
