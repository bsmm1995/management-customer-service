# Architecture decisions

**[Resume development: verified status, known gaps and next steps](HANDOFF.md)**

Each record documents a design choice for the technical exercise. Acceptance records the design decision. Functional coverage is verified separately.

| ADR | Decision | Primary reason |
| --- | --- | --- |
| [001](001-architecture.md) | Modular backend with Spring MVC | Keep registration within one transaction |
| [002](002-contract.md) | Shared OpenAPI contract | Coordinate Spring, Angular and Postman |
| [003](003-persistence.md) | PostgreSQL with JPA, JDBC and Flyway | Prevent duplicate numbers and concurrent service at a register |
| [004](004-authentication.md) | Spring Security with JWT and revocable sessions | Enforce identity and permissions in the API |
| [005](005-workflows.md) | Ticket lifecycle and contract history | Keep settlement atomic and preserve prior agreements |
| [006](006-client.md) | Angular workspace and CSV imports | Share controls and keep resource queries paginated |
| [007](007-verification.md) | Server-free verification | Separate fast checks from runtime acceptance |

When a decision changes, add a new record explaining why. Mark the previous one as superseded and link the two records to preserve the context.
