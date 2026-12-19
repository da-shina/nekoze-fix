# Functional Design — Behavioral Specification (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer. Every other Unit imports types from U1. Walking-skeleton foundation.
- [unit-of-work-story-map] U1 row: infrastructure marker — types contract; no direct FR — shared infrastructure consumed by all Units.
- [components] PostureTypes (Types layer) — owns all type definitions in iOS; 12 entities captured here.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types.
- [entities] 12 entities defined in entities.md (source of truth for data shape).
- [rules] 12 business rules BR1.1–BR1.12 defined in rules.md (source of truth for decision logic).

## Q&A Summary

- Q1: A — All 12 entities captured with full attributes and constraints.
- Q2: A — Yes — validation rules BRx.y for u-types.
- Q3: A — No — frontend-components.md skipped (library kind, no UI).

## Functional Specification

u-types is a library unit — it defines the shared type contract consumed by all other Units. It has no UI, no user-facing workflows, and no external API. Its behavioral specification covers:

1. **Session phase lifecycle** — the 4-phase session state machine transitions (splash → permission → calibration → monitoring).
2. **Calibration state machine** — the 5.0s calibration accumulation lifecycle (idle → accumulating → completed/failed/cancelled).
3. **Pose verdict emission** — how PostureVerdict is produced from pose frames and reference vectors.
4. **Camera authorization lifecycle** — how camera permission status transitions.

### Session Phase State Machine

```mermaid
stateDiagram-v2
    [*] --> Splash
    Splash --> Permission : start app / bootstrap()
    Permission --> Calibration : camera permission granted
    Permission --> Permission : permission denied → retry/settings
    Permission --> Permission : not-determined → wait/retry
    Calibration --> Monitoring : calibration completed (5.0s stable)
    Monitoring --> Calibration : recalibrate (user tap)
```

**State transitions:**

| From | To | Trigger | Guard | Action |
|------|-----|---------|-------|--------|
| Splash | Permission | App bootstrap complete | BR1.6 (setPhase only) | Set phase = permission |
| Permission | Calibration | CameraAuthorization == GRANTED | BR1.10 (valid lifecycle) | Set phase = calibration |
| Permission | Permission | CameraAuthorization == DENIED | — | Show retry/settings path |
| Permission | Permission | CameraAuthorization == NOT_DETERMINED | — | Wait and retry |
| Calibration | Monitoring | CalibrationLogic completed (5.0s stable) | BR1.5 (elapsed_seconds ≤ 5.0) | Set phase = monitoring |
| Monitoring | Calibration | User taps recalibrate | BR1.6 (setPhase only) | Set phase = calibration |

**Initial state:** Splash
**Terminal states:** None (continuous monitoring)

### Calibration State Machine

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Accumulating : startCalibration() called
    Accumulating --> Completed : elapsed_seconds >= 5.0 AND stable (median ±5°, dropout ≤ 1.0s)
    Accumulating --> Failed : elapsed_seconds > 5.0 AND NOT stable
    Accumulating --> Cancelled : User taps pause/resume → cancel
    Completed --> [*] : Baseline applied → transition to monitoring
    Failed --> Idle : Retry or abort
    Cancelled --> Idle : Reset calibration state
```

**State transitions:**

| From | To | Trigger | Guard | Action |
|------|-----|---------|-------|--------|
| Idle | Accumulating | startCalibration() | BR1.6 (setPhase only) | Reset elapsed_seconds=0, samples=0 |
| Accumulating | Completed | 5.0s elapsed AND median ±5° stability | BR1.5 | Apply baseline; emit CalibrationResult.Completed |
| Accumulating | Failed | Timeout or instability | BR1.5 | Emit CalibrationResult.Failed(Timeout/Unstable/Dropout) |
| Accumulating | Cancelled | User tap | FR3.4 (pause/resume) | Emit CalibrationResult.Failed(Cancelled) |

**Initial state:** Idle

### Pose Verdict Emission

```mermaid
stateDiagram-v2
    [*] --> NotDetected
    NotDetected --> Good : pose frame present AND angle within threshold AND distance within threshold
    NotDetected --> Slouch : pose frame present AND (angle exceeds threshold OR distance exceeds threshold)
    NotDetected --> NotDetected : no person detected (DetectionPresence == not_detected)
    Good --> Slouch : angle or distance exceeds slouch gate (5.0s continuous)
    Good --> NotDetected : no person detected
    Slouch --> Good : posture improves (angle AND distance within threshold)
    Slouch --> NotDetected : no person detected
```

**Rules applied:**
- BR1.4: If presence detected, keypoints non-empty
- BR1.9: ReferenceVector arrays have exactly 3 elements
- PostureAnalyzer (U2 domain logic) performs near-side selection, shoulder-ear angle, forward-protrusion distance

### Camera Authorization Lifecycle

```mermaid
stateDiagram-v2
    [*] --> NotDetermined
    NotDetermined --> Granted : user grants permission
    NotDetermined --> Denied : user denies permission
    NotDetermined --> NotDetermined : wait/retry (not-determined state)
    Granted --> Denied : user revokes in settings
    Denied --> Granted : user grants in settings
    Denied --> NotDetermined : app restart / permission reset
    Granted --> Granted : no change (camera active)
```

**Rules applied:**
- BR1.10: Valid lifecycle transitions only

## Derived View — Entity-Relationship Diagram (mermaid)

Derived from entities.md (YAML source of truth). One node per entity, one edge per relationship.

```mermaid
erDiagram
    PoseFrame ||--o{ Keypoint : contains
    PostureVerdict }o--|| DisplayedPosture : references
    SessionSnapshot }o--|| SessionPhase : references
    SessionSnapshot }o--|| DisplayedPosture : references
    SessionPhase ||--o{ SessionSnapshot : referenced_by
    DisplayedPosture ||--o{ PostureVerdict : referenced_by
    DisplayedPosture ||--o{ SessionSnapshot : referenced_by
```

**Text fallback:** PoseFrame contains Keypoints (one-to-many). PostureVerdict references DisplayedPosture (many-to-one). SessionSnapshot references SessionPhase and DisplayedPosture (many-to-one each). SessionPhase and DisplayedPosture are leaf entities referenced by others.

## Derived View — Rules Summary

Derived from rules.md (YAML source of truth).

| Rule ID | Statement | Category | Source |
|---------|-----------|----------|--------|
| BR1.1 | Keypoint x,y within [0,100] screen bounds | validation | NFR7 |
| BR1.2 | Keypoint confidence within [0.0, 1.0] | validation | NFR7 |
| BR1.3 | PoseFrame timestamp monotonically increasing | constraint | ADR-001 |
| BR1.4 | Presence detected → keypoints non-empty | constraint | FR4.2 |
| BR1.5 | Calibration elapsed_seconds ≤ 5.0 | constraint | FR3.2 |
| BR1.6 | SessionPhase transitions only via setPhase | constraint | ADR-002 |
| BR1.7 | Only one SessionPhase active at a time | constraint | ADR-002 |
| BR1.8 | SessionSnapshot references one phase + one verdict | constraint | FR4.1 |
| BR1.9 | ReferenceVector arrays have exactly 3 elements | validation | ADR-004 |
| BR1.10 | CameraAuthorization valid lifecycle transitions | authorization | FR2 |
| BR1.11 | MotionUpdateFrequency in [30Hz, 15Hz, 10Hz] | validation | NFR4 |
| BR1.12 | Timestamps non-null, milliseconds since epoch | validation | NFR7 |

## Traceability Mapping

u-types does not implement any FR directly (its story-map row is an infrastructure marker). All 12 entities and 12 rules serve as the shared type contract for U2, U3, U4. No traceability rows map FR IDs to u-types — see traceability.json for the GAP/N/A disposition.

## Notes

- u-types is a library unit: no UI, no frontend-components.md, no executable runtime.
- All types are pure data contracts — no behavior, no Services references (ADR-004 domain purity).
- Gravity and reference-vector data passed by value.
- The 5.0s calibration duration and 5.0s slouch gate are enforced in U3/U4 logic; u-types defines only the types (CalibrationProgress, PostureVerdict, etc.) and validation rules (BR1.5).
