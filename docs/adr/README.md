# Architecture decisions

Each record documents a design choice for the technical exercise. Acceptance records the design decision. Functional coverage is verified separately.

| ADR | Decision | Primary reason |
| --- | --- | --- |
| [001](001-architecture.md) | Modular backend with Spring MVC | Keep registration within one transaction |
| [002](002-contract.md) | Shared OpenAPI contract | Coordinate Spring, Angular and Postman |
| [003](003-persistence.md) | PostgreSQL with JPA, JDBC and Flyway | Prevent duplicate numbers and concurrent service at a register |
| [004](004-authentication.md) | Spring Security with JWT and revocable sessions | Enforce identity and permissions in the API |

When a decision changes, add a new record explaining why. Mark the previous one as superseded and link the two records to preserve the context.
