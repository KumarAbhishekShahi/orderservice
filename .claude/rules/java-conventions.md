---
paths:
  - "src/main/java/**/*.java"
---
# Java / Spring Boot conventions

- Java 21. Constructor injection only; never field `@Autowired`. Mark injected fields `private final`.
- Package by feature under `com.example.orders`. Keep controller, service, repository, entity in that layering (see architecture.md).
- Controllers: request/response are `record`s with Bean Validation annotations; use `@Valid`. Never return or accept JPA entities.
- Business rules and `@Transactional` live in services. Read paths use `@Transactional(readOnly = true)`.
- Errors: map to `ProblemDetail` (RFC 7807). 400 invalid input, 404 missing, 409 state conflict, 422 valid-but-unprocessable business rejection.
- Money: `BigDecimal`, scale 2, `RoundingMode.HALF_UP`, never `double`. Compare with `compareTo`, not `equals`.
- Entities: no public setters for state with invariants; expose intent methods (`cancel()`, `markPaid()`).
- Logging: SLF4J (`private static final Logger log`), parameterised messages, never log customer email or request bodies, no `System.out`.
- Prefer `Optional`/exceptions over returning `null`. No `catch (Exception)` that swallows errors.
- Public methods that encode a business rule get a one-line Javadoc stating the rule.
