# Personal Finance Manager — V1

## Project Overview

Personal Finance Manager records income and expense transactions, organizes them by category, and reports totals. Its purpose is to provide a small, database-backed tool for entering and reviewing personal financial activity. **V1 is a Java console application** backed by PostgreSQL; it is not the planned Spring Boot service.

## Features

- **Category management:** create, list, update, and delete `INCOME` and `EXPENSE` categories. The service checks for duplicate names by type using a case-insensitive repository query; updates trim the candidate name before checking, while creates check the supplied name before `Category` trims it. This is application-level validation, not a verified database uniqueness constraint. Categories with transactions cannot be deleted through the service.
- **Transaction management:** add, list, update, and delete transactions, and list transactions by category. Amounts use `BigDecimal`; descriptions are optional. A transaction stores its category ID, date, and amount. The service supports finding a transaction by ID, which is used by the update flow; a separate find-by-ID menu action is not currently exposed.
- **Financial summary:** view overall income, expenses, and net balance; view the same totals for an inclusive date range; and view income or expenses grouped by category, ordered by amount descending.

The implementation does not include budgets, user accounts/authentication, or a REST API. Category type is associated with a transaction through its category; the transaction itself does not store an income/expense type.

## Technology Stack

| Technology | Version / use |
| --- | --- |
| Java | Compiler source and target are set to `24` in `pom.xml`. |
| Maven | Project build and dependency management; the Maven version is not pinned and no Maven Wrapper is present. |
| PostgreSQL | Relational database; the server version is not specified in the project. |
| PostgreSQL JDBC Driver | `org.postgresql:postgresql:42.7.15`. |
| JDBC | `DataSource`, `Connection`, prepared statements, and result sets are used directly for persistence. |

The PostgreSQL JDBC driver is the only external dependency declared in `pom.xml`. The project does not declare a test framework or an ORM.

## Architecture

V1 uses a small layered structure. `Main.main` acts as the composition root: it obtains the `DataSource`, constructs JDBC repository implementations, injects repository interfaces into services, injects services into console menus, then starts `MainMenu`.

```mermaid
flowchart TD
    Console[Presentation / console menus] --> Services[Application services]
    Services --> RepositoryPorts[Domain repository interfaces]
    Jdbc[Infrastructure JDBC repositories] -. implements .-> RepositoryPorts
    Jdbc --> PostgreSQL[(PostgreSQL)]
    Main[Main composition root] --> Console
    Main --> Services
    Main --> Jdbc
    Services --> Domain[Domain models and CategoryType]
```

- **Domain (`domain.model`, `domain.enums`, `domain.repository`):** data models such as `Transaction`, `Category`, `FinancialSummary`, and `CategorySummary`; the `CategoryType` enum; and repository interfaces that define persistence operations.
- **Application/service (`application`):** coordinates use cases and application validation. For example, `CategoryService` checks category operations, `TransactionService` validates transaction workflow inputs, and `FinancialSummaryService` validates date-range arguments. See [Validation Responsibilities](#validation-responsibilities) and [ADR 005](docs/architecture/005-date-range-validation.md).
- **Infrastructure/persistence (`infrastructure.persistence`):** `DatabaseConfig` supplies a PostgreSQL `DataSource`; `JdbcCategoryRepository`, `JdbcTransactionRepository`, and `JdbcFinancialSummaryRepository` execute SQL and map result rows to domain objects.
- **Presentation/console (`presentation`):** `MainMenu` and the category, transaction, and financial-summary menus read input, call services, and print results.

The application-facing dependency is on repository interfaces, not JDBC classes. The concrete JDBC adapters and other dependencies are assembled explicitly in `Main`; there is no dependency-injection framework.

### Validation Responsibilities

Validation is split by the kind of rule and the boundary that can enforce it:

- **Domain models — object-state invariants:** `Transaction` constructors reject a null or non-positive amount, a non-positive `categoryId`, and a null transaction date; `setAmount` also checks the amount. `Category` construction trims its name and rejects blank names and a null type. There are limits to these guards in V1: the `Category` constructor dereferences `name` before its intended null check, and `Category.setName`, `Category.setType`, `Transaction.setCategoryId`, and `Transaction.setTransactionDate` do not revalidate state. The models therefore enforce selected invariants, not every possible invalid state.
- **Application services — use-case and workflow rules:** `CategoryService` validates update inputs, checks category existence and duplicate names, and prevents deletion when transactions are found. `TransactionService` checks null transaction inputs, positive IDs, and transaction existence for update/delete. `FinancialSummaryService` rejects null or reversed date ranges before querying. These checks belong at the use-case boundary when they depend on the requested operation, repository state, or workflow rather than solely on the validity of one model object.
- **Presentation — input parsing:** console menus parse numbers and ISO dates and translate caught exceptions into console messages; parsing alone does not replace domain or service validation because services may be called by another presentation later.
- **Database — persistence integrity:** constraints such as foreign keys, `NOT NULL`, `UNIQUE`, and `CHECK` can protect stored data from every writer and close races that application-only pre-checks cannot. The project has no checked-in DDL or migration, so the presence of these constraints—including the intended `transactions.category_id` foreign key—cannot be confirmed. Category duplicate detection is currently a service/repository query; a matching database unique constraint is not evidenced. See [Database Design](#database-design) and [ADR 006](docs/architecture/006-transaction-category-foreign-key.md).

When a rule is checked at more than one boundary, the purposes differ: domain/service validation can reject bad input early with contextual feedback, while a database constraint, when defined, is the final integrity guarantee for concurrent operations and other database clients. The current schema is unknown, so do not assume that application checks are backed by equivalent SQL constraints. Persistence errors are caught in JDBC repositories and wrapped in generic `RuntimeException` messages; console menus display the wrapper message. V1 does not translate a foreign-key violation into a specific, user-facing category error.

## Project Structure

```text
.
├── README.md
├── docs/
│   └── architecture/
│       ├── 001-layered-architecture.md
│       ├── 002-repository-abstraction.md
│       ├── 003-manual-dependency-injection.md
│       ├── 004-database-summary-aggregation.md
│       ├── 005-date-range-validation.md
│       ├── 006-transaction-category-foreign-key.md
│       └── 007-direct-jdbc-persistence.md
├── pom.xml
└── src/main/java/com/personalfinance/
    ├── Main.java
    ├── application/
    │   ├── category/CategoryService.java
    │   ├── financialSummary/FinancialSummaryService.java
    │   └── transaction/TransactionService.java
    ├── domain/
    │   ├── enums/CategoryType.java
    │   ├── model/
    │   │   ├── Category.java
    │   │   ├── CategorySummary.java
    │   │   ├── FinancialSummary.java
    │   │   └── Transaction.java
    │   └── repository/
    │       ├── CategoryRepository.java
    │       ├── FinancialSummaryRepository.java
    │       └── TransactionRepository.java
    ├── infrastructure/persistence/
    │   ├── config/DatabaseConfig.java
    │   └── jdbc/
    │       ├── JdbcCategoryRepository.java
    │       ├── JdbcFinancialSummaryRepository.java
    │       └── JdbcTransactionRepository.java
    └── presentation/
        ├── FinancialSummary/FinancialSummaryMenu.java
        ├── MainMenu.java
        ├── category/CategoryMenu.java
        └── transaction/TransactionMenu.java
```

`target/` is Maven build output and is not source. No schema/migration scripts or test source files are present in the inspected project tree.

## Database Design

The JDBC SQL and row mappers use two tables and the following logical column contract:

| Table | Column | Java/JDBC mapping visible in code | Notes |
| --- | --- | --- | --- |
| `categories` | `id` | `int` / `ResultSet.getInt` | Used as category identifier; physical primary-key declaration is unverified. |
| `categories` | `name` | `String` / `getString` | Category label. |
| `categories` | `type` | `String` mapped to `CategoryType` | Values are `INCOME` or `EXPENSE`. |
| `categories` | `created_at` | `Timestamp` mapped to `LocalDateTime` | Read by the category row mapper. |
| `transactions` | `id` | `int` / `getInt` | Used as transaction identifier; physical primary-key declaration is unverified. |
| `transactions` | `amount` | `BigDecimal` | A positive amount is validated by the `Transaction` constructor. |
| `transactions` | `description` | `String` | The console treats an empty description as `null`. |
| `transactions` | `transaction_date` | SQL `DATE` mapped to `LocalDate` | Used by date-range aggregation. |
| `transactions` | `category_id` | `int` | Associates a transaction with a category. |
| `transactions` | `created_at` | `Timestamp` mapped to `LocalDateTime` | Read by the transaction row mapper. |

The JDBC calls indicate compatible SQL types such as integer-compatible IDs, string-compatible names/descriptions, a decimal-compatible amount, `DATE` for `transaction_date`, and timestamp-compatible `created_at`. These are mapping expectations, not confirmed column declarations. The code establishes these logical relationships and query behaviors:

```mermaid
erDiagram
    CATEGORIES ||--o{ TRANSACTIONS : categorizes
    CATEGORIES {
        int id
        string name
        string type
        timestamp created_at
    }
    TRANSACTIONS {
        int id
        decimal amount
        string description
        date transaction_date
        int category_id
        timestamp created_at
    }
```

`transactions.category_id` is designed to reference `categories.id` through a foreign key. This is the referential-integrity decision documented in [ADR 006](docs/architecture/006-transaction-category-foreign-key.md). The repository contains no DDL or migration file, however, so the exact database column types, declared primary-key and foreign-key definitions, FK delete action, SQL-level nullability/check/unique constraints, and indexes cannot be independently verified from the checked-in project. The mappings above describe the JDBC contract, not a verified `CREATE TABLE` statement. In particular, category duplicate checking is implemented in application/service logic; no database unique index is evidenced here.

Financial totals are calculated with SQL `SUM`, `CASE`, and `COALESCE`, joining transactions to categories. Category totals use `GROUP BY`; the net balance is then calculated in Java as income minus expenses. See [ADR 004](docs/architecture/004-database-summary-aggregation.md).

## Installation and Setup

### Prerequisites

- JDK 24 (the compiler source and target in `pom.xml` are both 24).
- Maven installed and available as `mvn` (no Maven version is pinned).
- A running PostgreSQL server reachable at `localhost:5432`.
- A database schema matching the table/column contract above, including the `transactions.category_id` foreign key.

### Configure PostgreSQL

`DatabaseConfig.getDataSource()` hard-codes host `localhost`, port `5432`, and database name `Personal_Finance_Manager`. It reads credentials from the environment variables `DB_USERNAME` and `DB_PASSWORD`.

Create the database using the quoted name so PostgreSQL preserves the mixed-case spelling expected by the application:

```sql
CREATE DATABASE "Personal_Finance_Manager";
```

Set credentials in the environment used to launch the app. For PowerShell, for example:

```powershell
$env:DB_USERNAME = "your_database_user"
$env:DB_PASSWORD = "your_database_password"
```

**Schema provisioning is not automated by this repository.** No SQL schema, migration, or seed file is included, so the database tables and constraints must be provisioned separately to match the verified JDBC contract and the FK design. Exact DDL cannot be provided without confirming the intended PostgreSQL types and constraints; do not treat the logical table description above as a migration script.

### Build and run

From the project root, compile and resolve the declared Maven dependency:

```text
mvn compile
```

The application entry point is `com.personalfinance.Main`. The POM does not configure a run plugin; run that main class from an IDE after importing the project as a Maven project. To launch through Maven, invoke an exec plugin goal (the plugin is not a project dependency):

```text
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.personalfinance.Main"
```

Provide the PostgreSQL credentials in the same process environment before launching. The application opens its console menu and expects a reachable, provisioned database.

## Architecture Decision Records

- [ADR 001 — Layered Architecture](docs/architecture/001-layered-architecture.md)
- [ADR 002 — Repository Pattern and Abstraction](docs/architecture/002-repository-abstraction.md)
- [ADR 003 — Manual Dependency Injection](docs/architecture/003-manual-dependency-injection.md)
- [ADR 004 — Database-Level Financial Summary Aggregation](docs/architecture/004-database-summary-aggregation.md)
- [ADR 005 — Date-Range Validation in the Service Layer](docs/architecture/005-date-range-validation.md)
- [ADR 006 — Transaction Category Referential Integrity](docs/architecture/006-transaction-category-foreign-key.md)
- [ADR 007 — Direct JDBC Persistence (rationale requires confirmation)](docs/architecture/007-direct-jdbc-persistence.md)

## Future Development

These are planned directions, not V1 capabilities:

- **V2:** replace the console interface with Spring Boot REST APIs.
- **V3:** learn Linux and Docker, then deploy the application.

No Spring Boot API, Linux/Docker deployment, or production-readiness claim is made for the current implementation.