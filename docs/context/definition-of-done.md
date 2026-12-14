# Definition of Done

A story is done only when all of these are true:

1. Every acceptance criterion maps to at least one automated test (see `test-cases.md`).
2. `mvn -B verify` is green locally and in CI; line coverage stays at or above the gate (80%), and new code is covered at 90%+ where practical.
3. No new HIGH or MEDIUM findings open in `review.md` and `infra-check.md`.
4. Schema changes ship as a new, backward-compatible Flyway migration that runs on H2 and PostgreSQL.
5. API changes are reflected in `http/orders.http` and in the PR description.
6. No secrets, PII in logs, or debug output committed.
7. PR description lists risks, rollout notes and rollback steps.
8. Deployed to staging and smoke-tested (health + the story's main happy path).
