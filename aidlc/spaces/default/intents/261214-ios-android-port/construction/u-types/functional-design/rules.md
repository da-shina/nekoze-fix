# Functional Design — Business Rules (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract. Zero dependencies; leaf layer.
- [components] PostureTypes (Types layer) — owns all type definitions.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract.
- [requirements] NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; Q4 confirmed thresholds unchanged from iOS.

## Q&A Summary

- Q2: A — Yes — validation rules BRx.y for u-types (coordinate ranges 0–100%, confidence 0.0–1.0, timestamp non-null).

## Rules.md — Source of Truth

```yaml
rules:
  - id: BR1.1
    statement: Keypoint x and y coordinates must be within screen bounds [0, 100] representing percentage of screen width/height.
    category: validation
    applies_to: Keypoint.x, Keypoint.y
    trigger: On Keypoint creation or update
    logic: IF x < 0 OR x > 100 OR y < 0 OR y > 100 THEN reject with out_of_bounds error
    violation_behavior: Reject the keypoint; log validation error; do not include in PoseFrame
    source: NFR7 (code style / data validation)

  - id: BR1.2
    statement: Keypoint confidence must be within [0.0, 1.0].
    category: validation
    applies_to: Keypoint.confidence
    trigger: On Keypoint creation or update
    logic: IF confidence < 0.0 OR confidence > 1.0 THEN reject with invalid_confidence error
    violation_behavior: Reject the keypoint; log validation error; do not include in PoseFrame
    source: NFR7

  - id: BR1.3
    statement: PoseFrame timestamp must be monotonically increasing.
    category: constraint
    applies_to: PoseFrame.timestamp
    trigger: On PoseFrame creation
    logic: IF new_timestamp <= previous_timestamp THEN reject with stale_timestamp error
    violation_behavior: Reject the PoseFrame; log validation error; do not process further
    source: ADR-001 (one-way dependency, deterministic data flow)

  - id: BR1.4
    statement: If PoseFrame.presence is detected, PoseFrame.keypoints must be non-empty.
    category: constraint
    applies_to: PoseFrame.presence, PoseFrame.keypoints
    trigger: On PoseFrame creation
    logic: IF presence == detected AND keypoints IS EMPTY THEN reject with inconsistent_presence error
    violation_behavior: Reject the PoseFrame; log validation error
    source: FR4.2 (posture judgment requires keypoints)

  - id: BR1.5
    statement: CalibrationProgress.elapsed_seconds must not exceed 5.0 (calibration duration).
    category: constraint
    applies_to: CalibrationProgress.elapsed_seconds
    trigger: On CalibrationProgress update
    logic: IF elapsed_seconds > 5.0 THEN reject with calibration_timeout error
    violation_behavior: Reject the update; log validation error; trigger calibration completion or failure
    source: FR3.2 (5.0s calibration accumulation)

  - id: BR1.6
    statement: SessionPhase transitions only via setPhase (sole write path).
    category: constraint
    applies_to: SessionPhase.phase
    trigger: On SessionPhase change
    logic: IF phase change not through setPhase THEN reject with unauthorized_transition error
    violation_behavior: Reject the change; log security error
    source: ADR-002 (single Session component owns phase state)

  - id: BR1.7
    statement: Only one SessionPhase is active at a time.
    category: constraint
    applies_to: SessionPhase
    trigger: On SessionPhase read or transition
    logic: IF more than one phase marked active THEN reject with multiple_active_phases error
    violation_behavior: Reject; log validation error; reset to last valid phase
    source: ADR-002

  - id: BR1.8
    statement: SessionSnapshot must reference exactly one SessionPhase and one DisplayedPosture.
    category: constraint
    applies_to: SessionSnapshot.phase, SessionSnapshot.verdict
    trigger: On SessionSnapshot creation
    logic: IF phase IS NULL OR verdict IS NULL THEN reject with incomplete_snapshot error
    violation_behavior: Reject the snapshot; log validation error
    source: FR4.1 (posture indicator requires phase and verdict)

  - id: BR1.9
    statement: ReferenceVector arrays (gravity, shoulderLine, imageVertical) must each have exactly 3 elements (x, y, z).
    category: validation
    applies_to: ReferenceVector.gravity, ReferenceVector.shoulderLine, ReferenceVector.imageVertical
    trigger: On ReferenceVector creation or update
    logic: IF any array length != 3 THEN reject with invalid_vector error
    violation_behavior: Reject the ReferenceVector; log validation error
    source: ADR-004 (reference vector resolution gravity → shoulderLine → imageVertical)

  - id: BR1.10
    statement: CameraAuthorization status transitions follow granted → denied → not_determined lifecycle only, including self-loops for wait/retry and steady-state.
    category: authorization
    applies_to: CameraAuthorization.status
    trigger: On CameraAuthorization change
    logic: IF transition not in [(not_determined→granted), (not_determined→denied), (not_determined→not_determined), (denied→not_determined), (denied→granted), (granted→denied), (granted→granted)] THEN reject with invalid_transition error
    violation_behavior: Reject the change; log authorization error
    source: FR2 (camera permission lifecycle)

  - id: BR1.11
    statement: MotionUpdateFrequency must be one of 30Hz, 15Hz, or 10Hz.
    category: validation
    applies_to: MotionUpdateFrequency.id
    trigger: On MotionUpdateFrequency creation
    logic: IF id not in [30Hz, 15Hz, 10Hz] THEN reject with invalid_frequency error
    violation_behavior: Reject; log validation error; default to 30Hz
    source: NFR4 (pose detection via CameraX MLKit integration)

  - id: BR1.12
    statement: All timestamps must be non-null and expressed in milliseconds since epoch.
    category: validation
    applies_to: PoseFrame.timestamp, SessionSnapshot.timestamp
    trigger: On entity creation
    logic: IF timestamp IS NULL OR timestamp < 0 THEN reject with invalid_timestamp error
    violation_behavior: Reject the entity; log validation error
    source: NFR7 (code style / data consistency)
```

## Rules Summary (human-readable)

| Rule ID | Statement | Category | Applies To | Source |
|---------|-----------|----------|------------|--------|
| BR1.1 | Keypoint x,y within [0,100] screen bounds | validation | Keypoint.x, Keypoint.y | NFR7 |
| BR1.2 | Keypoint confidence within [0.0, 1.0] | validation | Keypoint.confidence | NFR7 |
| BR1.3 | PoseFrame timestamp monotonically increasing | constraint | PoseFrame.timestamp | ADR-001 |
| BR1.4 | Presence detected → keypoints non-empty | constraint | PoseFrame | FR4.2 |
| BR1.5 | Calibration elapsed_seconds ≤ 5.0 | constraint | CalibrationProgress.elapsed_seconds | FR3.2 |
| BR1.6 | SessionPhase transitions only via setPhase | constraint | SessionPhase.phase | ADR-002 |
| BR1.7 | Only one SessionPhase active at a time | constraint | SessionPhase | ADR-002 |
| BR1.8 | SessionSnapshot references one phase + one verdict | constraint | SessionSnapshot | FR4.1 |
| BR1.9 | ReferenceVector arrays have exactly 3 elements | validation | ReferenceVector | ADR-004 |
| BR1.10 | CameraAuthorization valid lifecycle transitions | authorization | CameraAuthorization.status | FR2 |
| BR1.11 | MotionUpdateFrequency in [30Hz, 15Hz, 10Hz] | validation | MotionUpdateFrequency.id | NFR4 |
| BR1.12 | Timestamps non-null, milliseconds since epoch | validation | PoseFrame.timestamp, SessionSnapshot.timestamp | NFR7 |

## Notes

- All 12 rules (BR1.1–BR1.12) are owned solely by u-types (library kind).
- Rules are pure validation/constraints — no behavior, no Services references (ADR-004 domain purity).
- BR1.5 enforces the 5.0s calibration duration confirmed in Q4 / ADR-005.
- No business rules are orphaned — every rule traces to a source (FR or ADR or NFR).
