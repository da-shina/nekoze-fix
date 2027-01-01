# Functional Design — Behavioural Specification (Unit: u3-monitoring)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U4 — u3-monitoring (ui): Monitoring & alert flow — monitoring screen (MonitorView), pose detection (PoseDetector), gravity (MotionService), rotation (DeviceRotationService), alert playback (AlertPlayer), inference throttle (FrameThrottle), main-thread gate (MainHopGate), absence tracking (ProlongedAbsenceTracker). Depends on U1, U2, U3.
- [contract-summary] C-05 — U2 → U4: PostureEvent (VerdictReceived, SlouchDetected, SlouchCleared), SessionController (onPostureEvent, startAlertLoop, stopAlertLoop). C-06 — U3 → U4: CalibrationBaseline (referenceVector, medianAngle, sampleCount), BaselineProvider.
- [stories] This unit implements FR4, FR4.1, FR4.2, FR5, FR5.1, FR5.2, FR5.3 per unit-of-work-story-map.md.

## Session Phase State Machine (Monitoring phase)

The session follows a 4-phase state machine: Splash → Permission → Calibration → Monitoring. Monitoring is entered from Calibration when calibration completes, and from background/foreground resume when calibration is complete and monitoring flag is true.

```
mermaid
stateDiagram-v2
    Calibration --> Monitoring : calibration complete (BR3.3)
    Monitoring --> Calibration : session reset / recalibrate (BR6.2)
    Monitoring --> Monitoring : posture verdict update (BR4.2)
    Monitoring --> Monitoring : slouch detected / cleared (BR5.1, BR5.2)
```

## Use Case: Posture Monitoring (FR4, FR4.1, FR4.2)

1. Session phase transitions to Monitoring (from Calibration completion or foreground resume). `MonitorView` renders posture indicator.
2. `PoseDetector` (via ML Kit / CameraX MLKit integration) produces `PoseFrame` from camera frames.
3. `MotionService` provides gravity readings (background serial queue, 30/15/10 Hz).
4. `DeviceRotationService` provides device rotation state for preview orientation.
5. Posture is judged using near-side selection with hysteresis and reference vector resolution (gravity → shoulderLine → imageVertical).
6. `MonitorView` displays posture verdict: good / slouch / person not detected (FR4.1).
7. `FrameThrottle` throttles inference: 15fps normal / 10fps dimmed.
8. `MainHopGate` serializes main-thread hand-off (3-condition gate, lock-protected).
9. `ProlongedAbsenceTracker` tracks long absence (60s) with face-fallback throttle (5s).

## Use Case: Slouch Detection Alert (FR5, FR5.1, FR5.2, FR5.3)

1. `TimedConditionGate` (shared with U3) tracks continuous slouch duration (requiredDuration 5.0s).
2. When continuous slouch for 5.0s is met, gate fires once → `SlouchDetected` event via C-05 to `AlertPlayer`.
3. `AlertPlayer` starts repeating alert sound via MediaPlayer with raw resource (MP3/WAV/OGG), loops continuously while active (FR5.3).
4. When posture improves (verdict becomes good / not-detected), `SlouchCleared` event → `AlertPlayer` stops alert immediately (FR5.2).
5. Gate resets when slouch condition becomes false (elapsedDuration → 0, fired → false).

## Error Handling and Edge Cases

- Camera unavailable: `SessionError.CameraUnavailable` via C-05 `SessionController.onPostureEvent`.
- Session not initialized: `SessionError.SessionNotInitialized`.
- Person not detected: posture verdict `NOT_DETECTED`; alert does not fire.
- Calibration incomplete: monitoring phase not entered; alert remains inactive.

## Cross-Unit Contracts

- **C-05 (U2 → U4)**: U2's `PostureSessionManager` receives posture verdicts from `PostureAnalyzer` (U2 domain) and commands U4's `AlertPlayer` via `SessionController` (startAlertLoop / stopAlertLoop).
- **C-06 (U3 → U4)**: U3 applies calibration baseline; `CalibrationBaseline` (referenceVector, medianAngle, sampleCount) passed from U3 to U4 via U2's `PostureSessionManager` through `BaselineProvider`.
- All contracts are in-process synchronous Kotlin interfaces (Q1: A); sealed result types returned synchronously (Q3: A).

## Notes

- Types (CalibrationProgress, SessionSnapshot, DisplayedPosture, ReferenceVector) are consumed from U1 per contract C-02/C-03.
- MonitorView, AlertPlayer integration are unit-local UI entities owned by u3-monitoring.
- PostureDetector, MotionService, DeviceRotationService, AlertPlayer, FrameThrottle, MainHopGate, ProlongedAbsenceTracker are Services-layer components (U4) providing values to domain/UI.
- Domain layer remains pure (no Services references; gravity/reference-vector passed by value per ADR-004).
- All processing is on-device (NFR1); no network, server, or database.
