# Review checklist

## Correctness
- Each AC implemented; boundaries and rounding right (`BigDecimal`, `HALF_UP`, scale 2).
- State transitions guarded in the entity/service; idempotency and repeat calls handled.
- Concurrency: two simultaneous requests cannot both succeed when only one should (e.g. one code per order).
- Null/empty handling; no swallowed exceptions.

## API
- Status codes and `ProblemDetail` per `.claude/rules/api-standards.md`; existing responses only extended.
- Validation at the edge; no entity leaks; no PII beyond the resource.

## Data
- New migration is a new version, backward compatible, runs on H2 and PostgreSQL, entity types match columns.
- Indexes for new lookup columns; no N+1 on new queries; transactions at the service layer.

## Security
- Input validated; no injection (JPQL/native queries parameterised); no secrets, no PII in logs; authorization assumptions stated.

## Tests
- Each AC has positive and negative tests; boundaries tested; assertions meaningful (no tautologies); no `@Disabled`, no sleeps.
- Coverage gate untouched in `pom.xml`.

## Maintainability
- Follows `.claude/rules/java-conventions.md`; no unrelated refactors; names match the analysis design.
