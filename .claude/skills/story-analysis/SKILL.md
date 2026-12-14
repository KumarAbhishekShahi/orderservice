---
name: story-analysis
description: Analyze a user story (local file or Jira key) into clarified requirements, testable acceptance criteria, impact on existing code, risks and open questions. Use at the start of any new story, or when asked to refine, groom, analyze or break down a story or requirement.
argument-hint: "[STORY-ID]"
allowed-tools: Read Grep Glob Edit(docs/stories/**)
---
# Story analysis for $ARGUMENTS

Goal: turn an informal story into an unambiguous, testable spec and a design sketch. Write no production code and no tests.

## Steps
1. **Load the story.** If `$ARGUMENTS` is a Jira-style key and an Atlassian/Jira MCP tool is connected, fetch it (summary, description, acceptance criteria, comments). Otherwise read `docs/stories/$ARGUMENTS/story.md`. If neither exists, ask the user for the story text and stop.
2. **Load context.** Read `docs/context/domain-glossary.md` and `docs/context/nfr.md`. Architecture and definition of done are already in CLAUDE.md.
3. **Explore the code.** Find the controllers, services, entities, tables and tests this story touches. Read them; do not guess. Record exact file paths.
4. **Write `docs/stories/$ARGUMENTS/analysis.md`** following [template.md](template.md).
5. **Ask the human.** Show the top open questions (max 6, blocking ones first), each with your recommended default. Then stop and wait. Do not proceed to tests or code.
6. When the human answers, update the Decisions section of `analysis.md` and move answered items out of Open questions. Mark the file `Status: APPROVED` only when the human says so.

## Quality bar
- Rewrite every acceptance criterion as Given/When/Then with an id (AC-1, AC-2...). Split compound criteria.
- Surface ambiguities, contradictions and silent gaps (rounding, boundaries, expiry semantics, error behaviour, concurrency, backward compatibility). Do not silently pick an answer: list it as an assumption with a default, or as an open question.
- The Proposed design must name the concrete classes, endpoints, request/response shapes, status codes and migration the later phases will use, so tests and code agree on names.
- Check impact on existing behaviour and rolling deployment (old and new app versions on one schema).
- Estimate size S/M/L with one sentence of reasoning. Do not invent requirements the story does not imply.
