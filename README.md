# Customer service

A Spring MVC backend and Angular console for an Ecuadorian internet provider. A manager assigns staff and tickets to registers. A cashier opens an exclusive session, starts a ticket and completes it by recording the corresponding business operation. Customer registration issues the first subscription ticket in the same database transaction.

- [Verification results and known limits](docs/adr/HANDOFF.md)
- [Requirements and acceptance checklist](docs/requirements.md)
- [Architecture decisions](docs/adr/README.md)
- [OpenAPI contract](docs/openapi.yaml) and [Postman collection](postman/customer-service.postman_collection.json)
- [PostgreSQL schema](Backend/src/main/resources/db/migration/V001__schema.sql) and [stored functions](Backend/src/main/resources/db/migration/V002__functions_and_triggers.sql)
- [Index definitions](Backend/src/main/resources/db/migration/V003__indexes.sql) and [query analysis](docs/database/plans.sql)
- [CSV formats and import behavior](Frontend/README.md)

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
| PUBLIC_URL | URL used in password reset emails. Defaults to the Angular development server locally and the web proxy in Compose. |

Generate a development key in PowerShell 7 with `$env:JWT_KEY = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))`.

## Local development

Use JDK 25, Node.js 26.15.1 and npm 11. The Gradle wrapper pins the build tool. Prepare an empty PostgreSQL database named `customer_service` with permission to create the `pg_trgm` extension. Flyway runs before Hibernate validates the schema. Keep applied migrations immutable.

From the repository root, use separate terminals for the API and UI.

```powershell
.\gradlew.bat :Backend:bootRun
```

```powershell
npm.cmd ci
npm.cmd start
```

Open [the console](http://localhost:4200) or [Swagger UI](http://localhost:8080/docs.html). The development proxy forwards API requests to port 8080. Use a local SMTP catcher to inspect reset links.

## Compose

With the required variables configured, run `docker compose up --build`. The development stack exposes [the console](http://localhost:8080), [Swagger UI](http://localhost:8080/docs.html) and [Mailpit](http://localhost:8025) on loopback. The database uses a named volume. The backend and PostgreSQL communicate on the internal network. This setup is intended for evaluation with synthetic data.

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

The default tests run without a database, listener or Docker. PIT targets domain rules. JaCoCo excludes generated transport classes. Regenerate the Angular client after changing the contract with `.\gradlew.bat :Backend:angularClient`. Java interfaces are generated during compilation.

For the optional PostgreSQL suite, provide a separate local database in `TEST_DB_URL` (for example `jdbc:postgresql://127.0.0.1:5432/customer_service_test`), `TEST_DB_USER` and `TEST_DB_PASSWORD`. Run `.\gradlew.bat :Backend:integrationTest` against an already running test instance. This applies migrations, increments the numbering sequence and leaves synthetic records in that database. Run `jacocoTestReport` afterwards to include it in the coverage report. It never starts PostgreSQL or containers.
