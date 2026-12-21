# Architecture decisions

**[Verification results, known limits and change map](HANDOFF.md)**

Each record documents a design choice for the technical exercise. Acceptance records the design decision. Functional coverage is verified separately.

| ADR | Decision | Primary reason |
| --- | --- | --- |
| [001](001-architecture.md) | Modular hexagonal backend with Spring MVC | Keep rules independent and registration within one transaction |
| [002](002-contract.md) | Shared OpenAPI contract | Coordinate Spring, Angular and Postman |
| [003](003-persistence.md) | PostgreSQL with JPA, SQL and Liquibase | Prevent duplicate numbers and concurrent service at a register |
| [004](004-authentication.md) | Spring Security with JWT and revocable sessions | Enforce identity and permissions in the API |
| [005](005-workflows.md) | Ticket lifecycle and contract history | Keep settlement atomic and preserve prior agreements |
| [006](006-client.md) | Angular structure, forms and visual language | Share forms and lists, and keep each area separate |
| [007](007-verification.md) | Server-free verification | Separate fast checks from runtime acceptance |
| [008](008-observability.md) | Actuator and OpenTelemetry | Follow a request through metrics, traces and logs |

When a decision changes, add a new record explaining why. Mark the previous one as superseded and link the two records to preserve the context.
