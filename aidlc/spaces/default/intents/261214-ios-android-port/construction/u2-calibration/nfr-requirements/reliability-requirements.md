# Reliability Requirements — u2-calibration (MVP)

## Sources

- NFR1 — On-device processing only [requirements.md, project.md Mandated]
- BR3.2 — Calibration accumulates stable samples for 5.0s with dropout tolerance 1.0s [functional-spec.md]
- BR3.5 — TimedConditionGate fires once; resets on false [functional-spec.md]

## Requirements

| ID | Requirement | Target | Source |
|----|-------------|--------|--------|
| NFR1.6 | TimedConditionGate fires exactly once when 5.0s stable accumulation is met | Exactly once | BR3.5 |
| NFR1.7 | TimedConditionGate resets elapsedDuration → 0 and fired → false when condition becomes false | Reset on false | BR3.5 |
| NFR1.8 | Dropout tolerance: temporary sample gaps up to 1.0s do not break accumulation | ≤1.0s gap tolerated | BR3.2 |
| NFR1.9 | Calibration failure modes (Timeout, Unstable, Dropout, Cancelled) are handled via sealed CalibrationResult without silent failure | All failure modes handled | C-04 error handling |
| NFR1.10 | Domain layer (CalibrationLogic) remains pure — no Services references, gravity/reference-vector passed by value | Zero Services imports in domain | project.md Mandated |
