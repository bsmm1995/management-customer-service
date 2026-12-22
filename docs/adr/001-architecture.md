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
| `application/service` | Package-private use cases | Domain and ports |
| `application/dto/command`, `application/dto/query`, `application/dto/view` | Input of an operation, criteria of a read and read models | Domain |
| `infrastructure/adapter/in/rest/controller` | Controllers that implement the generated OpenAPI interfaces | Input ports |
| `infrastructure/adapter/in/rest/mapper` | MapStruct mappers between the contract and the application | Commands, views and domain |
| `infrastructure/adapter/out/persistence/adapter` | JPA and SQL implementations of the output ports | Output ports |
| `infrastructure/adapter/out/persistence/entity` | JPA entities | Domain values |
| `infrastructure/adapter/out/persistence/mapper` | MapStruct mappers between entities and the domain | Domain and views |
| `infrastructure/adapter/out/persistence/repository` | Spring Data repositories | Entities |
| `infrastructure/adapter/out/mail`, `infrastructure/adapter/out/security` | Mail, password and token implementations of the output ports | Output ports |
| `infrastructure/adapter/out/integration` | Adapters that serve an output port of another module | Both modules |
| `infrastructure/config` | Spring configuration and typed properties | Any layer of the module |

A module only has the folders it needs. `shared` splits its HTTP adapter into `error`, `filter`, `response` and `trace`, and its persistence support into `audit`, `entity` and `query`.

Domain aggregates and JPA entities are separate classes. Entities, repositories and mappers are public because Java has no visibility between sibling packages. An architecture rule keeps them inside `persistence`, while the adapters stay package-private. Spring's `@Service` and `@Transactional` are accepted in the application layer because a use case is the transaction boundary.

Modules call each other through input ports. When a call would close a cycle, the caller declares an output port and the other module implements it in `infrastructure/adapter/out/integration`. [ContractStatusAdapter](../../Backend/src/main/java/com/managementcustomerservice/billing/infrastructure/adapter/out/integration/ContractStatusAdapter.java) is one example.

Domain errors carry a [kind](../../Backend/src/main/java/com/managementcustomerservice/shared/domain/exception/ErrorKind.java), such as conflict or not found, and no HTTP status. The [exception handler](../../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest/error/GlobalExceptionHandler.java) translates the kind into an HTTP status and the shared error envelope.

## Alternatives

JPA makes blocking calls, which Spring MVC accommodates directly with virtual threads. WebFlux would require isolating those calls from event loop threads. Running each module as a service would require coordinating failures across processes.

## Consequences and verification

The backend scales and ships as one unit. Separate entities and aggregates cost one mapper for each module, which MapStruct generates.

[ArchitectureTest](../../Backend/src/test/java/com/managementcustomerservice/ArchitectureTest.java) enforces the layers, the folder of each kind of class, the package-private services and adapters, and the absence of cycles. [ErrorCatalogTest](../../Backend/src/test/java/com/managementcustomerservice/shared/domain/exception/ErrorCatalogTest.java) checks the error codes. Force a duplicate identification during registration and verify that neither a new account nor an extra ticket remains.
