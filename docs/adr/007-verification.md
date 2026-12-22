# ADR 007 · Verification without booting the stack

**Status** Accepted for the first iteration

## Decision

Keep default verification independent of running services. Use Gradle, JUnit, Mockito, MockMvc, ArchUnit, JaCoCo and PIT for Java. Use Vitest and the Angular production build for the client. Do not introduce Testcontainers. Compose is a delivery option for evaluators.

| Command from the repository root | Evidence | Boundary |
| --- | --- | --- |
| `./gradlew check jacocoTestReport bootJar` | Java compilation, unit tests, HTTP binding, architecture checks, executable JAR | No full application context or live database |
| `./gradlew :Backend:pitest` | Mutation testing of domain classes with RulesTest tests | Not whole-application coverage |
| `npm run check` | Client tests and compilation | No visual or network acceptance |
| `./gradlew :Backend:integrationTest` | Liquibase, Hibernate validation, concurrent numbering and the role workflow over HTTP against a dedicated local database | Explicit opt-in, never part of check |

On Windows use `.\gradlew.bat` and `npm.cmd`. The [contract example test](../../Backend/src/test/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest/ContractExamplesTest.java) reads the packaged OpenAPI file and submits each example to standalone MockMvc. Mocks isolate storage and selected services. It checks routing, success status, request IDs and page structure. It does not establish authorization, SQL correctness or complete JSON schema conformance.

The [database suite](../../Backend/src/test/java/com/managementcustomerservice/integration/PostgresIntegrationTest.java) refuses URLs outside the named local test database. It applies the changesets and increments a test counter. Use separate credentials. Never point it at a shared database. Inspect [query plans](../database/plans.sql) against representative data before adding indexes. Compare actual rows, buffer reads and timings, including the count query.

## Consequences

Keep deployment and runtime acceptance separate from compilation. Mock tests are not evidence of SMTP delivery, Postman execution, real concurrency or Docker connectivity. The [Check workflow](../../.github/workflows/check.yml) runs all of them, including the PostgreSQL suite, on pull requests and pushes to main.
