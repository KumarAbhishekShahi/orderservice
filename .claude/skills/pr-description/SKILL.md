---
name: pr-description
description: Draft a pull request title, description and commit message from the branch diff, linked to the story with AC-to-test traceability, test evidence and rollout notes. Use when the change is ready for a pull request.
argument-hint: "[STORY-ID]"
allowed-tools: Bash(git diff *) Bash(git log *) Bash(git status *) Bash(git branch *)
---
## Branch
!`git branch --show-current`

## Commits since main
!`git log --oneline main..HEAD || true`

## Files changed vs main
!`git diff --stat main...HEAD || true`

## Task
Draft the pull request for story $ARGUMENTS using [pr-template.md](pr-template.md).

1. If the git sections above are empty, `main` may not be the base branch: ask which branch to compare with.
2. Read `docs/stories/$ARGUMENTS/` (analysis, test-cases, review, infra-check) and use them as the source for traceability, risks and rollout notes. Do not invent test results: take numbers from the last `/run-tests` output or re-run `mvn -B verify`.
3. Write `docs/stories/$ARGUMENTS/pr.md`. Title format: `$ARGUMENTS: <imperative summary>` (under 72 characters).
4. Print the title and a proposed commit message. Do not push or create the PR; if the user wants `gh pr create --body-file docs/stories/$ARGUMENTS/pr.md`, ask first.
