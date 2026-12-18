# ADR 003: Manual Dependency Injection

## Status

Accepted — describes the current V1 wiring.

## Context

Services receive repository interfaces through constructors, menus receive their services and a shared `Scanner`, and `Main.main` constructs and connects the objects. No dependency-injection framework is declared or used.

## Options Considered

- Instantiate repositories or other collaborators inside each service.
- Pass collaborators into constructors and assemble the object graph at the entry point.
- Use a dependency-injection container to assemble the object graph.

Constructor injection with manual assembly is implemented. The source does not establish that container-based injection was formally considered.

## Decision

Supply required collaborators through constructors and assemble concrete implementations in `com.personalfinance.Main`. Services do not instantiate their JDBC repositories internally.

## Reasons

- Services state their required dependencies at construction time and can be supplied an alternate implementation of the repository interface.
- Persistence choice is kept at the composition root rather than hidden inside use-case logic.
- The current application is small enough for explicit wiring without a container.

The source demonstrates these design properties; the stated size-based rationale is an architectural explanation, not a recorded project discussion.

## Trade-offs

- `Main` must be updated as the object graph grows.
- Manual construction avoids container configuration but provides no automatic lifecycle or scope management.
- Constructor injection improves substitutability but does not itself constitute automated testing; no tests are present in the repository.

## Consequences

- `Main` obtains one `DataSource`, builds JDBC repositories, builds services and menus, then starts `MainMenu`.
- Service classes stay free of direct `new Jdbc...Repository(...)` construction.
- A future REST entry point can assemble the same application services with a different presentation adapter.