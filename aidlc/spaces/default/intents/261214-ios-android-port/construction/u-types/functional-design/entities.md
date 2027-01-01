# Functional Design — Entity Model (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer. Every other Unit imports types from U1. Walking-skeleton foundation.
- [unit-of-work-story-map] U1 row: infrastructure marker — types contract; no direct FR — shared infrastructure consumed by all Units.
- [components] PostureTypes (Types layer) — owns all type definitions in iOS; 12 entities captured here.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types.

## Q&A Summary

- Q1: A — All 12 entities captured with full attributes and constraints.
- Q2: A — Yes — validation rules BRx.y for u-types (coordinate ranges 0–100%, confidence 0.0–1.0, timestamp non-null).
- Q3: A — No — frontend-components.md skipped (library kind, no UI).

## Entities.md — Source of Truth

```yaml
entities:
  - name: SessionPhase
    description: The current phase of the session state machine (splash → permission → calibration → monitoring).
    attributes:
      - name: phase
        logical_type: enum
        required: true
        unique: false
        references: []
        allowed_values: [splash, permission, calibration, monitoring]
        default: splash
        min: null
        max: null
        constraints: [transitions_only_via_setPhase]
    entity_constraints: [only_one_active_phase_at_a_time, exactly_four_phases]
    relationships: []

  - name: Keypoint
    description: A single detected body keypoint with screen coordinates and confidence.
    attributes:
      - name: id
        logical_type: int
        required: true
        unique: true
        references: []
        allowed_values: []
        default: null
        min: 0
        max: null
        constraints: [non_negative]
      - name: x
        logical_type: float
        required: true
        unique: false
        references: []
        allowed_values: []
        default: null
        min: 0.0
        max: 100.0
        constraints: [percentage_of_screen_width]
      - name: y
        logical_type: float
        required: true
        unique: false
        references: []
        allowed_values: []
        default: null
        min: 0.0
        max: 100.0
        constraints: [percentage_of_screen_height]
      - name: confidence
        logical_type: float
        required: true
        unique: false
        references: []
        allowed_values: []
        default: null
        min: 0.0
        max: 1.0
        constraints: [confidence_range]
    entity_constraints: [x_and_y_must_be_within_screen_bounds]
    relationships: []

  - name: PoseFrame
    description: A single camera frame's pose detection result, containing keypoints and presence flag.
    attributes:
      - name: timestamp
        logical_type: long
        required: true
        unique: true
        references: []
        allowed_values: []
        default: null
        min: 0
        max: null
        constraints: [monotonically_increasing]
      - name: keypoints
        logical_type: list<Keypoint>
        required: true
        unique: false
        references: [Keypoint]
        allowed_values: []
        default: []
        min: 0
        max: null
        constraints: [at_least_one_keypoint_if_presence_detected]
      - name: presence
        logical_type: enum
        required: true
        unique: false
        references: [DetectionPresence]
        allowed_values: [detected, not_detected]
        default: not_detected
        min: null
        max: null
        constraints: []
    entity_constraints: [if_presence_detected_then_keypoints_non_empty]
    relationships:
      - entity: Keypoint
        cardinality: one_to_many
        direction: contains
        owned_by: PoseFrame

  - name: PostureVerdict
    description: The judged posture outcome (good / slouch / not-detected) for a frame.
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
      - entity: DisplayedPosture
        cardinality: many_to_one
        direction: references
        owned_by: DisplayedPosture

  - name: ReferenceVector
    description: The resolved reference vector (gravity → shoulderLine → imageVertical) used for posture judgment.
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
      - name: gravity
        logical_type: float_array
        required: true
        unique: false
        references: []
        allowed_values: []
        default: null
        min: null
        max: null
        constraints: [three_elements_x_y_z]
      - name: shoulderLine
        logical_type: float_array
        required: true
        unique: false
        references: []
        allowed_values: []
        default: null
        min: null
        max: null
        constraints: [three_elements_x_y_z]
      - name: imageVertical
        logical_type: float_array
        required: true
        unique: false
        references: []
        allowed_values: []
        default: null
        min: null
        max: null
        constraints: [three_elements_x_y_z]
    entity_constraints: []
    relationships: []

  - name: CalibrationProgress
    description: Accumulated calibration state — elapsed time, sample count, stability.
    attributes:
      - name: elapsed_seconds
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

  - name: CameraPosition
    description: The active camera position (front / back).
    attributes:
      - name: id
        logical_type: enum
        required: true
        unique: true
        references: []
        allowed_values: [front, back]
        default: front
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []

  - name: CameraAuthorization
    description: Camera permission status (granted / denied / not-determined).
    attributes:
      - name: status
        logical_type: enum
        required: true
        unique: true
        references: []
        allowed_values: [granted, denied, not_determined]
        default: not_determined
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []

  - name: DetectionPresence
    description: Whether a person is detected in the current frame.
    attributes:
      - name: id
        logical_type: enum
        required: true
        unique: true
        references: []
        allowed_values: [detected, not_detected]
        default: not_detected
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []

  - name: DisplayedPosture
    description: The posture value displayed to the user (good / slouch / not_detected).
    attributes:
      - name: id
        logical_type: enum
        required: true
        unique: true
        references: []
        allowed_values: [good, slouch, not_detected]
        default: good
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []

  - name: MotionUpdateFrequency
    description: The gravity sensor update frequency (30/15/10 Hz).
    attributes:
      - name: id
        logical_type: enum
        required: true
        unique: true
        references: []
        allowed_values: [30Hz, 15Hz, 10Hz]
        default: 30Hz
        min: null
        max: null
        constraints: []
    entity_constraints: []
    relationships: []
```

## Entity Summary (human-readable)

| Entity | Description | Key Attributes | Constraints |
|--------|-------------|----------------|-------------|
| SessionPhase | The current phase of the 4-phase session state machine | phase (enum) | One active phase at a time; exactly 4 phases |
| Keypoint | Detected body keypoint with coordinates and confidence | id, x, y, confidence | x,y in [0,100]; confidence in [0.0,1.0] |
| PoseFrame | Camera frame pose result | timestamp, keypoints, presence | If presence detected, keypoints non-empty |
| PostureVerdict | Judged posture outcome | id, verdict, timestamp | Verdict in [good, slouch, not_detected] |
| ReferenceVector | Resolved reference vector for posture judgment | id, gravity, shoulderLine, imageVertical | Each array has 3 elements |
| CalibrationProgress | Calibration accumulation state | elapsed_seconds, samples | elapsed_seconds ≤ 5.0 |
| SessionSnapshot | Session snapshot for overlay/monitoring | id, phase, verdict, timestamp | References SessionPhase and DisplayedPosture |
| CameraPosition | Active camera position | id (enum) | [front, back] |
| CameraAuthorization | Camera permission status | status (enum) | [granted, denied, not_determined] |
| DetectionPresence | Person detection flag | id (enum) | [detected, not_detected] |
| DisplayedPosture | Displayed posture value | id (enum) | [good, slouch, not_detected] |
| MotionUpdateFrequency | Gravity sensor frequency | id (enum) | [30Hz, 15Hz, 10Hz] |

## Notes

- All 12 entities are owned solely by PostureTypes (u-types). No other Unit owns entities.
- Gravity and reference-vector data are passed by value (ADR-004 domain purity).
- Entities are pure data contracts — no behavior, no Services references.
