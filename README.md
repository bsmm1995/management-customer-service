# Customer service

A Spring MVC backend and Angular console for an Ecuadorian internet provider. A manager assigns staff and tickets to registers. A cashier opens an exclusive session, starts a ticket and completes it by recording the corresponding business operation. Customer registration issues the first subscription ticket in the same database transaction.

- [Requirements and acceptance checklist](docs/requirements.md)
- [Architecture decisions](docs/adr/README.md)
- [Decisions about the exercise](docs/decisions.md): how each open point was read and why each addition exists
- [Snyk evidence](docs/security.md)
- [OpenAPI contract](docs/openapi.yaml) and [Postman collection](postman/customer-service.postman_collection.json)
- [PostgreSQL schema](Backend/src/main/resources/db/changelog/001-schema.sql) and [stored functions](Backend/src/main/resources/db/changelog/002-functions-and-triggers.sql)
- [Index definitions](Backend/src/main/resources/db/changelog/003-indexes.sql) and [query analysis](docs/database/plans.sql)
- [Excel and CSV import formats](Frontend/README.md)

## Quick start with Docker

Copy [.env.example](.env.example) to `.env`, replace its sample values and run:

```powershell
docker compose up --build --detach --wait
```

```powershell
npm.cmd run demo
```

The second command creates one account for each role and a sample day through the API. It writes the generated names and passwords to `.env.demo`, which Git ignores. Run it once on an empty installation.

| Address | What it serves |
| --- | --- |
| http://localhost:8080 | Web application |
| http://localhost:8080/docs.html | Swagger UI, with the contract at `/openapi.yaml` |
| http://localhost:8080/api/v1 | API through the web proxy |
| http://localhost:8081 | API and Actuator without the proxy |
| http://localhost:8081/actuator/health | Health with liveness and readiness probes |
| http://localhost:8081/actuator/metrics | Metrics, also in Prometheus format at `/actuator/prometheus` |
| http://localhost:8025 | Mailpit, which receives the password reset messages |

Every port is published on the loopback address only. Use synthetic data.

## Structure

```text
Backend/src/main/java/.../{identity,customer,queue,billing,reporting,shared}
  domain           rules, aggregates and errors, without frameworks
  application      port/in, port/out, use cases, commands and views
  infrastructure   adapter/in/rest/{controller,mapper}, adapter/out/persistence/{adapter,entity,mapper,repository},
                   adapter/out/{integration,mail,security} and config
Frontend/src/app
  core             session, guards, interceptor, theme
  layout           public and signed-in frames
  shared           forms, record lists and visual components
  features         one folder for each business area
docs/openapi.yaml  contract that generates the Spring interfaces and the Angular client
```

[ADR 001](docs/adr/001-architecture.md) explains the dependency rules, and `ArchitectureTest` enforces them.

## Configuration

Read secrets from the process environment. Compose can also load an untracked root `.env`. For local development, export the same values before starting Gradle. The initial account is `operator1`. Changing the environment later does not reset its password.

| Variable | Value |
| --- | --- |
| DB_USER, DB_PASSWORD | PostgreSQL role and password for a dedicated database |
| ADMIN_EMAIL | Administrator recovery address |
| ADMIN_PASSWORD | 12–30 characters including an uppercase letter and a digit |
| JWT_KEY | Base64 of at least 32 random bytes. Use a separate secret per installation. |
| DB_URL | Defaults to `jdbc:postgresql://localhost:5432/customer_service` outside Compose |
| SMTP_HOST, SMTP_PORT | Local mail catcher, defaults to localhost and 1025 |
| PRIMEUI_LICENSE | Optional PrimeUI key, applied when the web image is built. PrimeNG 22 shows a license notice without one. |
| ADMIN_USERNAME | Initial administrator, `operator1` by default |
| OTEL_EXPORT_ENABLED, OTEL_ENDPOINT | OTLP export of metrics and traces. Off by default. Point the endpoint at the corporate collector. |
| TRACE_SAMPLING | Fraction of requests traced, 1.0 by default |
| PUBLIC_URL | URL used in password reset emails. Defaults to the Angular development server locally and the web proxy in Compose. |

Generate a development key in PowerShell 7 with `$env:JWT_KEY = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))`.

## Local development

Use JDK 25, Node.js 26.15.1 and npm 11. The Gradle wrapper pins the build tool. Prepare an empty PostgreSQL database named `customer_service` with permission to create the `pg_trgm` extension. Liquibase runs before Hibernate validates the schema. Keep applied changesets immutable.

From the repository root, use separate terminals for the API and UI.

```powershell
$env:SERVER_PORT = '8081'; .\gradlew.bat :Backend:bootRun
```

```powershell
npm.cmd ci
npm.cmd start
```

Open [the console](http://localhost:4200) or [Swagger UI](http://localhost:8081/docs.html). The development proxy forwards API requests to port 8081, so start the API with `SERVER_PORT=8081`. Use a local SMTP catcher to inspect reset links.

## Observability

Actuator serves `health`, `info`, `metrics` and `prometheus` without a token. `liquibase` needs the token of an administrator. The web proxy publishes none of them.

Every response has an `X-Request-Id` header, and bodies repeat it in `meta.requestId`. Use it to find the log lines of a request:

```powershell
docker compose logs backend | Select-String "<requestId>"
```

To export metrics and traces through OpenTelemetry, set `OTEL_EXPORT_ENABLED=true` and `OTEL_ENDPOINT` to the address of your collector. [ADR 008](docs/adr/008-observability.md) records the decision.

## Walkthrough

1. Sign in as `operator1`. Create one manager and one cashier. Review the plans, payment methods and registers. Staff proposed by a manager require administrator approval.
2. Register a customer from the login page. The first ticket requests a subscription. Each account uses its own browser session.
3. As manager, assign the cashier to a register. Assign the waiting ticket to that register and cashier.
4. As cashier, open the register and start the ticket. Choose the plan, the payment method and a future end date, then confirm the summary to complete the subscription.
5. Request another ticket for a payment, plan replacement, method change or cancellation. A replacement preserves the original end date. Finish work before closing the register.
6. After reloading the browser, sign in again and use Retomar caja to recover the register left open by the earlier session.

Business dates use America/Guayaquil. API timestamps are UTC. Search parameters are `page`, `size` and optional `search`. Exact customer identification uses a request body. Send the response request ID when reporting errors.

## Verification

```powershell
.\gradlew.bat check jacocoTestReport bootJar
.\gradlew.bat :Backend:pitest
npm.cmd run check
```

The default tests run without a database, listener or Docker. PIT targets domain rules. JaCoCo excludes the classes that OpenAPI and MapStruct generate. Regenerate the Angular client after changing the contract with `.\gradlew.bat :Backend:angularClient`. Java interfaces are generated during compilation.

For the optional PostgreSQL suite, provide a separate local database in `TEST_DB_URL` (for example `jdbc:postgresql://127.0.0.1:5432/customer_service_test`), `TEST_DB_USER` and `TEST_DB_PASSWORD`. Run `.\gradlew.bat :Backend:integrationTest` against an already running test instance. This applies the changesets, increments the numbering sequence and leaves synthetic records in that database. Run `jacocoTestReport` afterwards to include it in the coverage report. It never starts PostgreSQL or containers.

## Known limits

- Five failed attempts lock an account for ten minutes, also for its owner. A lock for each address would avoid it at the cost of more state.
- Rate limits count in the memory of one instance. Use a shared store before adding replicas.
- Query plans have not been measured with representative volumes. Use the [plan probes](docs/database/plans.sql) before changing indexes.
- Imported rows are committed one by one, so an import can succeed partially.
- Usernames and email addresses stay reserved after an account is retired, to keep the audit trail unambiguous.
