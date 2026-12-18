# ADR 001: Layered Architecture

## Status

Accepted — describes the current V1 structure.

## Context

V1 has console menus, application services, domain models and repository interfaces, plus PostgreSQL JDBC adapters. `Main.main` connects these pieces. Keeping console interaction, use-case coordination, domain types, and persistence code in distinct packages makes their responsibilities visible rather than placing input, validation, SQL, and reporting in one component.

## Options Considered

- Keep console, business rules, and SQL together in one procedural layer.
- Separate presentation, application, domain contracts, and persistence responsibilities.
- Introduce a larger framework with additional architectural layers.

The source establishes the layered option as implemented; it does not establish that the other options were formally evaluated.

## Decision

Separate the application into `presentation`, `application`, `domain`, and `infrastructure.persistence` packages. Presentation invokes services; services coordinate use cases and depend on domain repository interfaces; JDBC implementations fulfill those interfaces. `Main` assembles concrete dependencies.

## Reasons

- Console input and output remain separate from application rules and SQL.
- Services operate on domain types and repository contracts rather than JDBC details.
- A future presentation adapter can call application services without moving console-specific code into them, supporting the planned V2 REST interface.

The code demonstrates this separation; it does not record an explicit historical rationale for selecting it.

## Trade-offs

- The additional interfaces and packages add structure compared with a single-layer implementation.
- The boundaries are manually maintained; there is no framework enforcing them.
- The console menus contain input parsing and formatting that a future REST presentation would replace or supplement.

## Consequences

- `CategoryService`, `TransactionService`, and `FinancialSummaryService` coordinate operations.
- Repository interfaces in `domain.repository` provide the service-facing persistence contracts; JDBC is isolated in `infrastructure.persistence.jdbc`.
- V2 can add a REST presentation layer, but API-specific validation and error mapping will still need explicit design.