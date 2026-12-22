# ADR 001 · Modular hexagonal backend with Spring MVC

**Status** Accepted

## Context

Public registration creates an account, a customer and a subscription ticket. Failure to issue the ticket must roll back the entire registration. The exercise requires JPA or Hibernate and separate containers for the backend and frontend.

## Decision

Package Angular and the Spring Boot API separately. Run the backend as one process divided into modules: `identity`, `customer`, `queue`, `billing` and `reporting`. `shared` holds what every module needs.

Every module has the same three layers.

| Package | Holds | May depend on |
| --- | --- | --- |
| `domain/model`, `domain/exception` | Aggregates, value objects, rules and error catalogs | Java and Lombok |
| `application/port/in` | One interface for each group of use cases | Domain |
| `application/port/out` | Interfaces that the use cases need from the outside | Domain |
| `application/service`, `application/dto` | Package-private use cases, commands and views | Domain and ports |
| `infrastructure/adapter/in/rest` | Controllers that implement the generated OpenAPI interfaces, and their MapStruct mappers | Input ports |
| `infrastructure/adapter/out` | JPA, SQL, mail and security implementations of the output ports | Output ports |
| `infrastructure/integration` | Adapters that serve an output port of another module | Both modules |
| `infrastructure/config` | Spring configuration and typed properties | Any layer of the module |

Domain aggregates and JPA entities are separate classes. An entity never leaves its persistence package. Spring's `@Service` and `@Transactional` are accepted in the application layer because a use case is the transaction boundary.

Modules call each other through input ports. When a call would close a cycle, the caller declares an output port and the other module implements it in `infrastructure/integration`. [ContractStatusAdapter](../../Backend/src/main/java/com/managementcustomerservice/billing/infrastructure/integration/ContractStatusAdapter.java) is one example.

Domain errors carry a [kind](../../Backend/src/main/java/com/managementcustomerservice/shared/domain/exception/ErrorKind.java), such as conflict or not found, and no HTTP status. The [exception handler](../../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest/GlobalExceptionHandler.java) translates the kind into an HTTP status and the shared error envelope.

## Alternatives

JPA makes blocking calls, which Spring MVC accommodates directly with virtual threads. WebFlux would require isolating those calls from event loop threads. Running each module as a service would require coordinating failures across processes.

## Consequences and verification

The backend scales and ships as one unit. Separate entities and aggregates cost one mapper for each module, which MapStruct generates.

[ArchitectureTest](../../Backend/src/test/java/com/managementcustomerservice/ArchitectureTest.java) enforces the layers, the package-private services and the absence of cycles. [ErrorCatalogTest](../../Backend/src/test/java/com/managementcustomerservice/shared/domain/exception/ErrorCatalogTest.java) checks the error codes. Force a duplicate identification during registration and verify that neither a new account nor an extra ticket remains.
