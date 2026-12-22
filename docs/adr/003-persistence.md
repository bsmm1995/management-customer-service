# ADR 003 · Persistence and concurrency in PostgreSQL

**Status** Accepted

## Context

Two operators can request the same ticket type simultaneously or try to start service at the same register. Reading the current maximum to compute the next number would let two transactions choose the same value.

## Decision

Version the schema with [Liquibase changesets](../../Backend/src/main/resources/db/changelog). Hibernate only validates it. Use JPA for aggregates, with row locks when a rule depends on current state. Use SQL for joined lists, aggregated reports and ticket numbering. Both participate in the same transaction.

- Every table with its own identity uses a `uuid` primary key. Version 7 identifiers start with the creation time, so indexes grow at the end and sorting by identifier lists the newest records first. Hibernate generates them, and `uuidv7()` covers rows inserted with SQL. Sessions use random identifiers because the token carries them.
- Contracts and payments also have a sequential `number`, because people read it and search by it. It never identifies a record in the API.
- [Functions and triggers](../../Backend/src/main/resources/db/changelog/002-functions-and-triggers.sql) define `next_ticket`. It inserts or increments a counter by prefix and business date and returns the code in one statement. The business day follows `America/Guayaquil`.
- [Indexes](../../Backend/src/main/resources/db/changelog/003-indexes.sql) use partial unique indexes to limit each register and cashier to one ticket in progress. Soft-deleted tickets are excluded.

## Consequences and verification

Identifiers cannot be guessed by counting, but version 7 reveals when a record was created. Permissions never depend on an identifier being secret. The native `uuidv7()` function needs PostgreSQL 18 or later.

Requests for the same prefix and day contend on one row. This depends on PostgreSQL and coordinates multiple API instances. An in-memory lock would cover only one instance.

Use independent PostgreSQL transactions to verify that concurrent requests receive distinct codes and that only one service can start at a register. Repeat with one cashier and two registers. After the first service ends, a new one should be able to start.
