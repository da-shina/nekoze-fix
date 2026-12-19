# Architecture Decision Records — Domain Design (NekozeFix Android Port, MVP)

## ADR-001: 5-layer one-way dependency structure (Types → Domain → Services → Session → UI)

**Context**
The iOS NekozeFix app uses a strict 5-layer one-way dependency: UI → Session → Services → Domain → Types. Each layer references only its direct lower layer; Domain does not reference Services (gravity passed by value). The Android port must preserve this structure to keep the domain pure and testable, matching the iOS reference architecture.

**Decision**
Keep the 5-layer one-way dependency structure for the Android port, mapped to Kotlin packages:
- Types → Domain → Services → Session → UI (dependency flows downward only)

**Consequences**
- Positive: Domain remains pure and independently testable; no Services references in domain logic; gravity/vector data passed by value.
- Negative: Session layer (PostureSessionManager) becomes a central coordination point with many dependencies — a coupling concentration, but it is the natural integration point for the 5-phase state machine.
- Change rate: Types layer changes slowest; UI layer changes most frequently — matching the dependency direction.

**Alternatives Rejected**
- Flattening to fewer layers (e.g., Types + Domain + UI only): would lose the separation between camera/pose services and session orchestration, reducing testability of timing-critical logic (calibration 5.0s, slouch gate 5.0s).

## ADR-002: Single Session component owns phase state and coordinates all layers

**Context**
iOS uses PostureSessionManager (@MainActor) as the central coordinator owning the 5-phase session state machine. It touches Services, Domain, Types, and UI — the largest coupling concentration but the natural integration point.

**Decision**
Keep one Session component (PostureSessionManager equivalent) owning phase state and coordinating all layers:
- Sole phase write path (setPhase)
- Coordinates camera, pose detection, domain analysis, slouch gating, alert playback, dimming power policy, and UI updates
- Handles background/foreground resume with monitoring flag

**Consequences**
- Positive: Clear single owner of session state; easy to trace phase transitions; matches iOS behavior exactly.
- Negative: Coupling concentration — many components depend on it and it depends on many. Mitigated by keeping domain pure and using one-way dependency.
- Session state mutations are funneled through MainHopGate for main-thread serialization.

**Alternatives Rejected**
- Splitting session responsibilities across multiple components (phase manager, camera coordinator, alert coordinator): would fragment session state, make phase transitions harder to trace, and deviate from the iOS reference behavior the team wants to preserve.

## ADR-003: Single Types component owns all value objects/enums/protocols

**Context**
iOS PostureTypes (39 types: SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, etc.) is the universal contract owned solely by the Types layer, depended on by every other layer, and depending on nothing.

**Decision**
Keep one Types component owning all value objects, enums, and protocols; no other layer owns types. All entities (13 total) are owned by PostureTypes.

**Consequences**
- Positive: Single source of truth for the domain language; zero circular dependency risk; every layer can import types without coordinating ownership.
- Negative: Types component is a universal dependency — changes to any type ripple to all layers. Mitigated by keeping types as stable value objects/enums with few changes expected.
- No component owns entity subtypes — ownership stays with PostureTypes per Q3 decision.

**Alternatives Rejected**
- Distributing type ownership to the component that primarily uses each type: would create cross-component type references and potential circular dependencies; contradicts the "leaf layer with no dependencies" property that makes Types a stable contract.

## ADR-004: Domain layer remains pure (no Services references; gravity passed by value)

**Context**
project.md Mandated: "ドメイン層を純粋に保ち、Services への参照を行わない（重力は値渡しとする）". The iOS domain layer (PostureAnalyzer, CalibrationLogic, TimedConditionGate) depends only on PostureTypes; gravity and reference-vector data are passed by value from MotionService/DeviceRotationService.

**Decision**
Enforce domain purity for the Android port:
- PostureAnalyzer, CalibrationLogic, TimedConditionGate depend only on PostureTypes
- No references to Services components (CameraSessionManager, PoseDetector, MotionService, etc.)
- Gravity, reference vectors, and sensor data passed by value into domain logic

**Consequences**
- Positive: Domain logic is independently unit-testable without mocking Services; pure functions for angle/distance/gate computation; matches project mandate.
- Negative: Session layer must marshal data between Services and Domain (gravity/vector passing), adding a thin orchestration layer — acceptable and intentional.

**Alternatives Rejected**
- Letting Domain call Services directly for gravity: would violate the project mandate, make domain unit-testing require Service mocks, and break the one-way dependency direction.

## ADR-005: Calibration 5.0s and slouch gate 5.0s thresholds unchanged from iOS

**Context**
Requirements analysis confirmed keeping 5.0s calibration (median ±5° stability, 1.0s dropout tolerance) and 5.0s continuous slouch for alert fire, same as iOS (requirements.md Q4). These are timing-critical domain rules validated on iOS.

**Decision**
Keep calibration threshold at 5.0s stable accumulation and slouch gate at 5.0s continuous slouch, unchanged from iOS. Implemented via CalibrationLogic and TimedConditionGate (requiredDuration continuous-condition gate).

**Consequences**
- Positive: Proven thresholds from the iOS app; consistent user experience for existing iOS users migrating to Android; testable with measurable thresholds.
- Negative: None identified — thresholds are already validated on iOS.
- Alert fires after 5.0s continuous slouch; stops immediately on improvement (FR5.2).

**Alternatives Rejected**
- Adjusting thresholds: no basis for change; would invalidate iOS-validated behavior and require new user testing.

## ADR-006: CameraX + ML Kit for camera and pose detection

**Context**
Q2 selected CameraX for camera capture; Q3 selected ML Kit Pose Detection via CameraX MLKit integration. iOS used AVFoundation + Vision framework.

**Decision**
Use CameraX for camera lifecycle and sample-buffer delivery, with ML Kit Pose Detection via CameraX MLKit integration (two-pass body pose + face fallback).

**Consequences**
- Positive: CameraX is the modern, recommended, lifecycle-aware Android camera API; ML Kit provides on-device pose detection matching the on-device-only mandate (NFR1); no network calls.
- Negative: ML Kit adds a dependency, but it is the standard on-device ML SDK for Android and aligns with NFR4.

**Alternatives Rejected**
- Camera2 (lower-level): more control but significantly more boilerplate and lifecycle management; not justified for MVP.
- Cloud-based pose detection: violates NFR1 (on-device only, no network).

## ADR-007: MediaPlayer looping alert sound via raw resource

**Context**
Q5 selected MediaPlayer with a raw resource (MP3/WAV/OGG), looping playback. iOS used AVAudioSession .playback(.duckOthers) with a .caf file.

**Decision**
Use MediaPlayer looping playback of a raw resource (MP3/WAV/OGG) for the alert sound. Starts on slouch gate fire, stops immediately on posture improvement, loops continuously while active.

**Consequences**
- Positive: MediaPlayer is the standard Android audio playback API; raw resources are easy to bundle; looping matches iOS repeating .caf behavior.
- Negative: None identified for MVP. Audio focus/ducking behavior to be configured at runtime (no hardcoded secrets or credentials).

**Alternatives Rejected**
- AudioManager sound pool: designed for short sound effects, not continuous looping alert playback; less suitable for a repeating alert.

## ADR-008: DimPowerPolicy and SettingsStore excluded from MVP component catalogue

**Context**
requirements.md marks "Dim-power mode" and "Settings persistence" as Out of Scope for MVP Version 1.0. However, the initial Domain Design component catalogue included DimPowerPolicy and SettingsStore as Session-layer components with PostureSessionManager depending on them — a contradiction between requirements scope and the component catalogue (review finding R-07).

**Decision**
Exclude DimPowerPolicy and SettingsStore from the MVP component catalogue. PostureSessionManager no longer declares depends_on on them. They are documented as deferred to post-MVP. If added post-MVP, they would be reintroduced as Session-layer components owned by PostureTypes' power-stage/settings types.

**Consequences**
- Positive: The component catalogue is consistent with requirements.md Out of Scope. No contradiction between scope and design.
- Negative: Dim power and settings persistence are deferred to post-MVP; users cannot adjust thresholds or persist settings in MVP 1.0 (already accepted per requirements.md Out of Scope).
- PostureSessionManager coordinates only the MVP scope: camera, pose, domain analysis, slouch gating, alert playback, and UI — all within in-scope components.

**Alternatives Rejected**
- Keeping DimPowerPolicy and SettingsStore in the MVP catalogue: would contradict requirements.md Out of Scope and create an implementation obligation for deferred features.
- Updating requirements.md to remove them from Out of Scope: would expand MVP scope beyond the agreed MVP Version 1.0.

## ADR-009: Intra-Session coordination via shared session state, not Session-layer component dependencies

**Context**
Review finding R-06 identified that PostureSessionManager declared depends_on on five Session-layer components (DimPowerPolicy, FrameThrottle, MainHopGate, ProlongedAbsenceTracker, SettingsStore), violating the one-way layer dependency direction where each layer calls only the layer directly below it (Session calling Session is a layer-violation).

**Decision**
PostureSessionManager depends only on lower layers (Services, Domain, Types) plus PostureTypes. Intra-Session coordination with FrameThrottle, MainHopGate, and ProlongedAbsenceTracker is expressed through shared session state and MainHopGate serialization, not through Session-layer component depends_on edges. Those three components declare depends_on on PostureTypes only, with empty dependents lists; PostureSessionManager no longer lists them in dependents.

**Consequences**
- Positive: One-way dependency direction UI → Session → Services → Domain → Types is strictly respected; no Session-layer component depends on another Session-layer component.
- Negative: Intra-Session coordination is implicit through shared state rather than explicit component edges; must be documented and tested via PostureSessionManager's phase transitions.
- FrameThrottle, MainHopGate, ProlongedAbsenceTracker remain as separate components (distinct concerns: inference throttling, main-thread gating, absence tracking) but are coordinated by PostureSessionManager via shared state.

**Alternatives Rejected**
- Allowing Session-layer components to depend on each other: would violate the one-way layer dependency direction and make the architecture harder to trace and test.
- Merging FrameThrottle/MainHopGate/ProlongedAbsenceTracker into PostureSessionManager: would concentrate all Session logic in one component, reducing cohesion and testability of individual timing/gate concerns.
