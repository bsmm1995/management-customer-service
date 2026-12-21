# Verification results and known limits · 21 December 2026

Start with the [decision index](README.md), the [acceptance checklist](../requirements.md) and the [setup guide](../../README.md). Update this file after each verification round.

## Results

| Check | Result | Evidence on a local rebuild |
| --- | --- | --- |
| Gradle check and bootJar | 132 tests passed, including every OpenAPI example | Backend/build/reports/tests/test/index.html |
| PostgreSQL suite | 7 tests passed: migrations, concurrent numbering, audit and the journey by role compared with the contract | Backend/build/reports/tests/integrationTest/index.html |
| JaCoCo, both suites, excluding generated contract classes | 896/1020 lines (87.8%), 177/244 branches (72.5%) | Backend/build/reports/jacoco/test/html/index.html |
| PIT domain scope | 20/21 mutations killed, one without coverage | Backend/build/reports/pit/index.html |
| Angular | 18 tests passed and the production build passed within budget | Frontend/dist/web/browser |
| Compose | Images built, V001–V004 applied to an empty database, all services available | `docker compose ps` |
| Postman | The 52 requests returned the expected status on a new installation, sent by a script that reads the collection | [Collection](../../postman/customer-service.postman_collection.json) |

A browser walkthrough covered the four roles: approval, assignment, recovery of a register after a reload, the five ticket types, catalog and register maintenance, contract archiving, payment voiding, CSV import, self-registration and password reset through Mailpit. Text contrast was measured in light and dark mode on the customer and ticket screens. A 375 px viewport showed no horizontal overflow on the customer screen.

## Known limits

- Branch coverage is below the 80% goal. The remaining branches are mostly rejected operations in the persistence adapters.
- Public endpoints have a login lockout and a reset cooldown but no general request throttling.
- Query plans have not been measured with representative volumes. Use the [plan probes](../database/plans.sql) before changing indexes.
- CSV rows are committed one by one, so an import can succeed partially.
- PrimeNG displays a license notice until `PRIMEUI_LICENSE` is provided.
- Flyway reports that PostgreSQL 19 is newer than the latest version it has verified. All migrations apply correctly.

## Change map

- Contract changes start in docs/openapi.yaml. Run `./gradlew :Backend:openApiGenerate :Backend:angularClient`. Java artifacts live under Backend/build. Commit the Angular client under Frontend/src/api and update Postman, examples and the checklist together.
- Server modules live in Backend/src/main/java/com/managementcustomerservice and share the layout described in [ADR 001](001-architecture.md).
- Angular routes live in Frontend/src/app/app.routes.ts. The workspace uses operations.ts for the actions of each role, desk.ts for lists, record-form.ts for dialogs and lookups.ts for selectors.
- After a change, run the [verification commands](007-verification.md) and record the results here.
