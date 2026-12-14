---
name: infra-check
description: Audit Dockerfile, docker-compose, Kubernetes manifests, CI and the rollout safety of a story's change (new config, secrets, migrations). Writes an infra check report. Use before merging or deploying, or when asked to check infrastructure.
argument-hint: "[STORY-ID]"
context: fork
agent: infra-auditor
background: false
---
Audit the delivery infrastructure for story $ARGUMENTS (derive the id from the branch name if none was given).

1. Read `Dockerfile`, `docker-compose.yml`, `k8s/*.yaml`, `.github/workflows/ci.yml`, `scripts/deploy.sh`, `src/main/resources/application*.yml`.
2. Run, only if installed: `hadolint Dockerfile` and `kubeconform -strict -ignore-missing-schemas k8s/`. If missing, say so and inspect manually.
3. Apply [checklist.md](checklist.md).
4. **Story infra impact:** from `git diff main...HEAD` and `docs/stories/<ID>/analysis.md`, list new or changed env vars, config keys, secrets, ports, migrations, and resource needs. For each, state whether it is provided in staging and prod manifests. Judge rolling-deploy safety (old and new pods against the same schema) and give a rollback plan including whether the migration can stay applied after rollback.
5. Write `docs/stories/<ID>/infra-check.md`: findings table (severity | `file:line` | finding | fix), Story infra impact, Rollout and rollback plan, Verdict (READY / NOT READY).
6. Return a 5-line summary. Do not edit any infrastructure file.
