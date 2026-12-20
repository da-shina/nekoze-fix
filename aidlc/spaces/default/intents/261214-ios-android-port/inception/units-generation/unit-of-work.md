# Units Generation — NekozeFix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [component-inventory] 21 Android components across 5 layers (DimPowerPolicy and SettingsStore excluded from MVP per ADR-008).
- [decisions] ADR-001 (5-layer one-way dependency), ADR-002 (single Session component), ADR-003 (single Types component), ADR-004 (domain purity), ADR-008/009 (MVP exclusions, intra-Session coordination via shared state).
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.
- [team-practices] Construction Checkpoints enabled, Construction Execution serial unit-major. Walking Skeleton: Android 移植における最小の統合済みスライス（Types → Domain → Services → Session → UI が一貫して動作する一端）。

## Q&A Summary

- Q1: B — By feature — one Unit per end-to-end feature flow (launch, permission, calibration, monitoring).
- Q2: A — Coarse-grained — 3–5 Units, each owning a significant slice of the system.
- Q3: A — Yes — Units with no dependency edge may be built in parallel in separate project copies.
- Q4: A — Single monolithic deploy — all Units ship together as one Android app.
- Q5: A — Types + Domain + CameraSessionManager + PostureSessionManager + RootView/SplashView — minimal end-to-end walking-skeleton slice.

## Unit Definitions

| Unit ID | Directory | Kind | Description | Complexity |
|---------|-----------|------|-------------|------------|
| U1 | u-types | library | Types layer — universal type contract (13 entities owned solely by PostureTypes). No dependencies; every other Unit depends on it. Walking-skeleton foundation. | S |
| U2 | u1-launch-permission | ui | Launch & permission flow — app entry (NekozeFixApp), root view switching (RootView), splash screen (SplashView), camera permission (PermissionView), camera lifecycle (CameraSessionManager), session coordination (PostureSessionManager), plus **Domain** posture judgment (PostureAnalyzer) so the first Unit delivers the affirmed walking skeleton end to end. | M |
| U3 | u2-calibration | ui | Calibration flow — calibration screen (CalibrationView), 5.0s stable accumulation (CalibrationLogic), timed condition gate (TimedConditionGate). Depends on U1 and U2. | M |
| U4 | u3-monitoring | ui | Monitoring & alert flow — monitoring screen (MonitorView), pose detection (PoseDetector), gravity (MotionService), rotation (DeviceRotationService), alert playback (AlertPlayer), inference throttle (FrameThrottle), main-thread gate (MainHopGate), absence tracking (ProlongedAbsenceTracker). Depends on U1, U2, U3. | L |

## Unit Responsibilities

**U1 — u-types (library)**
- Owns all 13 type definitions (SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency).
- Zero dependencies; leaf layer.
- Every other Unit imports types from U1.
- Walking-skeleton foundation: provides the shared type contract all Units consume.

**U2 — u1-launch-permission (ui)**
- App entry point (NekozeFixApp) owning PostureSessionManager and injecting into RootView.
- Phase-based view switching: Splash → Permission → Calibration → Monitoring.
- Camera permission request lifecycle: granted → calibration; denied → retry/settings; not-determined → wait/retry.
- Session state machine (5 phases) via PostureSessionManager.
- CameraX lifecycle and sample-buffer delivery via CameraSessionManager.
- **Domain** posture judgment via PostureAnalyzer (near-side selection, shoulder-ear angle, forward-protrusion distance) — included so the first Unit delivers the affirmed walking skeleton end to end.
- Walking-skeleton slice: end-to-end launch → splash → permission → posture judgment with session coordination.

**U3 — u2-calibration (ui)**
- Calibration screen with camera preview, overlay, 5.0s timer, tap pause/resume.
- 5.0s stable posture accumulation with median ±5° stability and 1.0s dropout tolerance via CalibrationLogic.
- Baseline posture application and transition to monitoring phase.
- Timed condition gate (requiredDuration continuous-condition gate) via TimedConditionGate.

**U4 — u3-monitoring (ui)**
- Monitoring screen with posture indicator (good/slouch/person not detected), threshold sliders, control buttons, dim overlay.
- ML Kit Pose Detection via CameraX MLKit integration (PoseDetector).
- Gravity sensor readings via background serial queue (MotionService).
- Device rotation tracking (DeviceRotationService).
- Repeating alert sound via MediaPlayer raw resource (AlertPlayer).
- Inference throttling 15/10 fps (FrameThrottle).
- Main-thread hand-off gate (MainHopGate).
- Long-absence tracking 60s with face-fallback throttle 5s (ProlongedAbsenceTracker).

## Dependency Summary (matches unit-of-work-dependency.md edge block)

- U1 (u-types): depends_on [] — leaf layer, no dependencies.
- U2 (u1-launch-permission): depends_on [u-types] — imports all type definitions from U1.
- U3 (u2-calibration): depends_on [u-types, u1-launch-permission] — imports types from U1; hands calibration completion to PostureSessionManager in U2.
- U4 (u3-monitoring): depends_on [u-types, u1-launch-permission, u2-calibration] — imports types from U1; receives posture verdicts via PostureSessionManager in U2; starts monitoring after calibration baseline from U3.

## Deployment Model

Single monolithic deploy — all Units ship together as one Android app (Q4: A). No independent deployable units; the packaging concern is handled within the app module.

## Implementation Notes and Constraints

- Domain purity: PostureAnalyzer (U2), CalibrationLogic (U3), and TimedConditionGate (U3) depend only on U1 types; no Services references.
- Gravity and reference-vector data passed by value from U4's MotionService/DeviceRotationService to domain logic in U2/U3.
- Intra-Session coordination (FrameThrottle, MainHopGate, ProlongedAbsenceTracker in U4) via shared session state and MainHopGate serialization, not Session-layer component dependencies.
- DimPowerPolicy and SettingsStore excluded from MVP (ADR-008).
- All processing on-device; no network, server, or database (NFR1).
- Kotlin idiom, ktlint/detekt, camelCase (NFR7).
- JUnit 5 unit tests only; no UI tests for MVP (NFR6).
- minSdk 26 / targetSdk 34 (NFR2).

## Walking Skeleton

U2 (u1-launch-permission) is the walking-skeleton slice, as affirmed in Q5: Types (U1) → Domain (PostureAnalyzer, now in U2) → Services (CameraSessionManager) → Session (PostureSessionManager) → UI (RootView/SplashView) all work end to end for launch → splash → permission → posture judgment. Calibration (U3) and monitoring (U4) build on this skeleton in subsequent Units.
