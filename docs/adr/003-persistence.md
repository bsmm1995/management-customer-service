# ADR 003 · Persistence and concurrency in PostgreSQL

**Status** Accepted

## Context

Two operators can request the same ticket type simultaneously or try to start service at the same register. Reading the current maximum to compute the next number would let two transactions choose the same value.

## Decision

Version the schema with Flyway. Use JPA for records with a lifecycle: customers, staff, registers, plans, payment methods, contracts and payments. Use JDBC where the statement itself carries the rule: ticket numbering, register locking, sessions and aggregated reports. Both participate in the application transaction against the same database.

- [V002](../../Backend/src/main/resources/db/migration/V002__functions_and_triggers.sql) defines `next_ticket`. It inserts or increments a counter by prefix and business date and returns the code in one statement. The business day follows `America/Guayaquil`.
- [V003](../../Backend/src/main/resources/db/migration/V003__indexes.sql) uses partial unique indexes to limit each register and cashier to one ticket in progress. Soft-deleted tickets are excluded.

## Consequences and verification

Requests for the same prefix and day contend on one row. This depends on PostgreSQL and coordinates multiple API instances. An in-memory lock would cover only one instance.

Use independent PostgreSQL transactions to verify that concurrent requests receive distinct codes and that only one service can start at a register. Repeat with one cashier and two registers. After the first service ends, a new one should be able to start.
