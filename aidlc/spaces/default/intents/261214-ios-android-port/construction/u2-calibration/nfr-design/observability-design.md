# Observability Design — u2-calibration (MVP)

## Sources

- NFR5.1–NFR5.2, NFR6.1–NFR6.2 [nfr-requirements/observability-requirements.md]
- Scope: MVP, JUnit 5 only, no UI tests [requirements.md]

## Design Decisions

| ID | Requirement | Design Solution | Rationale |
|----|-------------|-----------------|-----------|
| NFR5.1 | Test-after ordering: implement CalibrationLogic/TimedConditionGate, then write and run tests | CalibrationLogicTest and TimedConditionGateTest written in JUnit 5 after implementation | NFR5 methodology |
| NFR5.2 | ≥80% line coverage before CI merge | JUnit 5 tests target CalibrationLogic and TimedConditionGate; coverage measured per module | NFR5 mvp scope floor |
| NFR6.1 | Happy path test (5.0s stable accumulation → completion) | JUnit 5 test simulates stable samples for 5.0s, asserts Completed | Core calibration path |
| NFR6.2 | At least two error/edge case tests | Tests for timeout instability and dropout reset | Edge coverage requirement |
| Metrics logging | Deferred to post-MVP | No metrics instrumentation, no logging framework in u2-calibration MVP | Out of Scope |

## Applicability Note

This unit is `ui` kind; `observability-design` is declared for `service` kind only in `produces_kinds`. Observability for u2-calibration is limited to JUnit 5 unit tests (NFR5/NFR6) — no service-tier metrics, tracing, or alerting constructs apply in MVP.
