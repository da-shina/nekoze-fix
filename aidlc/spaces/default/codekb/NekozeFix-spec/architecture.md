# Architecture Analysis — NekozeFix

## System Overview

NekozeFix is an iOS posture-correction application whose source was reverse-engineered into Markdown specifications in this repo. The app captures video from the front camera, runs Vision pose estimation on each frame, fuses device gravity from CoreMotion, judges slouch posture in a pure domain layer, and drives UI feedback plus an audio alert. All processing is on-device; there is no network, no backend, and no database.

This repository itself contains only the reverse-engineered specifications (Markdown under `specs/`) and the extraction pipeline assets (under `spec-extraction/`). The original Swift application source lives outside this repo at `/Users/cabos/GitHub/nekoze-fix/NekozeFix` (reference only).

## Architectural Style

**Layered monolith with strict one-way dependency.** The code is organized into 5 layers with dependency flowing only downward:

```
UI (RootView, SplashView, PermissionView, CalibrationView, MonitorView,
    CameraPreviewView, PostureOverlayView)
    ↑
Session (PostureSessionManager, DimPowerPolicy, FrameThrottle,
    MainHopGate, ProlongedAbsenceTracker, SettingsStore)
    ↑
Services (CameraSessionManager, PoseDetector, MotionService,
    DeviceRotationService, AlertPlayer)
    ↑
Domain (PostureAnalyzer, CalibrationLogic, TimedConditionGate)
    ↑
Types (PostureTypes.swift — protocols, value objects, enums)
```

Each layer references only its direct lower layer; no skip-layer references. Domain does not reference Services (gravity is passed by value). This is a single iOS app, not microservices or serverless.

### Mermaid: Layer dependency (top-to-bottom)

```mermaid
flowchart BT
    UI["UI Layer — views (RootView, MonitorView, CalibrationView, ...)"]
    SESS["Session Layer — PostureSessionManager, DimPowerPolicy, SettingsStore, ..."]
    SVC["Services Layer — CameraSessionManager, PoseDetector, MotionService, ..."]
    DOM["Domain Layer — PostureAnalyzer, CalibrationLogic, TimedConditionGate"]
    TYPES["Types Layer — PostureTypes (protocols, value objects, enums)"]
    UI --> SESS
    SESS --> SVC
    SVC --> DOM
    DOM --> TYPES
```

**Text fallback:** Dependency direction is UI → Session → Services → Domain → Types. Each layer calls only the layer directly below it.

## Component Relationships

The orchestrator is `PostureSessionManager` (`@MainActor`), which owns the 5-phase session state machine and coordinates camera, Vision inference, domain analysis, slouch gating, dimming power policy, and audio alert.

### Mermaid: Detection pipeline data flow

```mermaid
flowchart LR
    CAM["CameraSessionManager<br/>AVCaptureSession<br/>sample buffer"]
    Q["detection queue<br/>(Vision inference)"]
    POSE["PoseDetector<br/>VNDetectHumanBodyPoseRequest<br/>+ face fallback"]
    GATE["LockedMainHopGate<br/>MainActor hand-off gate"]
    ANALYZE["PostureAnalyzer<br/>near-side + angle + distance"]
    CAL["CalibrationLogic<br/>5.0s stable accumulation"]
    SL[["slouchGate (TimedConditionGate)<br/>5.0s continuous slouch"]]
    ALERT["AlertPlayer<br/>repeating .caf sound"]
    DIM["DimPowerPolicy<br/>normal/dimmed/dimmedAbsent"]
    MOT["MotionService<br/>gravity 30/15/10 Hz"]
    UI["UI Layer — MonitorView / PostureOverlayView"]

    CAM --> Q
    Q --> POSE
    POSE --> GATE
    GATE --> ANALYZE
    ANALYZE --> SL
    CAL --> ANALYZE
    SL -->|fired| ALERT
    SL -->|cleared| ALERT
    MOT --> ANALYZE
    DIM --> Q
    ANALYZE --> UI
```

**Text fallback:** Camera sample buffer → detection queue → PoseDetector (Vision body pose, optional face fallback) → LockedMainHopGate → PostureAnalyzer → slouch gate → AlertPlayer. CalibrationLogic and MotionService feed into analysis. DimPowerPolicy throttles inference frequency. Results render in the UI layer.

## Key Design Decisions

| Decision | Rationale | Source |
|----------|-----------|--------|
| One-way layered dependency (Types → Domain → Services → Session → UI) | Keeps domain pure and testable; Domain never touches Services (gravity passed by value) | overview.md §4.1 |
| `@MainActor` session manager with `NSLock` protected MainHopGate | Serializes all state updates on the main thread; prevents deadlock / duplicate hand-off slots | behavior.md flow 1 |
| Reference vector resolved in 3 fixed stages: gravity → shoulderLine → imageVertical | Deterministic posture baseline under varying device orientation | domain.md ARCH-12 |
| Slouch = angle OR forward-protrusion distance (not AND) | Either indicator is sufficient to flag slouching | domain.md REQ-08 |
| Locked ear-shoulder distance pair (no opposite-side substitution) | Avoids cross-contamination between left/right baseline differences (~8%) | domain.md REQ-09 |
| 5.0s continuous slouch for alert fire; immediate stop on improvement | Prevents transient false alarms; responsive recovery | behavior.md flow 3 |
| Dim screen to 0.0 and reduce inference/gravity frequency after 60s absence | Power saving during extended user absence | behavior.md flow 4 |

## Improvement Opportunities

- **No test suite exists** in this spec repo (and none was found in the analyzed source inventory). Dynamic validation of timing gates (5.0s slouch, 5.0s calibration, 60s absence) is marked `UNKNOWN[undecidable]`/`UNKNOWN[deferred]`.
- **No build system, lint, or CI** in this repo — it is a Markdown specs repository; the original iOS app would use Xcode/SwiftPM but those files are excluded from scope.
- **Quantitative SLA targets are undefined** (response time, availability, throughput) — marked `UNKNOWN[deferred]`.
- **Edge cases around KVO delivery thread for DeviceRotationService, actual alert playback timing, and brightness behavior** are undecidable from static reading alone.
