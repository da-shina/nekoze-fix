# Functional Design — Business Rules (Unit: u2-calibration)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U3 — u2-calibration (ui): Calibration flow — calibration screen (CalibrationView), 5.0s stable accumulation (CalibrationLogic), timed condition gate (TimedConditionGate). Depends on U1 and U2.
- [contract-summary] C-02 — U1 owns type definitions contract; U3 consumes CalibrationProgress, SessionSnapshot from U1.
- [requirements] FR3–FR3.4, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s.

## Rules.md — Source of Truth

```yaml
rules:
  - id: BR3.1
    statement: User starts calibration via a tap on the Start calibration button.
    category: validation
    applies_to: CalibrationView
    trigger: On user tap start calibration button
    logic: IF tap on Start calibration THEN set CalibrationView.isCalibrating to true; start calibration accumulation
    violation_behavior: Reject; do not start calibration
    source: FR3.1

  - id: BR3.2
    statement: Calibration accumulates stable posture samples for 5.0 seconds (median ±5° stability, dropout tolerance 1.0s).
    category: constraint
    applies_to: CalibrationLogic
    trigger: On calibration accumulation
    logic: IF accumulated samples stable (median ±5°) AND elapsedSeconds ≤ 5.0 THEN continue accumulation; IF elapsedSeconds > 5.0 THEN stop with calibration_timeout
    violation_behavior: Stop accumulation; trigger calibration completion or failure
    source: FR3.2

  - id: BR3.3
    statement: On calibration completion, applies baseline posture and transitions to monitoring phase.
    category: constraint
    applies_to: SessionSnapshot, PostureSessionManager
    trigger: On calibration complete
    logic: IF calibration complete THEN apply baseline posture; transition session phase to monitoring via setPhase
    violation_behavior: Do not transition; remain in calibration phase
    source: FR3.3

  - id: BR3.4
    statement: User can pause/resume calibration by tapping.
    category: validation
    applies_to: CalibrationView
    trigger: On user tap during calibration
    logic: IF isCalibrating AND not isPaused THEN set isPaused to true (pause); IF isCalibrating AND isPaused THEN set isPaused to false (resume)
    violation_behavior: Ignore tap; maintain current pause state
    source: FR3.4

  - id: BR3.5
    statement: TimedConditionGate fires once when requiredDuration is met, and resets when condition becomes false.
    category: constraint
    applies_to: TimedConditionGate
    trigger: On condition evaluation
    logic: IF elapsedDuration ≥ requiredDuration AND not fired THEN set fired to true; IF condition becomes false THEN set elapsedDuration to 0; set fired to false
    violation_behavior: Do not fire; do not reset
    source: FR3.2 (calibration gate), FR5.1 (slouch gate via U4)

  - id: BR3.6
    statement: CalibrationView elapsedSeconds must not exceed 5.0.
    category: constraint
    applies_to: CalibrationView.elapsedSeconds
    trigger: On CalibrationView update
    logic: IF elapsedSeconds > 5.0 THEN reject with calibration_timeout error
    violation_behavior: Reject the update; log validation error; trigger calibration completion
    source: FR3.2
```

## Rules Summary (human-readable)

| Rule ID | Statement | Category | Applies To | Source |
|---|---|---|---|---|
| BR3.1 | User starts calibration via tap | validation | CalibrationView | FR3.1 |
| BR3.2 | Calibration accumulates stable samples for 5.0s | constraint | CalibrationLogic | FR3.2 |
| BR3.3 | On completion, applies baseline and transitions to monitoring | constraint | SessionSnapshot, PostureSessionManager | FR3.3 |
| BR3.4 | User can pause/resume calibration by tapping | validation | CalibrationView | FR3.4 |
| BR3.5 | TimedConditionGate fires once; resets on false | constraint | TimedConditionGate | FR3.2 |
| BR3.6 | CalibrationView elapsedSeconds ≤ 5.0 | constraint | CalibrationView | FR3.2 |

## Notes

- Rules BR3.1–BR3.6 are owned by u2-calibration (ui kind).
- Rules are pure validation/constraints — no Services references (ADR-004 domain purity).
- CalibrationLogic and TimedConditionGate depend only on U1 types (domain purity).
- BR3.5 covers both calibration (5.0s stable accumulation) and slouch detection (5.0s continuous slouch via U4).
