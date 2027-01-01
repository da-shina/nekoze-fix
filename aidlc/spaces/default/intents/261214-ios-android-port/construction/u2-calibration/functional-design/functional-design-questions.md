# Functional Design — Clarifying Questions (Unit: u2-calibration)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U3 — u2-calibration (ui): Calibration flow — calibration screen (CalibrationView), 5.0s stable accumulation (CalibrationLogic), timed condition gate (TimedConditionGate). Depends on U1 and U2.
- [unit-of-work-story-map] U3 covers FR3, FR3.1, FR3.2, FR3.3, FR3.4.
- [contract-summary] C-02 — U1 owns type definitions contract consumed by U3 (CalibrationProgress, SessionSnapshot).
- [requirements] FR3–FR3.4, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s.

## Q1. Frontend components

u2-calibration is a UI unit. Should frontend-components.md be produced with the component hierarchy for CalibrationView?

A. Yes — produce frontend-components.md with component hierarchy, props/state, and interaction flows for CalibrationView
B. No — skip frontend-components.md (functional-spec.md covers UI workflows)
C. Not yet defined

## Q2. CalibrationLogic domain logic

U3 includes CalibrationLogic (5.0s stable accumulation, median ±5° stability, 1.0s dropout tolerance) as pure domain logic. Should functional-spec.md specify CalibrationLogic's sample accumulation, stability check, and dropout handling?

A. Yes — specify CalibrationLogic domain logic in functional-spec.md
B. No — CalibrationLogic is covered by Domain Design; skip in functional-spec.md
C. Not yet defined

## Q3. TimedConditionGate specification

TimedConditionGate (requiredDuration continuous-condition gate) is used by both calibration (5.0s stable accumulation) and slouch detection (5.0s continuous slouch). Should functional-spec.md detail the gate's fire-once/reset-on-false behavior?

A. Yes — detail TimedConditionGate behavior in functional-spec.md
B. No — keep gate behavior at state-machine level only
C. Not yet defined

[X. Other (please specify)]

[Answer]: Q1: A — Yes, produce frontend-components.md with component hierarchy, props/state, and interaction flows for CalibrationView
[Answer]: Q2: A — Yes, specify CalibrationLogic domain logic in functional-spec.md
[Answer]: Q3: A — Yes, detail TimedConditionGate behavior in functional-spec.md
