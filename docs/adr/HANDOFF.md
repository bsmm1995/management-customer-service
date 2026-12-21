# Engineering handoff · 21 December 2026

**Resume here.** This is a development checkpoint, not a release. The last code and test commits before this note are `58d8579` and `9e086db`. All project work is consolidated on `main`. The previous parallel work is included in this checkout. No other conversation is required.

## Working agreement

- Run `git pull --ff-only` on the current branch before repository analysis or edits. Report a failure before relying on the checkout. The owner explicitly overrode the default branch policy for this exercise. Use only main. Do not create branches. Preserve local changes and commit only the intended paths. Verify the existing Git identity is Bladimir Minga, contacto@bsmminnovations.com.
- The owner reserved the first application launch. Do not start localhost services, run the database suite, launch Docker, build images or execute a deployment without renewed authorization. Do not approve or merge PRs. No production deletion. Inspect automation before publishing.
- Prefer Gradle. Keep a single backend. Retain contract-first generation, English code and docs, Spanish UI, brief comments, no emojis. The five-page source exercise is outside Git in the owner's Downloads folder under `PRUEBA ASPIRANTES JAVA SPRINGBOOT & ANGULAR 004 (1) (1).pdf`. Its submission instructions do not authorize sending email.
- Start with the [decision index](README.md), [acceptance checklist](../requirements.md), [root setup](../../README.md) and [OpenAPI](../openapi.yaml). Keep this file current after each verification round.

## Verified before handoff

| Check | Result | Evidence on a local rebuild |
| --- | --- | --- |
| Gradle check and bootJar | Passed, 84 tests including 41 OpenAPI examples | Backend/build/reports/tests/test/index.html |
| JaCoCo excluding generated contract classes | 360/557 lines (64.6%), 62/132 branches (47.0%) | Backend/build/reports/jacoco/test/html/index.html |
| PIT domain scope | 12/12 mutations killed, 19/19 lines in mutated classes | Backend/build/reports/pit/index.html |
| Angular | 11 tests passed and production build passed, initial JS and CSS 356.07 kB | Frontend/dist/web/browser |
| Postman | 41 operations reviewed statically | [Collection](../../postman/customer-service.postman_collection.json) |

The application, UI, SMTP and Docker stack were never started. A portable PostgreSQL instance was briefly initialized and started before the no-start instruction, then stopped. No application migrations or acceptance tests ran against it. Its ignored local files under `.tools/pg19` are not part of the deliverable. Never commit local credentials. No deployment, email submission, code-quality server scan or browser walkthrough occurred.

## Next work, in priority order

### 1. Safe work before permission to run

1. Close the JaCoCo gap against the agreed 85% line and 80% branch goals. Largest uncovered areas are Customers, Accounts, PostgresCounters, PostgresLedger, SecurityConfiguration, Actor and Database. Test invalid input boundaries, denied ownership, password reset expiry and replay, role transitions, invalid ticket states, paging edge cases, rollback and CSV failures. Keep generated code excluded. Do not broaden exclusions to meet targets.
2. Harden HTTP boundaries. Verify Spring Boot 4 rejects unknown fields, numeric enums, coercion, invalid dates and excess decimal places. Add explicit checks where generator constraints are insufficient. Add API request size limits and request throttling for public endpoints. Login lockout and reset cooldown exist, but the documented 429 is not comprehensively enforced. Ensure malformed JSON, unsupported methods, security failures and unknown routes share the agreed error envelope. Remove the unused legacy ErrorDto once verified. Check the nine audit fields, especially IP handling through trusted proxies.
3. Complete the architecture pass. Queue and billing use ports. Customer service still owns JPA queries and accepts generated HTTP DTOs. Identity mixes JDBC with use cases. Move persistence behind focused ports and map request DTOs at the edge, preserving transaction boundaries and tests. Extend ArchUnit to prevent cross-module adapter imports. Address Gradle deprecations with `--warning-mode all`. JDK 25 is the configured local baseline. Recheck newer stable JDK support, CI and PIT together. Do not claim all dependencies are latest or Sonar-clean without evidence.
4. Review functional assumptions in [ADR 005](005-workflows.md). The administrative archive operation exists in the API but is not exposed as an admin screen. Verify whether further catalog CRUD is required for the evaluator's “each table” wording. Postman covers public business operations, not direct writes to internal security, counter or audit tables. No direct table administration should be exposed without an explicit requirement.
5. Improve usability. Refresh welcome counts after writes, show current cashier assignment and register ownership, offer searchable plan and method selectors, validate CSV error feedback and localize remaining catalog values. Inspect phone leading zeros, route reuse, narrow layouts and empty pages. CSV imports are sequential and can partially succeed. No XLSX support was promised. Fix duplicate action submissions and stale state if found. Run dependency and static analysis, report remaining issues and review the manual CI workflow.

### 2. Once local startup is authorized

1. Prepare isolated PostgreSQL databases using the [setup guide](../../README.md). Start with an empty test database. Check Flyway V001–V004, pg_trgm permissions, SQL function signatures, audit triggers, inet mapping, optimistic version and Hibernate schema validation. Run `:Backend:integrationTest`. No Testcontainers.
2. Exercise startup and token validation before UI work. Use unique synthetic accounts and the local mail catcher. The only bootstrapped account is operator1. Seeded registers, service plans and methods come from V001. Create a manager and cashier via the administrator. Validate recovery, approval, blocking and revocation, including invalid tokens and cross-customer access.
3. Follow the [role walkthrough](../../README.md#walkthrough) with separate browser sessions. Run Postman operation by operation. Test duplicate registration rollback, two cashiers competing for a register, expired sessions during active work, reassignment and all five ticket types. Verify contract dates, payment precision and dashboard totals in America/Guayaquil. Capture status and request ID, never secrets.
4. Execute [plan probes](../database/plans.sql) on representative synthetic data and compare them with actual generated SQL. Record timings, row estimates and buffers before changing indexes. No query plan evidence exists yet.
5. Only with separate permission, validate Compose on a clean machine. Check image availability, PostgreSQL volume layout, backend readiness, nginx routing, OpenAPI assets and Mailpit. Delivery files exist but have not been built or run. Record any corrections in a new migration or ADR as appropriate.

## Change map

- Contract changes start in docs/openapi.yaml. Run `./gradlew :Backend:openApiGenerate :Backend:angularClient`. Java artifacts live under Backend/build. Commit Angular client changes under Frontend/src/api and update Postman, examples and the checklist together.
- Main server sources live in Backend/src/main/java/com/managementcustomerservice. Inspect identity/application/Accounts, customer/Customers, queue/application/CounterService, billing/application/BillingService and adapter/inbound/http/Responses. The generated interfaces use a Gradle compatibility step to replace deprecated Spring Nullable imports.
- Angular routes live in Frontend/src/app/app.routes.ts. The shared workspace uses operations.ts, desk.ts and fields.ts. Session state is in memory. Frontend/proxy.conf.json forwards development requests. Compose uses Frontend/nginx.conf.
- Re-run the [server-free verification commands](007-verification.md) after changes and record counts. Distinguish mock results from runtime acceptance. Keep optional database tests separate from the fast suite.
