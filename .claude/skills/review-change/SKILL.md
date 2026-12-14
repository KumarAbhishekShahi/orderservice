---
name: review-change
description: Independent code review of the current branch against project standards (correctness, security, API design, transactions, tests, migrations). Writes a review report. Use before opening a PR or when asked to review code.
argument-hint: "[STORY-ID]"
context: fork
agent: code-reviewer
background: false
---
Review the changes on this branch for story $ARGUMENTS. If no id was given, derive it from the branch name (`git branch --show-current`).

1. Get the change set with read-only git: `git diff main...HEAD` (use `git diff HEAD` too for uncommitted work) and `git log --oneline main..HEAD`. If `main` does not exist, ask which base branch to use.
2. Read the story files `docs/stories/<ID>/analysis.md` and `test-cases.md`, and the rules in `.claude/rules/`. Read full source files around each change, not only the hunks.
3. Review against [checklist.md](checklist.md). Check each acceptance criterion: is it implemented, and is there a test that would fail if it were not?
4. Write `docs/stories/<ID>/review.md`:
   - Verdict: APPROVE / CHANGES REQUESTED
   - Findings table: severity | `path:line` | issue | suggested fix
   - AC traceability table: AC | implemented in | proven by test
   - One short paragraph on what you checked and found fine
5. Return a 5-line summary of the verdict and the HIGH/MEDIUM findings. Do not modify any file other than `review.md`.
