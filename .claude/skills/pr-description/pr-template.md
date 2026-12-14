## Summary
What changed and why, in 2-4 sentences. Link: <story URL or id>

## Changes
- `path` - what changed

## Acceptance criteria -> tests
| AC | Implemented in | Test |
|----|----------------|------|

## Test evidence
- `mvn -B verify`: PASS, N tests, line coverage X% (gate 80%)
- Manual check: `http/orders.http` requests run against local app: <result>

## Risks and rollout
- Schema: migration `V<n>` backward compatible? yes/no, why
- Config/secrets/infra: none | list
- Rollback: <steps>

## Review notes
- review.md verdict: ...  | infra-check.md verdict: ...

## Checklist
- [ ] Definition of Done met  - [ ] No PII in logs  - [ ] `http/orders.http` updated
