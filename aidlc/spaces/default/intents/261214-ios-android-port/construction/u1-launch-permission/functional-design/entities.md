# Functional Design — Entity Model (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment. Walking-skeleton slice: end-to-end launch → splash → permission → posture judgment.
- [contract-summary] C-01 — U1 owns type definitions contract; U2 consumes all types from U1.
- [functional-design] u1-launch-permission defines UI workflows and session state transitions for launch, permission, and calibration navigation. Entities are shared type contract from U1 (SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot) plus unit-local workflow entities.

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
    relationships:
      - entity: SessionSnapshot
        cardinality: one_to_many
        direction: referenced_by
        owned_by: SessionPhase

  - name: CameraAuthorization
    description: Camera permission status (granted / denied / not_determined) with lifecycle transitions.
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

  - name: PostureVerdict
    description: The judged posture outcome (good / slouch / not_detected) for a frame.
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
        references: []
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

  - name: PermissionFlow
    description: The camera permission request lifecycle state for this unit (requested → granted/denied/not_determined → retry/settings/wait).
    attributes:
      - name: state
        logical_type: enum
        required: true
        unique: true
        references: []
        allowed_values: [requested, granted, denied, not_determined, retry, settings, waiting]
        default: requested
        min: null
        max: null
        constraints: []
      - name: retry_count
        logical_type: int
        required: true
        unique: false
        references: []
        allowed_values: []
        default: 0
        min: 0
        max: null
        constraints: [non_negative]
      - name: last_requested_at
        logical_type: long
        required: false
        unique: false
        references: []
        allowed_values: []
        default: null
        min: 0
        max: null
        constraints: [monotonically_increasing]
    entity_constraints: []
    relationships: []

  - name: ViewTransition
    description: A phase-based view switch between SplashView, PermissionView, CalibrationView, and MonitorView.
    attributes:
      - name: from_phase
        logical_type: enum
        required: true
        unique: false
        references: [SessionPhase]
        allowed_values: [splash, permission, calibration, monitoring]
        default: null
        min: null
        max: null
        constraints: []
      - name: to_phase
        logical_type: enum
        required: true
        unique: false
        references: [SessionPhase]
        allowed_values: [splash, permission, calibration, monitoring]
        default: null
        min: null
        max: null
        constraints: []
      - name: triggered_by
        logical_type: enum
        required: true
        unique: false
        references: []
        allowed_values: [app_launch, calibration_complete, permission_granted, permission_denied, user_tap]
        default: app_launch
        min: null
        max: null
        constraints: []
    entity_constraints: [from_phase_not_equal_to_phase]
    relationships: []
```

## Entity Summary (human-readable)

| Entity | Description | Key Attributes | Constraints |
|---|---|---|---|
| SessionPhase | Current phase of the 4-phase session state machine | phase (enum) | One active phase at a time; exactly 4 phases |
| CameraAuthorization | Camera permission lifecycle status | status (enum) | [granted, denied, not_determined] |
| PostureVerdict | Judged posture outcome per frame | id, verdict, timestamp | Verdict in [good, slouch, not_detected] |
| SessionSnapshot | Session snapshot for overlay/monitoring | id, phase, verdict, timestamp | References one SessionPhase and one DisplayedPosture |
| PermissionFlow | Camera permission request lifecycle state | state, retry_count, last_requested_at | state in [requested, granted, denied, not_determined, retry, settings, waiting] |
| ViewTransition | Phase-based view switch | from_phase, to_phase, triggered_by | from_phase differs from to_phase |

## Notes

- All type definitions (SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot) are owned by U1 (u-types) and consumed by this unit per contract C-01.
- PermissionFlow and ViewTransition are unit-local workflow entities owned by u1-launch-permission.
- Entities are pure data contracts — no behavior, no Services references (ADR-004 domain purity).
