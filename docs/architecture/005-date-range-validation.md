# ADR 005: Date-Range Validation in the Service Layer

## Status

Accepted — the summary date-range validation is implemented in V1.

## Context

`FinancialSummaryService.getFinancialSummaryBetween(startDate, endDate)` calls `validateDateRange` before invoking `FinancialSummaryRepository.getFinancialSummaryBetween`. That check rejects null endpoints and a start date later than the end date. The JDBC repository binds the supplied dates and runs SQL `BETWEEN`; it does not repeat those checks.

This ADR records the financial-summary range decision and the broader V1 validation boundaries relevant to it. It describes current implementation, not a claim that model state is exhaustively guarded or that database constraints are present.

Validation is distributed according to what a rule needs to know:

- **Domain/object state:** `Transaction` constructors reject null or non-positive amounts, non-positive category IDs, and null transaction dates; `setAmount` repeats the amount check. `Category` construction trims its name, rejects blank names, and rejects a null `CategoryType`. These invariants can be enforced without repository access and apply wherever the object is constructed. There are implementation gaps: `Category` evaluates `name.trim()` before a null check, so a null name causes `NullPointerException`; `Category` setters do not validate name/type, and `Transaction.setCategoryId` and `setTransactionDate` do not repeat their constructor checks. The report records these limits rather than treating the models as fully immutable or fully validated.
- **Application/use-case workflow:** `CategoryService` checks update ID/name/type inputs, category existence, duplicate name/type combinations, and whether a category has transactions before deletion. `TransactionService` checks null transaction arguments, positive operation IDs, and transaction existence for update/delete. These decisions involve the operation, repository state, or workflow, so putting them only in a model constructor would not be sufficient. `FinancialSummaryService` validates the two date parameters together before issuing the range query.
- **Presentation/input representation:** menus parse console text into numbers, `LocalDate`, and `CategoryType`. This rejects malformed representations at the console boundary but is not a substitute for service/domain checks.
- **Database/persisted integrity:** a foreign key can authoritatively enforce category existence for every writer and prevent a category deletion race; `NOT NULL`, `UNIQUE`, and `CHECK` constraints can similarly enforce stored-data rules. There is no DDL or migration in this repository, so the declared presence of any such constraint cannot be verified. The category duplicate check is application-level; no database uniqueness constraint is evidenced. The intended transaction-category foreign key and its exception behavior are detailed in [ADR 006](006-transaction-category-foreign-key.md).

## Options Considered

- Validate the date range only in the console menu.
- Validate the use-case range in `FinancialSummaryService` before persistence access.
- Rely on repository/database failures or query behavior to reject invalid ranges.

The service-layer option is implemented. The source does not show that the alternatives were formally evaluated.

## Decision

Validate non-null endpoints and `startDate <= endDate` in `FinancialSummaryService` before calling the repository. Keep the repository focused on executing the range query and mapping its result.

## Reasons

- The range is an application request invariant and should be enforced regardless of which presentation invokes the service.
- Rejecting an invalid range before persistence avoids issuing an unnecessary query.
- The SQL repository remains responsible for persistence rather than deciding whether the requested date range is valid.
- Object invariants belong with domain construction when they can be checked from the object's own values; use-case and workflow rules belong in services when they need operation context or repository state.
- Application checks provide earlier, contextual errors, while database constraints (when defined) remain necessary as the final guard against other writers and concurrent changes. They serve different boundaries and are not interchangeable.

## Trade-offs

- Callers receive `IllegalArgumentException` from the service and must map it appropriately at the presentation boundary.
- If additional application entry points are added, they must call the service rather than bypassing its validation.
- Database constraints cannot express the relationship between two query parameters; this rule belongs before the query.

## Consequences

- Summary date ranges are validated centrally in `FinancialSummaryService`.
- The repository applies the valid bounds using SQL `BETWEEN`, whose endpoints are inclusive.
- Transaction-date validation remains distributed as currently implemented: parsing in the console and null validation in the domain constructor, with no general transaction-date validation method in `TransactionService`.
- Database constraints must not be inferred from these application checks; the live schema needs separate verification before documenting `NOT NULL`, `UNIQUE`, `CHECK`, or foreign-key declarations as facts.