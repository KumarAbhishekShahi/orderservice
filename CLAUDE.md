# orders-service

Spring Boot 3.5 / Java 21 / Maven REST service for customer orders. JPA + Flyway; H2 locally and in tests, PostgreSQL in prod. Deployed as a container to Kubernetes.

## Commands
- Build + test + coverage gate: `mvn -B verify`  (fails below 80% line coverage)
- Tests only: `mvn -q test` | single class: `mvn -q -Dtest=OrderServiceTest test`
- Compile tests only: `mvn -q test-compile`
- Run locally: `mvn spring-boot:run` (H2, port 8080)
- Coverage report: `target/site/jacoco/index.html`; per-class summary: `bash .claude/skills/run-tests/scripts/coverage-summary.sh`
- Local prod-like stack: `docker compose up --build`
- If the team uses the Maven wrapper, replace `mvn` with `./mvnw` everywhere.

## Layout
- `src/main/java/com/example/orders` — controller -> service -> repository -> entity (package by feature)
- `src/main/resources/db/migration` — Flyway `V<n>__description.sql`
- `docs/context/` — architecture, glossary, NFRs (read on demand)
- `docs/stories/<STORY-ID>/` — every artifact for a story: `story.md`, `analysis.md`, `test-cases.md`, `implementation-plan.md`, `review.md`, `infra-check.md`, `pr.md`, `deploy-log.md`
- `k8s/`, `Dockerfile`, `docker-compose.yml`, `.github/workflows/ci.yml`, `scripts/deploy.sh`

## Story workflow (one slash command per phase, human approves between phases)
`/story-analysis` -> `/test-cases` -> `/implement-story` -> `/run-tests` -> `/review-change` -> `/pipeline-check` -> `/infra-check` -> `/pr-description` -> `/deploy staging`
Each phase reads the previous phase's file in `docs/stories/<ID>/`. Do not skip phases or start a phase whose input file is missing.

## Working agreements
- Ask before adding a dependency, changing the public API contract, or lowering the coverage gate.
- Never edit a Flyway migration that is already committed; add a new version.
- Never change a test just to make it pass; if a test looks wrong, stop and explain.
- Never read or write `.env` or `secrets/`. Never run production deploys or `kubectl` against prod; those are human-only.
- Do not commit or push unless asked. Commit message format: `<STORY-ID>: <imperative summary>`.
- Prefer the smallest change that satisfies the acceptance criteria. No unrelated refactors.
- Money is `BigDecimal` with scale 2. Customer email is PII: never log it.

## Context
@docs/context/architecture.md
@docs/context/definition-of-done.md

Glossary and NFRs: read `docs/context/domain-glossary.md` and `docs/context/nfr.md` when the task needs them.
