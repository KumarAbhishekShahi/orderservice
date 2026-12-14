---
paths:
  - "src/main/java/**/*Controller.java"
  - "http/*.http"
---
# REST API standards

- Base path `/api/<plural-noun>`. Actions that are not CRUD are sub-resources with POST, e.g. `POST /api/orders/{id}/cancel`.
- Status codes: 200 read/update, 201 create with `Location`, 400 malformed or invalid input, 404 unknown id, 409 conflicting state, 422 well-formed request rejected by a business rule.
- Errors are `application/problem+json`. Do not invent a custom error body.
- Changes to existing responses are additive only (new fields). Removing or renaming a field needs an explicit decision and a new API version.
- Every new or changed endpoint gets an example in `http/orders.http`.
- Do not echo PII more than the resource already contains.
