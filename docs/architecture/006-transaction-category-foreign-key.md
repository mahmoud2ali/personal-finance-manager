# ADR 006: Transaction Category Referential Integrity

## Status

Accepted — documents the specified V1 design. The repository has no DDL/migration file with which to verify the deployed constraint definition.

## Context

`Transaction` stores a `categoryId`; it does not embed a `Category` object or a category type. The intended schema design is for `transactions.category_id` to reference `categories.id` through a foreign key. Category type (`INCOME` or `EXPENSE`) is stored on the category. `JdbcTransactionRepository.save` sends the supplied category ID in the transaction `INSERT`. No DDL or migration is checked in, so the actual database constraint cannot be verified from this repository; this ADR describes the selected design and requires the provisioned schema to implement it.

`TransactionService` depends only on `TransactionRepository`. A newly constructed `Transaction` checks that its category ID is positive, but the service does not repeat that check or call `CategoryRepository` to establish that the referenced row exists; `Transaction.setCategoryId` can also bypass the constructor check. There is no transaction/category-type compatibility check in the add or update service paths: the transaction has no separate type to compare. Financial summary SQL joins categories and uses `categories.type` to classify amounts.

## Options Considered

### Option A: Application-Level Existence Validation

Inject `CategoryRepository` into `TransactionService`, query whether the category ID exists, and reject a missing category before executing the transaction `INSERT`.

### Option B: Database-Level Referential Validation (Chosen)

Do not inject `CategoryRepository` into `TransactionService` solely for category existence validation. Attempt the transaction `INSERT`, let the database enforce the `transactions.category_id` foreign key to `categories.id`, and handle a resulting persistence exception.

## Decision

Use Option B for category existence. Keep `TransactionService` dependent on `TransactionRepository`; rely on the database foreign key as the authoritative referential-integrity check when saving (and updating) a transaction.

This decision does **not** mean that the database automatically validates every business rule. The application/domain layers still validate appropriate business inputs: for example, a newly constructed `Transaction` rejects non-positive amounts and category IDs and a null date, while `TransactionService` checks operation inputs and workflow state. Some mutable setters do not repeat constructor checks, as detailed in [ADR 005](005-date-range-validation.md). The foreign key, if present, validates only referential existence; it does not establish a category-type compatibility rule, and V1 does not implement such a rule for transactions.

## Reasons

- Avoid adding a `CategoryRepository` dependency to `TransactionService` solely for this check.
- Avoid a separate database query before every transaction insert.
- Reduce unnecessary database round trips.
- Keep referential integrity authoritative at the database boundary.
- Avoid a time-of-check-to-time-of-use window in which a category could be deleted after an application existence check and before the insert.
- Enforce the relationship for all database clients, not only this service path, provided the FK is present in the database.
- Keep validation responsibilities distinct: model/service checks can provide early, contextual feedback, while a database constraint protects persisted integrity across writers and concurrent operations. The two checks may complement one another but do not validate the same facts in every case.

## Trade-offs

- A missing category ID is discovered during persistence, not before the `INSERT` is attempted.
- A persistence failure occurs only after the write is attempted, so callers need a meaningful application-level error rather than a raw SQL exception.
- Current handling is limited: `JdbcTransactionRepository.save` catches `SQLException` and wraps it in `RuntimeException("Failed to save transaction.", e)`. `TransactionMenu.show` catches that runtime exception and displays its top-level message. This hides the raw SQL exception from the user but is not FK-specific translation: the user sees a generic save failure, not a meaningful category-not-found error. `JdbcTransactionRepository.update` follows the same generic wrapping pattern with `"Failed to update transaction."`.
- The checked-in project has no DDL to verify the FK definition or its delete action. The service separately checks `CategoryRepository.hasTransactions` before deleting a category, but the schema's exact delete behavior is not established by that code.
- The same absence of DDL means `NOT NULL`, `UNIQUE`, and `CHECK` constraints cannot be asserted. Application pre-checks such as category duplicate detection are not proof of corresponding database constraints and may be subject to races.

## Consequences

- `TransactionService` does not depend on `CategoryRepository`.
- The transaction write path passes `categoryId` through to JDBC; referential integrity is the database's responsibility.
- Application validation still rejects non-positive IDs, null transactions, and non-positive amounts (in the domain constructor); these checks do not replace the foreign key. Service validation also handles operation and workflow conditions, as summarized in [ADR 005](005-date-range-validation.md).
- If the application later needs to enforce a category-type business rule, that rule must be deliberately added at the appropriate application/domain layer; the FK alone only ensures a referenced category exists.
- Schema provisioning should confirm that the actual database has the required `transactions.category_id` foreign key.
- A future error-mapping improvement could recognize a foreign-key violation and expose a stable, user-appropriate message without leaking SQL details; V1 does not currently implement that translation.