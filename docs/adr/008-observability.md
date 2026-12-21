# ADR 008 · Actuator and OpenTelemetry

**Status** Accepted

## Context

Operators need to know whether the service is ready, how it performs and what happened to one request.

## Decision

- Actuator exposes `health`, `info`, `metrics`, `prometheus` and `liquibase`. Health is public without details, and includes liveness and readiness probes. The rest requires an administrator token.
- Micrometer records metrics and traces. Both leave through OTLP, so the collector can change without touching the code. Export is off by default and Compose turns it on.
- Compose includes Grafana with Prometheus, Tempo and a collector in one evaluation container.
- Every response carries `X-Request-Id`. Problem details and logs repeat it.
- Mail does not affect health, because an outage only delays password resets.

## Consequences and verification

Exporting every trace suits an evaluation. Lower `TRACE_SAMPLING` under real load. The Grafana container keeps no data between installations and has no access control, so it is published only on the loopback address.

Open `/actuator/health`, then request `/actuator/metrics` without a token and expect 401. In Grafana, search Tempo for the service `management-customer-service`.
