# ADR 001 · Modular backend with Spring MVC

**Status** Accepted

## Context

Public registration creates an account, a customer and a subscription ticket. Failure to issue the ticket must roll back the entire registration. The exercise requires JPA or Hibernate and separate containers for the backend and frontend.

## Decision

Package Angular and the Spring Boot API separately. Organize the backend around identity, customers, queue management and billing within one process. Controllers adapt HTTP requests and application services define transaction boundaries. Share infrastructure for the authenticated actor, pagination and error handling.

JPA and JDBC make blocking calls. Spring MVC accommodates them directly. WebFlux would require isolating these calls from event loop threads. Running each capability as a microservice would also require coordinating failures across processes.

## Consequences and verification

The backend scales and ships as one unit. A common database supports local transactions but makes cross-module dependencies easy to introduce. [Customers.register](../../Backend/src/main/java/com/managementcustomerservice/customer/Customers.java) calls identity and writes directly to the tickets table. Before extracting queue management, encapsulate ticket issuance and define how to compensate for partial registration.

Force a duplicate identification number during registration and verify that neither a new account nor an extra ticket remains.
