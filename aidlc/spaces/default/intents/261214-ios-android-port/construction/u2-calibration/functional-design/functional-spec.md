# Functional Design — Behavioural Specification (Unit: u2-calibration)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U3 — u2-calibration (ui): Calibration flow — calibration screen (CalibrationView), 5.0s stable accumulation (CalibrationLogic), timed condition gate (TimedConditionGate). Depends on U1 and U2.
- [contract-summary] C-02 — U1 owns type definitions contract; U3 consumes CalibrationProgress, SessionSnapshot from U1.
- [stories] This unit implements FR3, FR3.1, FR3.2, FR3.3, FR3.4 per unit-of-work-story-map.md.

## Session Phase State Machine

The session follows a 4-phase state machine: Splash → Permission → Calibration → Monitoring. Calibration is entered from Permission (when camera permission granted) and transitions to Monitoring when calibration completes.

```
mermaid
stateDiagram-v2
    Permission --> Calibration : camera permission granted (BR2.4)
    Calibration --> Monitoring : calibration complete (BR3.3)
    Calibration --> Calibration : tap pause/resume (BR3.4)
```

## Use Case: Calibration Flow (FR3, FR3.1–FR3.4)

1. User taps Start calibration button on CalibrationView; `CalibrationView.isCalibrating` set to true (BR3.1).
2. `CalibrationLogic` accumulates stable posture samples over 5.0 seconds, checking median ±5° stability with 1.0s dropout tolerance (BR3.2).
3. `TimedConditionGate` fires once when 5.0s required duration is met; resets when condition becomes false (BR3.5).
4. On completion, baseline posture is applied and session phase transitions to monitoring via `setPhase` (BR3.3).
5. User can pause/resume calibration by tapping during accumulation (BR3.4).

### CalibrationLogic Domain Logic

`CalibrationLogic` performs pure domain posture accumulation (no Services references; gravity/reference-vector data passed by value per ADR-004):

1. Receive posture samples from the detection pipeline.
2. Accumulate stable posture samples with median ±5° stability check.
3. Apply 1.0s dropout tolerance for temporary sample gaps.
4. On 5.0s stable accumulation complete, signal calibration completion.
5. Apply baseline posture and transition to monitoring phase.

### TimedConditionGate Behavior

`TimedConditionGate` is a generic timed condition gate:

1. Track continuous condition duration (elapsedDuration).
2. Fire once when requiredDuration (5.0s) is met.
3. Reset when the condition becomes false (elapsedDuration → 0, fired → false).
4. Used by both calibration (5.0s stable accumulation) and slouch detection (5.0s continuous slouch via U4).

## Entity-Relationship Diagram

```mermaid
erDiagram
    CalibrationProgress ||--o{ CalibrationView : updates
    SessionPhase ||--o{ SessionSnapshot : references
    SessionSnapshot }o--|| SessionPhase : references
    SessionSnapshot }o--|| DisplayedPosture : references
    TimedConditionGate ||--o{ CalibrationLogic : gates
    CalibrationLogic }o--|| CalibrationProgress : accumulates
```

## Rules Summary

| Rule ID | Statement | Source |
|---|---|---|
| BR3.1 | User starts calibration via tap | FR3.1 |
| BR3.2 | Calibration accumulates stable samples for 5.0s | FR3.2 |
| BR3.3 | On completion, applies baseline and transitions to monitoring | FR3.3 |
| BR3.4 | User can pause/resume calibration by tapping | FR3.4 |
| BR3.5 | TimedConditionGate fires once; resets on false | FR3.2 |
| BR3.6 | CalibrationView elapsedSeconds ≤ 5.0 | FR3.2 |

## Notes

- Types (CalibrationProgress, SessionSnapshot) are consumed from U1 per contract C-02.
- CalibrationView, CalibrationLogic, TimedConditionGate are unit-local entities owned by u2-calibration.
- PostureAnalyzer (U2) is not referenced here; U3 receives posture samples but does not import U2 services (domain purity).
- All processing is on-device (NFR1); no network, server, or database.
