# ADR 003 · Persistence and concurrency in PostgreSQL

**Status** Accepted

## Context

Two operators can request the same ticket type simultaneously or try to start service at the same register. Reading the current maximum to compute the next number would let two transactions choose the same value.

## Decision

Version the schema with Flyway. Use JPA for the customer lifecycle and JDBC for SQL operations that need explicit control over affected rows. Both participate in the application transaction against the same database.

- [V001](../../Backend/src/main/resources/db/migration/V001__counter_operations.sql) defines `next_ticket`. It inserts or increments a counter by prefix and business date and returns the code in one statement. The business day follows `America/Guayaquil`.
- [V002](../../Backend/src/main/resources/db/migration/V002__active_work_and_history_indexes.sql) uses partial unique indexes to limit each register and cashier to one ticket in progress. Soft-deleted tickets are excluded.

## Consequences and verification

Requests for the same prefix and day contend on one row. This depends on PostgreSQL and coordinates multiple API instances. An in-memory lock would cover only one instance.

Use independent PostgreSQL transactions to verify that concurrent requests receive distinct codes and that only one service can start at a register. Repeat with one cashier and two registers. After the first service ends, a new one should be able to start.
