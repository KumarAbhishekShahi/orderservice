---
name: test-cases
description: Design test cases from an approved story analysis and generate failing JUnit 5 tests first (TDD red phase). Use after story analysis is approved, or when asked for test cases, a test plan, or to generate tests for a story.
argument-hint: "[STORY-ID]"
---
# Test design and generation for $ARGUMENTS

## Preconditions
Read `docs/stories/$ARGUMENTS/analysis.md`. It must exist, say `Status: APPROVED`, and have no blocking open questions. If not, stop and tell the user.

## Phase A: test case matrix (then wait for approval)
1. Read `.claude/rules/testing.md` and the existing tests (`OrderServiceTest`, `OrderControllerTest`) to copy their style.
2. Write `docs/stories/$ARGUMENTS/test-cases.md` per [template.md](template.md).
3. Coverage rules for the matrix:
   - every AC has at least one positive and one negative case;
   - every numeric or date rule has boundary cases (below, at, above);
   - include cases for invalid input, unknown ids, wrong state, duplicate/repeat requests, and unchanged behaviour of existing flows (regression);
   - include a migration/mapping test when the schema changes;
   - choose the lowest level that proves the rule: unit (service/entity), web (`@WebMvcTest`), persistence (`@DataJpaTest`), integration (`@SpringBootTest`).
4. Show a short summary (counts per level and per AC) and ask for approval. **Stop.**

## Phase B: generate tests (only after the human approves the matrix)
1. Create or extend test classes so each row of the matrix maps to exactly one test method; put the `Class#method` back into the matrix.
2. Tests target the names in the Proposed design of `analysis.md`. Production types that do not exist yet are expected: do not create production code in this skill.
3. Run `mvn -q test-compile`. The only failures allowed are "cannot find symbol" for types or methods defined in the design. Fix any other compile error in the tests.
4. Report: number of tests, and confirm they are red for the right reason.

## Never
Weaken a test, use `Thread.sleep`, hit the network, or add `@Disabled`.
