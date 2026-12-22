# ADR 002 · Shared HTTP contract

**Status** Accepted

## Context

The exercise requires consistent responses, Swagger documentation and a Postman collection. Manually maintaining Java and TypeScript signatures allows the two clients of the contract to drift apart.

## Decision

Define paths, operations, schemas, limits and security in [OpenAPI](../openapi.yaml) first. [Gradle tasks](../../Backend/build.gradle.kts) generate Spring interfaces and models and the Angular client. Controllers implement the generated interfaces, which carry the Bean Validation rules of the contract. Unknown request properties are rejected. Each operation names the roles that can run it. Update the [Postman collection](../../postman/customer-service.postman_collection.json) when operations change.

Every response body has `meta` with the request identifier and the time. Successful ones add `data` and failed ones add `error`. The members of `error` follow RFC 9457. The media type is `application/json`, because `application/problem+json` requires those members at the root. Failures raised by Spring Security, Tomcat and nginx use the same envelope.

Deriving the contract from Java annotations would make frontend developers wait for controller changes before obtaining new signatures.

## Consequences and verification

Contract changes can affect both projects. Avoid manual edits to generated code. From the repository root, regenerate and compile with `./gradlew :Backend:openApiGenerate :Backend:angularClient :Backend:compileJava`. With frontend dependencies installed, run `npm run check`.

Compilation alone cannot validate response bodies. Compare fields, status codes and request identifiers against the contract in HTTP tests. In particular, distinguish invalid credentials (401) from insufficient permissions (403).
