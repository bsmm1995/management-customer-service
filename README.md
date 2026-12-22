# Customer service

Counter service for an internet provider in Ecuador: staff and customer accounts, cash registers, tickets, contracts and payments. The backend uses Java 25 and Spring Boot, the web application uses Angular and PrimeNG, and the data lives in PostgreSQL.

## Quick start

You need Docker with Compose, and ports 8080, 8081 and 8025 free. The first build downloads its dependencies and takes several minutes.

1. Copy the sample configuration. Its values work without changes on your own computer.

   ```shell
   cp .env.example .env
   ```

2. Build and start everything.

   ```shell
   docker compose up --build --detach --wait
   ```

   If it reports that the backend is unhealthy, run `docker compose logs backend`. The message `password authentication failed` means that the database of an earlier installation is still there with another password. Run `docker compose down --volumes`, which erases its data, and repeat this step.

3. Open http://localhost:8080 and sign in with the `ADMIN_USERNAME` and `ADMIN_PASSWORD` of your `.env`.

4. Optional: to get one account for each role, create them in the application or run the `Start here` folder of the [Postman collection](docs/postman/customer-service.postman_collection.json). The usernames and passwords are in the body of its requests.

To stop, run `docker compose down`. Add `--volumes` to erase the data too. The database and the administrator keep the passwords of the first start, so erase the data if you change them in `.env`.

| Address | What it serves |
| --- | --- |
| http://localhost:8080 | Web application |
| http://localhost:8080/docs.html | Swagger UI, with the contract at `/openapi.yaml` |
| http://localhost:8080/api/v1 | API through the web proxy |
| http://localhost:8025 | Mailpit, the mailbox that receives the password reset messages |
| http://localhost:8081 | API without the proxy, with `/actuator/health` and `/actuator/metrics` |

Every port is published on the loopback address only.

To use Postman, import the [collection](docs/postman/customer-service.postman_collection.json) and run its `Start here` folder. It creates a sample account per role, signs in with all of them and fills the variables, so any other request can be sent. The administrator password in the body of the sign-in request is the one of `.env.example`. If your `.env` has another `ADMIN_PASSWORD`, change it there.

## Where to find each deliverable

| Deliverable | Location |
| --- | --- |
| Backend and frontend | [Backend](Backend), [Frontend](Frontend) |
| Containers | [compose.yaml](compose.yaml) |
| Stored functions and triggers | [002-functions-and-triggers.sql](Backend/src/main/resources/db/changelog/002-functions-and-triggers.sql), with the current `next_ticket` in [005-contract-price.sql](Backend/src/main/resources/db/changelog/005-contract-price.sql) |
| Database schema | [001-schema.sql](Backend/src/main/resources/db/changelog/001-schema.sql) and the later changesets in the same folder |
| Postman collection | [customer-service.postman_collection.json](docs/postman/customer-service.postman_collection.json) |
| API contract | [openapi.yaml](docs/openapi.yaml) |
| Each requirement and how to check it | [requirements.md](docs/requirements.md) |
| How the open points were read, what was added and which security limits were accepted (in Spanish) | [decisions.md](docs/decisions.md) |
| Technical decisions (in Spanish) | [Architecture decisions](docs/adr/README.md) |
| Import file formats and sample files | [Frontend/README.md](Frontend/README.md), [docs/samples](docs/samples) |
| Dependency analysis | [security.md](docs/security.md) |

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

Compose reads these variables from `.env`. [.env.example](.env.example) lists all of them with working values, so a review on your own computer needs no changes. To run the backend without Docker, export them in the terminal before starting Gradle.

| Variable | Required | Value |
| --- | --- | --- |
| DB_USER, DB_PASSWORD | Yes | PostgreSQL role and password for a dedicated database |
| ADMIN_USERNAME | No | Initial administrator, 8–20 letters and digits with at least one of each. `operator1` by default |
| ADMIN_EMAIL | Yes | Administrator recovery address |
| ADMIN_PASSWORD | Yes | 12–30 characters including an uppercase letter and a digit |
| JWT_KEY | Yes | Base64 of at least 32 random bytes. Use a separate secret per installation. |
| PUBLIC_URL | No | URL used in password reset emails. With `https`, the session cookie is sent only over encrypted connections. Defaults to the web proxy in Compose and to the Angular development server outside it. |
| SMTP_HOST, SMTP_PORT | No | Mail server. Defaults to Mailpit in Compose and to `localhost` and `1025` outside it. |
| MAIL_FROM | No | Sender of the password reset emails, `support@example.org` by default |
| PRIMEUI_LICENSE | No | PrimeUI key, applied when the web image is built. PrimeNG 22 shows a license notice without one. |
| OTEL_EXPORT_ENABLED, OTEL_ENDPOINT | No | OTLP export of metrics and traces. Off by default. Point the endpoint at the corporate collector. |
| TRACE_SAMPLING | No | Fraction of requests traced, 1.0 by default |
| DB_URL | No | Only outside Compose. Defaults to `jdbc:postgresql://localhost:5432/customer_service` |

Generate a key of your own with `openssl rand -base64 32`, which Git for Windows also includes.

## Local development

Use JDK 25, Node.js 26.15.1 and npm 11. The Gradle wrapper pins the build tool. Prepare an empty PostgreSQL database named `customer_service` with permission to create the `pg_trgm` extension. Liquibase creates the tables when the backend starts.

From the repository root, use separate terminals for the API and UI.

```powershell
$env:SERVER_PORT = '8081'; .\gradlew.bat :Backend:bootRun
```

```powershell
npm.cmd ci
npm.cmd start
```

Open [the console](http://localhost:4200) or [Swagger UI](http://localhost:8081/docs.html). The development proxy forwards API requests to port 8081, so start the API with `SERVER_PORT=8081`. The Compose backend uses the same port, so run `docker compose stop` first. Password reset messages need a local mail server such as Mailpit on port 1025.

## Observability

Actuator serves `health`, `info`, `metrics` and `prometheus` without a token. `liquibase` needs the token of an administrator. The web proxy publishes none of them.

Every response has an `X-Request-Id` header, and bodies repeat it in `meta.requestId`. Use it to find the log lines of a request:

```powershell
docker compose logs backend | Select-String "<requestId>"
```

To export metrics and traces through OpenTelemetry, set `OTEL_EXPORT_ENABLED=true` and `OTEL_ENDPOINT` to the address of your collector. [ADR 007](docs/adr/007-observability.md) records the decision.

## Walkthrough

1. Sign in as `operator1`. Create one manager and one cashier. Review the plans, payment methods and registers. Staff proposed by a manager require administrator approval.
2. Register a customer from the login page. The first ticket requests a subscription. Use a private window or another browser profile for each account, because the tabs of one browser share the session.
3. As manager, assign the cashier to a register. Assign the waiting ticket to that register and cashier.
4. As cashier, open the register and start the ticket. Choose the plan, the payment method and a future end date, then confirm the summary to complete the subscription.
5. Request another ticket for a payment, plan replacement, method change or cancellation. A replacement preserves the original end date. Finish work before closing the register.
6. Reload the page: the session and the open register stay. If you sign in again from another browser, use Retomar caja to recover the register left open by the earlier session.

Business dates use America/Guayaquil and API timestamps are UTC.

## Verification

```powershell
.\gradlew.bat check jacocoTestReport bootJar
.\gradlew.bat :Backend:pitest
npm.cmd run check
```

These run without a database or Docker, so Testcontainers was left out. PIT runs mutation tests on the domain rules. Regenerate the Angular client after changing the contract with `.\gradlew.bat :Backend:angularClient`. Java interfaces are generated during compilation.

The integration tests need PostgreSQL and a separate database that must be called `customer_service_test`, because they leave records in it:

```powershell
$env:TEST_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/customer_service_test'
$env:TEST_DB_USER = '<user>'; $env:TEST_DB_PASSWORD = '<password>'
.\gradlew.bat :Backend:integrationTest
```

The [Check workflow](.github/workflows/check.yml) runs the build, both suites and the frontend checks on every push to `main`.

## Known limits

This is a technical exercise that runs on the computer of the reviewer and is not deployed anywhere. The [security section](docs/decisions.md#seguridad) of the decisions explains what was simplified for that reason, and what a real deployment would need.

- Five failed attempts lock an account for ten minutes, also for its owner. A lock for each address would avoid it at the cost of more state.
- Rate limits count in the memory of one instance. Use a shared store before adding replicas.
- Query plans have not been measured with representative volumes. Use the [plan probes](docs/database/plans.sql) before changing indexes.
- A ticket in progress can only be completed, not cancelled. If the customer leaves, the cashier has to finish the operation before closing the register.
- Expired sessions stay in the table. They no longer give access, and only signing out or revoking them deletes the rows.
- Imported rows are committed one by one, so an import can succeed partially.
- Usernames and email addresses stay reserved after an account is retired, to keep the audit trail unambiguous.
