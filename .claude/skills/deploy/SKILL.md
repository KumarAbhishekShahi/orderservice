---
name: deploy
description: Build the image and deploy the service to the STAGING environment, smoke-test it and write a deploy log. Production is never deployed by Claude. Only run when the user explicitly invokes it.
argument-hint: "[STORY-ID] [image-tag]"
arguments: story tag
disable-model-invocation: true
allowed-tools: Bash(mvn *) Bash(git status *) Bash(git rev-parse *) Bash(bash scripts/deploy.sh staging *) Bash(curl *)
---
# Deploy $story to staging (tag: $tag)

## Preflight (stop at the first failure and report)
1. `git status --porcelain` is empty and you are on `main` (or the release branch the user names).
2. `mvn -B verify` passes.
3. `docs/stories/$story/review.md` and `infra-check.md` exist with no open HIGH findings. If `infra-check.md` says NOT READY, stop.
4. Decide the tag: use `$tag` if given, otherwise `git rev-parse --short HEAD`.
5. Confirm with the user: environment (staging), image tag, and the namespace from `scripts/deploy.sh`. Wait for a yes.

## Deploy
6. Run `bash scripts/deploy.sh staging <tag>`. It builds, pushes, applies manifests and waits for the rollout.
7. Smoke test against the staging URL the user provides (or `$STAGING_URL`): `curl -fsS <url>/actuator/health/readiness`, then the story's main happy path from `http/orders.http`. If no URL is available, say so and ask; do not guess hosts.

## Record
8. Write `docs/stories/$story/deploy-log.md`: tag, time, who confirmed, commands run, smoke-test results, and rollback command: `kubectl --context staging -n orders-staging rollout undo deployment/orders-service` (give it to the user; do not run it without approval).

## Production
Never deploy to production, never run kubectl against prod, never set `CONFIRM_PROD`. When staging is verified, produce a short production release checklist (tag, migration notes, rollback plan, monitoring to watch) and tell the human to run the approved production process themselves.
