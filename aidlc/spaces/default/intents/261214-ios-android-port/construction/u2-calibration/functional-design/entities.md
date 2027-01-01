# Functional Design — Entity Model (Unit: u2-calibration)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U3 — u2-calibration (ui): Calibration flow — calibration screen (CalibrationView), 5.0s stable accumulation (CalibrationLogic), timed condition gate (TimedConditionGate). Depends on U1 and U2.
- [contract-summary] C-02 — U1 owns type definitions contract; U3 consumes CalibrationProgress, SessionSnapshot from U1.
- [functional-design] u2-calibration defines calibration flow: 5.0s stable accumulation with median ±5° stability and 1.0s dropout tolerance, baseline posture application, transition to monitoring phase.

## Entities.md — Source of Truth

```yaml
entities:
  - name: CalibrationProgress
    description: Calibration accumulation state — elapsed time, sample count, stability.
    attributes:
      - name: elapsedSeconds
        logical_type: float
        required: true
        unique: false
        references: []
        allowed_values: []
        default: 0.0
        min: 0.0
        max: 5.0
        constraints: [not_exceed_calibration_duration]
      - name: samples
        logical_type: int
        required: true
        unique: false
        references: []
        allowed_values: []
        default: 0
        min: 0
        max: null
        constraints: [non_negative]
    entity_constraints: [elapsed_seconds_must_not_exceed_5.0]
    relationships: []

  - name: SessionSnapshot
    description: A point-in-time snapshot of the session (phase, verdict, timestamp) used by overlay and monitoring.
    attributes:
      - name: id
        logical_type: string
        required: true
        unique: true
        references: []
        allowed_values: []
        default: null
        min: null
        max: null
        constraints: []
      - name: phase
        logical_type: enum
        required: true
        unique: false
        references: [SessionPhase]
        allowed_values: [splash, permission, calibration, monitoring]
        default: splash
        min: null
        max: null
        constraints: []
      - name: verdict
        logical_type: enum
        required: true
        unique: false
        references: [DisplayedPosture]
        allowed_values: [good, slouch, not_detected]
        default: not_detected
        min: null
        max: null
        constraints: []
      - name: timestamp
        logical_type: long
        required: true
        unique: false
        references: []
        allowed_values: []
        default: null
        min: 0
        max: null
        constraints: [monotonically_increasing]
    entity_constraints: []
    relationships:
      - entity: SessionPhase
        cardinality: many_to_one
        direction: references
        owned_by: SessionPhase
      - entity: DisplayedPosture
        cardinality: many_to_one
        direction: references
        owned_by: DisplayedPosture

  - name: CalibrationView
    description: Calibration screen with camera preview, overlay, 5.0s timer, tap pause/resume.
    attributes:
      - name: isCalibrating
        logical_type: boolean
        required: true
        unique: true
        references: []
        allowed_values: [true, false]
        default: false
        min: null
        max: null
        constraints: []
      - name: elapsedSeconds
        logical_type: float
        required: true
        unique: false
        references: [CalibrationProgress]
        allowed_values: []
        default: 0.0
        min: 0.0
        max: 5.0
        constraints: [not_exceed_calibration_duration]
      - name: isPaused
        logical_type: boolean
        required: true
        unique: false
        references: []
        allowed_values: [true, false]
        default: false
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []

  - name: CalibrationLogic
    description: 5.0-second stable posture accumulation with median ±5° stability and 1.0s dropout tolerance.
    attributes:
      - name: accumulatedSamples
        logical_type: list<float>
        required: true
        unique: false
        references: []
        allowed_values: []
        default: []
        min: 0
        max: null
        constraints: []
      - name: medianAngle
        logical_type: float
        required: false
        unique: false
        references: []
        allowed_values: []
        default: null
        min: null
        max: null
        constraints: []
      - name: stabilityChecked
        logical_type: boolean
        required: true
        unique: false
        references: []
        allowed_values: [true, false]
        default: false
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []

  - name: TimedConditionGate
    description: requiredDuration continuous-condition gate that fires once and resets on false.
    attributes:
      - name: requiredDuration
        logical_type: float
        required: true
        unique: true
        references: []
        allowed_values: []
        default: 5.0
        min: 0.0
        max: null
        constraints: []
      - name: elapsedDuration
        logical_type: float
        required: true
        unique: false
        references: []
        allowed_values: []
        default: 0.0
        min: 0.0
        max: null
        constraints: [not_exceed_required_duration]
      - name: fired
        logical_type: boolean
        required: true
        unique: false
        references: []
        allowed_values: [true, false]
        default: false
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []
```

## Entity Summary (human-readable)

| Entity | Description | Key Attributes | Constraints |
|---|---|---|---|
| CalibrationProgress | Calibration accumulation state | elapsedSeconds, samples | elapsedSeconds ≤ 5.0 |
| SessionSnapshot | Session snapshot for overlay/monitoring | id, phase, verdict, timestamp | References one SessionPhase and one DisplayedPosture |
| CalibrationView | Calibration screen state | isCalibrating, elapsedSeconds, isPaused | elapsedSeconds ≤ 5.0 |
| CalibrationLogic | 5.0s stable accumulation domain logic | accumulatedSamples, medianAngle, stabilityChecked | — |
| TimedConditionGate | requiredDuration continuous-condition gate | requiredDuration, elapsedDuration, fired | elapsedDuration ≤ requiredDuration |

## Notes

- CalibrationProgress and SessionSnapshot are owned by U1 (u-types) and consumed by this unit per contract C-02.
- CalibrationView, CalibrationLogic, and TimedConditionGate are unit-local workflow/domain entities owned by u2-calibration.
- Entities are pure data contracts — no behavior, no Services references (ADR-004 domain purity).
- All processing is on-device (NFR1); no network, server, or database.
