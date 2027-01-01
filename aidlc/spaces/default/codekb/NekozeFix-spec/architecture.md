# Architecture Analysis — NekozeFix

## System Overview

NekozeFix is an iOS posture-correction application whose source was reverse-engineered into Markdown specifications in this repo. The app captures video from the front camera, runs Vision pose estimation on each frame, fuses device gravity from CoreMotion, judges slouch posture in a pure domain layer, and drives UI feedback plus an audio alert. All processing is on-device; there is no network, no backend, and no database.

This repository contains the iOS/iPadOS application source under `NekozeFix/` (23 Swift files), the XCTest suite under `NekozeFixTests/` (34 test files plus 1 test double), and the Xcode project `NekozeFix.xcodeproj` (scheme `NekozeFix`). Build and test commands are documented in `README.md:28-40`. Supporting docs live under `.kiro/` (steering, specs), `docs/adr/` (26 ADRs), and `CONTEXT.md`; the AI-DLC knowledge base is under `aidlc/`.

## Architectural Style

**Layered monolith with mostly one-way dependency.** The code is organized into 5 layers with dependency flowing primarily downward. Domain references Types (value objects/enums), and Types' SessionSnapshot holds Domain's TimedConditionGate for generation, so there is a minor type-level circular reference at the Types/Domain boundary:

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

Dependencies flow one-way downward, but a layer may reference any lower layer, not only the adjacent one. Session directly references Services, Domain, and Types (`PostureSessionManager`); UI references Session, Domain (`CalibrationView` reads `CalibrationLogic.requiredStableDuration`), and Types; Services references Types. Domain does not reference Services (gravity is passed by value). This is a single iOS app, not microservices or serverless.

### Mermaid: Layer dependency (top-to-bottom)

```mermaid
flowchart BT
    UI["UI Layer — views (RootView, MonitorView, CalibrationView, ...)"]
    SESS["Session Layer — PostureSessionManager, DimPowerPolicy, SettingsStore, ..."]
    SVC["Services Layer — CameraSessionManager, PoseDetector, MotionService, ..."]
    DOM["Domain Layer — PostureAnalyzer, CalibrationLogic, TimedConditionGate"]
    TYPES["Types Layer — PostureTypes (protocols, value objects, enums)"]
    UI --> SESS
    UI --> DOM
    UI --> TYPES
    SESS --> SVC
    SESS --> DOM
    SESS --> TYPES
    SVC --> TYPES
    DOM --> TYPES
```

**Text fallback:** Dependency direction is UI → Session → Services → Domain → Types. Dependencies flow one-way downward, but a layer may reference any lower layer (for example Session references Services, Domain, and Types).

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
| One-way layered dependency (Types → Domain → Services → Session → UI) | Keeps domain pure and testable; Domain never touches Services (gravity passed by value) | `aidlc/spaces/default/codekb/NekozeFix-spec/business-overview.md` §System Identity |
| `@MainActor` session manager with `NSLock` protected MainHopGate | Serializes all state updates on the main thread; prevents deadlock / duplicate hand-off slots | behavior.md flow 1 |
| Reference vector resolved in 3 fixed stages: gravity → shoulderLine → imageVertical | Deterministic posture baseline under varying device orientation | domain.md ARCH-12 |
| Slouch = angle OR forward-protrusion distance (not AND) | Either indicator is sufficient to flag slouching | domain.md REQ-08 |
| Locked ear-shoulder distance pair (no opposite-side substitution) | Avoids cross-contamination between left/right baseline differences (~8%) | domain.md REQ-09 |
| 5.0s continuous slouch for alert fire; immediate stop on improvement | Prevents transient false alarms; responsive recovery | behavior.md flow 3 |
| User-initiated dim to 0.0 brightness drops inference/gravity to 10fps/15Hz; 60s confirmed absence while dimmed advances to `dimmedAbsent` (10fps/10Hz) | Power saving during dimmed/extended absence | `DimPowerPolicy.swift:38-83`, `PostureSessionManager.swift:457-465, 495-509` |

## Improvement Opportunities

- **Tests exist but were not executed during extraction**: `NekozeFixTests/` contains 34 XCTest files (including `TimedConditionGateTests` and `CalibrationLogicTests`) plus 1 test double. Dynamic validation of timing gates (5.0s slouch, 5.0s calibration, 60s absence) was not run as part of the static analysis, so runtime results remain `UNKNOWN[undecidable]`/`UNKNOWN[deferred]`.
- **Build is via Xcode**: `NekozeFix.xcodeproj` (scheme `NekozeFix`) with build/test commands in `README.md:28-40`; no lint or CI configuration is present in the repository.
- **Quantitative SLA targets are undefined** (response time, availability, throughput) — marked `UNKNOWN[deferred]`.
- **Edge cases around KVO delivery thread for DeviceRotationService, actual alert playback timing, and brightness behavior** are undecidable from static reading alone.
