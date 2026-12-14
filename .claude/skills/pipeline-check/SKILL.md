---
name: pipeline-check
description: Validate the CI/build pipeline. Run the same stages locally that .github/workflows/ci.yml runs, audit the workflow for hygiene, and diagnose failing CI logs. Use when asked about the pipeline, CI, build failures on the server, or before merging.
allowed-tools: Bash(mvn *) Bash(docker build *) Bash(actionlint *) Bash(git status *) Bash(git diff *) Read Grep Glob
---
# Pipeline check

1. Read `.github/workflows/ci.yml`. List each job and step in order with the exact command it runs.
2. **Reproduce locally.** Run the equivalent of each build step: `mvn -B verify`. If Docker is available also `docker build -t orders-service:local .` (skip and say so if not). Report pass/fail per stage and the coverage gate result.
3. **Audit hygiene** and report each as OK / GAP with the fix:
   - least-privilege `permissions` (default read-only, `packages: write` only where pushing);
   - action versions pinned (at least a major tag; prefer a commit SHA for third-party actions);
   - dependency cache enabled; `timeout-minutes` set; `concurrency` cancels superseded runs;
   - image is pushed only from `main`; no secrets echoed; PR builds cannot publish;
   - coverage report uploaded even on failure; the same Java version as `pom.xml`.
   Run `actionlint` if installed.
4. **If the user pastes a CI failure** (or `gh run view --log-failed` output is available), find the first real error, state the root cause, and say whether it also fails locally. Fix with the smallest change.
5. Propose workflow edits as a diff and ask before applying. Never add secrets or weaken the coverage gate to make a run pass.
