# ADR 002: Repository Pattern and Abstraction

## Status

Accepted — describes the current V1 design.

## Context

The domain package declares `CategoryRepository`, `TransactionRepository`, and `FinancialSummaryRepository`. The application services accept these interfaces in their constructors. The infrastructure package provides `JdbcCategoryRepository`, `JdbcTransactionRepository`, and `JdbcFinancialSummaryRepository` implementations.

## Options Considered

- Have application services execute JDBC calls directly.
- Have application services depend on repository interfaces and keep JDBC in adapters.
- Use a persistence framework that supplies repository implementations.

The repository interface option is the implemented design. The code does not show that the other options were formally compared.

## Decision

Define persistence operations as interfaces under `com.personalfinance.domain.repository` and implement them with JDBC adapters under `com.personalfinance.infrastructure.persistence.jdbc`. Services depend on the interfaces, not the concrete JDBC classes.

## Reasons

- This applies dependency inversion: application code names an abstraction while infrastructure supplies the database implementation.
- JDBC statements and result-set mapping are localized in adapters rather than mixed into services.
- A different adapter can be supplied without changing service constructor contracts, provided it implements the same interface.

These are properties of the current design; a specific historical motivation is not recorded in the source.

## Trade-offs

- Interfaces and implementations require additional types and wiring.
- The abstractions expose persistence-oriented methods, such as `findById` and `save`, and do not by themselves guarantee that all adapters have identical operational behavior.
- No alternate or in-memory implementation is currently included.

## Consequences

- `Main` constructs the JDBC implementations and passes them to services.
- Service code does not import JDBC APIs.
- Replacing or testing persistence can be done behind the interfaces, although the repository contains no test suite demonstrating that usage.