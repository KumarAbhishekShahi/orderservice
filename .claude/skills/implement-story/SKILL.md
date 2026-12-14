---
name: implement-story
description: Implement an approved story so that its pre-written tests pass, following project conventions. Only run when the user explicitly invokes it.
argument-hint: "[STORY-ID]"
disable-model-invocation: true
---
# Implement $ARGUMENTS

## Preconditions (check, then stop if any fails)
- `docs/stories/$ARGUMENTS/analysis.md` is APPROVED and `test-cases.md` is APPROVED with tests generated.
- You are on a feature branch, not `main`. If on `main`, propose `feature/$ARGUMENTS-<short-slug>` and create it with `git switch -c` after the user agrees.

## Steps
1. **Plan.** Write `docs/stories/$ARGUMENTS/implementation-plan.md`: ordered small slices (typically migration -> entity -> repository -> service -> controller -> http examples), the files each slice touches, and the tests that turn green after each slice. Show it and wait for "go".
2. **Implement slice by slice.** After each slice run only the relevant tests, e.g. `mvn -q -Dtest=OrderServiceTest test`. Stay inside the design in `analysis.md`; if the design is wrong, stop and explain rather than drifting.
3. **Schema changes** follow `.claude/rules/db-migrations.md`. Create a new migration; never edit a committed one.
4. **Full check.** Run `mvn -B verify`. Fix failures in production code. If a test seems wrong, stop and explain; do not edit it to pass.
5. **Docs.** Add or update examples in `http/orders.http` for new or changed endpoints.
6. **Finish.** Summarise files changed per slice, tests now green, and anything deferred. Propose a commit message `$ARGUMENTS: <summary>`. Do not commit or push unless asked.

## Never
Add dependencies, change existing response shapes, lower the coverage gate, or refactor unrelated code without asking.
