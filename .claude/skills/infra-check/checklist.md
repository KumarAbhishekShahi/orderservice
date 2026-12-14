# Infra checklist

## Dockerfile
- Multi-stage; JRE-only runtime; pinned tags (digest preferred); non-root numeric USER; no secrets or build tools in the final image; `.dockerignore` present; sensible JVM memory flags for containers.

## Kubernetes
- requests and limits set; readiness and liveness probes hit Actuator probe endpoints; rolling update with `maxUnavailable: 0`; at least 2 replicas.
- `runAsNonRoot`, `allowPrivilegeEscalation: false`, `readOnlyRootFilesystem` with a writable `/tmp`, capabilities dropped.
- Config from ConfigMap, credentials from Secret, nothing sensitive in plain manifests.
- Consider PodDisruptionBudget and graceful shutdown (`server.shutdown: graceful`) for production.

## docker-compose
- Local-only credentials clearly labelled; DB health check; app waits for DB.

## CI/CD
- Least privilege permissions; pinned actions; timeouts; image pushed only from `main`; deploy to prod gated by manual approval.

## Rollout safety
- Migration is backward compatible with the previous app version; rollback does not require reverting the schema.
- Every new env var or secret exists in each environment before the new version rolls out.
