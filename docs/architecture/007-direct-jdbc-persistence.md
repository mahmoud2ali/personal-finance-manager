# ADR 007: Direct JDBC Persistence

## Status

Implemented approach; the reason for selecting it requires confirmation.

## Context

`pom.xml` declares the PostgreSQL JDBC driver. `DatabaseConfig` creates a `PGSimpleDataSource`, and each `Jdbc...Repository` uses JDBC connections, prepared statements, and explicit result-set mapping. No ORM or other persistence library is declared. This establishes what V1 uses, but not why it was chosen.

## Options Considered

- Direct JDBC, as currently implemented.
- An ORM or persistence framework to manage mapping and persistence operations.
- Another persistence mechanism or database driver.

These are plausible alternatives for comparison, not options proven to have been discussed during the project's design.

## Decision

V1 uses PostgreSQL through the PostgreSQL JDBC driver and explicit JDBC repository implementations.

## Reasons

The project files establish the implementation but do not establish the historical rationale for choosing direct JDBC or PostgreSQL. **Confirmation is required** before attributing reasons such as learning goals, simplicity, control over SQL, or preference over an ORM.

## Trade-offs

- Explicit SQL and row mapping make database operations visible in the repository classes.
- The implementation must maintain SQL statements, parameter binding, and object mapping itself.
- JDBC persistence keeps the current SQL aggregation behavior explicit but ties this adapter to PostgreSQL/JDBC details.

These are technical consequences, not claims about the developer's reasons for the choice.

## Consequences

- Persistence operations reside in `JdbcCategoryRepository`, `JdbcTransactionRepository`, and `JdbcFinancialSummaryRepository`.
- `DatabaseConfig` currently hard-codes the local host, port, and database name while reading credentials from environment variables.
- Confirm the intended rationale and whether the database configuration is deliberately local-only before treating this ADR's motivation as settled.