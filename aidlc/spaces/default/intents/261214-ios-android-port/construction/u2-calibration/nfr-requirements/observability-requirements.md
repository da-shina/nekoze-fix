# Observability Requirements — u2-calibration (MVP)

## Sources

- NFR1 — On-device processing only [requirements.md]
- Scope: MVP, JUnit 5 only, no UI tests [requirements.md NFR6]
- Metrics logging deferred to post-MVP [requirements.md Out of Scope]

## Requirements

| ID | Requirement | Target | Source |
|----|-------------|--------|--------|
| NFR6.1 | CalibrationLogic unit tests cover happy path (5.0s stable accumulation → completion) | JUnit 5 | NFR6 |
| NFR6.2 | TimedConditionGate unit tests cover at least two error/edge cases (timeout instability, dropout reset) | JUnit 5 | NFR6, NFR5 |
| NFR5.1 | Test-after ordering: implement CalibrationLogic/TimedConditionGate, then write and run their tests | test-after | NFR5 |
| NFR5.2 | Line coverage floor of 80% for u2-calibration source before CI merge | ≥80% line coverage | NFR5 |
| Metrics logging | Deferred to post-MVP; no observability instrumentation in MVP | N/A | Out of Scope |
