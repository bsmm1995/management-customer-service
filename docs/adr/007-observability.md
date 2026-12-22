# ADR 007 · Actuator and OpenTelemetry

**Status** Accepted

## Context

Operators need to know whether the service is ready, how it performs and what happened to one request. Dashboards and collectors belong to the corporate platform, not to this repository.

## Decision

- Actuator exposes `health`, `info`, `metrics` and `prometheus` without a token, because scrapers and probes hold no account. Health hides its details. `liquibase` describes the schema, so it requires an administrator token.
- The web proxy does not publish Actuator. Compose exposes it only on the loopback address. In a shared environment, restrict its port to the monitoring network.
- Micrometer records metrics and traces and exports them through OTLP. `OTEL_EXPORT_ENABLED` turns the export on and `OTEL_ENDPOINT` names the collector. Export is off by default.
- Every response carries `X-Request-Id`, and its body repeats the value in `meta.requestId`. Every log line of the request prints it together with the trace identifier.
- One line closes each request with its method, route template, status, error code and duration. The real path is left out because it may carry personal data.
- Mail does not affect health, because an outage only delays password resets.

## Consequences and verification

Lower `TRACE_SAMPLING` under real load. Open `/actuator/metrics` without a token and expect 200, and `/actuator/liquibase` and expect 401. Provoke an error, copy `meta.requestId` and find it in `docker compose logs backend`.
