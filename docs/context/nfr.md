# Non-functional requirements

- Performance: p95 latency under 300 ms for single-order endpoints at 50 rps.
- Availability: 99.9% monthly; zero-downtime deploys (rolling, readiness-gated).
- Security: validate all input at the controller; no entity exposure in API; no PII (email) in logs; no secrets in git or images.
- Data: money in `BigDecimal`/`NUMERIC(12,2)`; migrations backward compatible and immutable once committed.
- Observability: Actuator health probes enabled; log at INFO for business events, WARN for rejected requests, never log request bodies.
- Compatibility: existing endpoints and response fields must not change shape without an explicit decision (add fields only).
