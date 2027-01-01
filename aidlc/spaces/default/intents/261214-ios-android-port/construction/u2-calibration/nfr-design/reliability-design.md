# Reliability Design — u2-calibration (MVP)

## Sources

- NFR1.6–NFR1.10 [nfr-requirements/reliability-requirements.md]
- BR3.2, BR3.5 [functional-design/rules.md]
- Contract C-04 [contract-summary.md]

## Design Decisions

| ID | Requirement | Design Solution | Rationale |
|----|-------------|-----------------|-----------|
| NFR1.6 | TimedConditionGate fires exactly once at 5.0s | `fired` flag set on first fire; gate ignores subsequent checks until reset | Exactly-once semantics |
| NFR1.7 | Gate resets on condition false | `startTimeMs = -1; fired = false` when condition becomes false | Clean reset for pause/resume (BR3.4) |
| NFR1.8 | Dropout tolerance ≤1.0s gap | TimedConditionGate tracks continuous condition duration; a 1.0s gap resets elapsedDuration → 0 | Matches BR3.2 dropout tolerance |
| NFR1.9 | All calibration failure modes handled via sealed CalibrationResult | CalibrationListener receives Completed / Failed(Timeout|Unstable|Dropout|Cancelled); U2 handles each variant | No silent failures; C-04 sealed result |
| NFR1.10 | Domain layer pure; no Services references | CalibrationLogic imports only value types (ReferenceVector, gravity) from U1; zero references to U2 services | project.md Mandated (ADR-004) |

## Failure Mode Handling

| Failure Mode | Trigger | Handling |
|--------------|---------|----------|
| Timeout | 5.0s not met | Failed(Timeout) → U2 may offer restart |
| Unstable | Samples exceed median ±5° | Failed(Unstable) → accumulation continues until stable or timeout |
| Dropout | Gap >1.0s | Failed(Dropout) → reset and restart accumulation |
| Cancelled | User taps pause/resume | Failed(Cancelled) → gate resets, session stays in Calibration |

## Code Snippets (illustrative, ≤15 lines)

```kotlin
// CalibrationResult sealed interface — all failure modes explicit, none silent
sealed interface CalibrationResult {
    object Completed : CalibrationResult
    data class Failed(val reason: CalibrationFailure) : CalibrationResult
}
sealed class CalibrationFailure(val message: String) {
    object Timeout : CalibrationFailure("Calibration timed out after 5.0s")
    object Unstable : CalibrationFailure("Posture samples did not stabilize within median ±5°")
    object Dropout : CalibrationFailure("Dropout tolerance (1.0s) exceeded")
    object Cancelled : CalibrationFailure("Calibration cancelled by user")
}
```
