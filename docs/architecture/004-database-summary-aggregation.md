# ADR 004: Database-Level Financial Summary Aggregation

## Status

Accepted — implemented by `JdbcFinancialSummaryRepository`.

## Context

`getFinancialSummary()` and `getFinancialSummaryBetween()` query transactions joined to categories. SQL uses `SUM`, `CASE`, and `COALESCE` to return total income and total expenses; the date-range variant applies `transaction_date BETWEEN ? AND ?`. Category summaries use `SUM`, `GROUP BY`, and `ORDER BY total_amount DESC`. The service does not load all transactions to calculate those totals.

## Options Considered

- Retrieve each transaction and category and aggregate all rows in Java.
- Ask PostgreSQL to aggregate totals and grouped category values, then map the compact result.

The database aggregation option is implemented. The source does not show a recorded comparison or benchmark.

## Decision

Perform transaction aggregation and grouping in SQL in `JdbcFinancialSummaryRepository`. Map the income and expense aggregate values into `FinancialSummary`; compute `netBalance` in Java as income minus expenses.

## Reasons

- The database can aggregate rows where they are stored and return summary values rather than transferring every transaction to the application.
- `SUM`, conditional aggregation, grouping, and date filtering are directly supported by SQL.
- The implementation keeps the report query and its database-specific work within the persistence adapter.

These are technical benefits of the selected implementation, not evidence of a documented benchmark or explicit original decision record.

## Trade-offs

- Summary query correctness depends on SQL conditions and the category join matching the domain semantics.
- SQL aggregation couples this adapter to relational query capabilities, though not the service interface.
- `COALESCE` returns zero for income/expense totals when there are no matching rows; category summaries instead return an empty list when there are no groups.

## Consequences

- Only aggregate results are mapped for overall and date-range summaries.
- `FinancialSummaryService` delegates summary requests through `FinancialSummaryRepository`.
- The net balance calculation is performed in Java after the two SQL aggregates are read.