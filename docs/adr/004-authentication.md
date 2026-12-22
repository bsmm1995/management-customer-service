# ADR 004 · Central authentication and revocable sessions

**Status** Accepted

## Context

The exercise requires login, password recovery, protected routes, role-based navigation and session indicators. Page 5 describes the JWT interceptor as optional. The [API contract](../openapi.yaml) uses Bearer JWTs. Administrators must be able to block an account before its token expires.

## Decision

Centralize authentication in [Spring Security](../../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/config/SecurityConfig.java). Allow public access to login, password recovery requests and resets, registration and documentation assets. Require authentication for all other business operations.

1. [AuthenticationService](../../Backend/src/main/java/com/managementcustomerservice/identity/application/service/AuthenticationService.java) checks the password using PBKDF2, creates a PostgreSQL session and signs a 30-minute HS256 JWT. The session identifier travels in `jti`. Supply the key through `JWT_KEY`.
2. Angular keeps the token in memory, and an [interceptor](../../Frontend/src/app/core/session/session.interceptor.ts) adds it to every call to the API. Menus and route guards guide navigation. Direct API calls undergo server-side authorization.
3. Spring checks the signature, issuer and token lifetime. It verifies that the session remains valid and belongs to the user, that the role matches the current role and that the account is active and has not been soft-deleted.
4. Use cases check roles through [CurrentUserPort](../../Backend/src/main/java/com/managementcustomerservice/shared/application/port/out/CurrentUserPort.java) and must enforce access to individual resources. A manager may propose an account, but only an administrator may approve it.
5. Logout removes the current session. A password reset invalidates all sessions for that account. A valid session does not establish recent user activity.
6. [RequestLimitFilter](../../Backend/src/main/java/com/managementcustomerservice/shared/infrastructure/adapter/in/rest/filter/RequestLimitFilter.java) caps every body at 64 KB and public operations at 20 attempts per minute from each address. Repeated failures also lock the account for a time.
7. Actuator `health`, `info`, `metrics` and `prometheus` need no token. `liquibase` requires an administrator. nginx does not publish any of them.

## Alternatives and consequences

Checking signature and expiration alone would leave an access window after revocation. The attempt counters live in the memory of one instance. Move them to a shared store before adding replicas.

Querying PostgreSQL on each protected request adds latency and an availability dependency. Spring avoids servlet sessions and stores revocation state in the database.

For a single API, a separate gateway would duplicate configuration and add operational overhead. Revisit this decision if services deploy independently or corporate single sign-on becomes necessary. Evaluate routing and identity providers separately. Keep resource authorization in the responsible service.

## Verification

Reusing a token after logout, account blocking or a password reset should return 401. An authenticated manager attempting to approve a user should receive 403. Verify that changing an identifier cannot reveal another customer's tickets.
