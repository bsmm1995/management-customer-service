# Verification results and known limits · 21 December 2026

Start with the [decision index](README.md), the [acceptance checklist](../requirements.md) and the [setup guide](../../README.md). Update this file after each verification round.

## Results

| Check | Result | Evidence on a local rebuild |
| --- | --- | --- |
| Gradle check | 239 tests passed, including every OpenAPI example and the architecture rules | Backend/build/reports/tests/test/index.html |
| PostgreSQL suite | 11 tests passed: changesets, concurrent numbering, audit and the journey by role compared with the contract | Backend/build/reports/tests/integrationTest/index.html |
| JaCoCo, both suites, without generated classes | 993/1061 lines (93.6%), 229/257 branches (89.1%) | Backend/build/reports/jacoco/test/html/index.html |
| PIT domain scope | 127/128 mutations killed | Backend/build/reports/pit/index.html |
| Angular | 31 tests passed and the production build passed within budget | Frontend/dist/web/browser |
| Compose | Images built, changesets applied to an empty database, every service available | `docker compose ps` |
| Authorization | 168 combinations of operation and role that must fail returned 401 or 403 | Sent to the running stack |
| Postman | The 52 requests returned the expected status on an empty database, sent by a script that reads the collection | [Collection](../../postman/customer-service.postman_collection.json) |
| Error envelope | Failures raised by controllers, filters, Tomcat and nginx returned `meta` and `error`, and their request identifiers appeared in the logs | Raw requests sent to both ports |
| Swagger UI | 52 operations and their schemas rendered without console errors, and sign-in ran from the page | `/docs.html` |

A browser script registered a customer in three steps, assigned the ticket as manager, and opened the register, served the ticket and signed the contract as cashier. Another one measured the public pages and the main sections of each role in light and dark schemes. Text contrast met WCAG AA and no page overflowed at 1440 px or 360 px.

## Known limits

- Rate limits count in the memory of one instance. Use a shared store before adding replicas.
- Query plans have not been measured with representative volumes. Use the [plan probes](../database/plans.sql) before changing indexes.
- CSV rows are committed one by one, so an import can succeed partially.
- PrimeNG displays a license notice until `PRIMEUI_LICENSE` is provided.
- Usernames and email addresses stay reserved after an account is retired, to keep the audit trail unambiguous.

## Change map

- Contract changes start in docs/openapi.yaml. Run `./gradlew :Backend:compileJava :Backend:angularClient`. Java artifacts live under Backend/build. Commit the Angular client under Frontend/src/api and update Postman, examples and the checklist together.
- Server modules live in Backend/src/main/java/com/managementcustomerservice and share the layout described in [ADR 001](001-architecture.md).
- The client structure is described in [ADR 006](006-client.md).
- After a change, run the [verification commands](007-verification.md) and record the results here.
