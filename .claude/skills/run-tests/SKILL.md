---
name: run-tests
description: Run the build, tests and JaCoCo coverage, summarize results, diagnose failures and close coverage gaps on changed code. Use when asked to run tests, check coverage, verify the build, or when a build or test failure needs diagnosing.
argument-hint: "[STORY-ID]"
allowed-tools: Bash(mvn *) Bash(bash .claude/skills/run-tests/scripts/*) Bash(git diff *) Bash(git status *)
---
# Test and coverage run

1. Run `mvn -B verify`. If output is long, read only the end plus `target/surefire-reports/*.txt` for failures.
2. Summarize: tests run / passed / failed / skipped, build result, and whether the coverage gate passed.
3. **On failures:** for each failing test give the cause in one line (assertion, exception, wiring, migration), then fix the *production* code. Do not edit a test unless it is demonstrably wrong; if so, say why first. Re-run. Maximum 3 fix attempts, then stop and report what you tried. Re-run a failure once before treating it as flaky, and never retry in a loop.
4. **Coverage:** run `bash .claude/skills/run-tests/scripts/coverage-summary.sh`. Compare against `git diff --name-only main` and list changed production classes below 90% line coverage with the uncovered methods or branches (read `target/site/jacoco/` or the source).
5. Propose the missing tests as a short list (TC-style: given/when/then) and add them if the user agrees. Never lower the gate in `pom.xml` and never exclude classes to pass it.
6. If `$ARGUMENTS` is a story id, append a "Test run" section (date, results, coverage table) to `docs/stories/$ARGUMENTS/test-cases.md`.
