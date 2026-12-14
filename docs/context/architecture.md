# Architecture

## Shape
Single deployable Spring Boot service, layered by feature package.

    HTTP client -> OrderController -> OrderService -> OrderRepository -> DB
                   (DTO records,       (business rules,  (Spring Data JPA)
                    validation,         @Transactional)
                    error mapping)

## Rules of the layers
- Controller: request/response records, `@Valid`, maps exceptions to RFC 7807 `ProblemDetail`. No business logic, never returns entities.
- Service: all business rules and transactions. Throws `NoSuchElementException` (404), `IllegalStateException` (409), `IllegalArgumentException` (400). Add dedicated exception types only when a rule needs a distinct status or message contract.
- Repository: Spring Data interfaces only, derived queries preferred.
- Entity: JPA state plus small state-transition methods that guard invariants (see `Order.cancel()`).

## Data
- Schema owned by Flyway (`src/main/resources/db/migration`). Hibernate runs with `ddl-auto: validate`.
- H2 in `PostgreSQL` mode for local and tests; PostgreSQL 16 in staging/prod. Migrations must run on both.
- Rolling deployments: old and new app versions run against the same schema for a short time, so migrations must be backward compatible (add nullable/default columns first; never drop or rename in the same release).

## Runtime
- Container image built by `Dockerfile` (multi-stage, non-root UID 10001).
- Kubernetes: 2 replicas, rolling update with `maxUnavailable: 0`, readiness `/actuator/health/readiness`, liveness `/actuator/health/liveness`.
- Config via env vars from ConfigMap (`orders-service-config`); DB credentials from Secret `orders-db` (created out of band, never in git).
- Environments: local (H2) -> staging (`orders-staging`) -> prod (`orders-prod`). Prod deploys are human-approved.

## CI
GitHub Actions `ci.yml`: `mvn -B verify` (tests + JaCoCo gate) then image build; image is pushed to GHCR only from `main`.
