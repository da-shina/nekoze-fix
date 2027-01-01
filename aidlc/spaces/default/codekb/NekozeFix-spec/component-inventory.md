# Component Inventory — NekozeFix

## Component List

This inventory lists the components of the NekozeFix iOS/iPadOS app (23 Swift source files organized into 5 layers). The source files live in `NekozeFix/` in this repository; file paths in the Component List are relative to `NekozeFix/`.

## NekozeFixApp

| Component | File | Layer | Responsibility | Depends On | Used By |
|-----------|------|-------|----------------|------------|---------|
| NekozeFixApp | NekozeFixApp.swift | App/Entry | `@main` entry point; owns `SettingsStore` + `PostureSessionManager` as `@StateObject`; injects into `RootView` | SwiftUI, SettingsStore, PostureSessionManager | RootView |

## Types

| Component | File | Layer | Responsibility | Depends On | Used By |
|-----------|------|-------|----------------|------------|---------|
| PostureTypes | Types/PostureTypes.swift | Types | 39 types: protocols, value objects, enums (SessionPhase, CalibrationProgress, SessionSnapshot, Keypoint, PoseFrame, CameraPosition, CameraAuthorization, DetectionPresence, PostureVerdict, DisplayedPosture, MotionUpdateFrequency, ReferenceVector, etc.) | Types: none (leaf); Domain: SessionSnapshot holds TimedConditionGate (minor type-level circular reference) | All layers (UI, Session, Services, Domain) |

## Domain

| Component | File | Layer | Responsibility | Depends On | Used By |
|-----------|------|-------|----------------|------------|---------|
| PostureAnalyzer | Domain/PostureAnalyzer.swift | Domain | Near-side selection + angle judgment + forward-protrusion distance judgment | Types | PostureSessionManager |
| CalibrationLogic | Domain/CalibrationLogic.swift | Domain | 5.0s stable accumulation; median±5° stability; 1.0s dropout tolerance | Types | PostureSessionManager |
| TimedConditionGate | Domain/TimedConditionGate.swift | Domain | `requiredDuration` continuous-condition gate; fires once, resets on false | Types | PostureSessionManager, SessionSnapshot |

## Services

| Component | File | Layer | Responsibility | Depends On | Used By |
|-----------|------|-------|----------------|------------|---------|
| CameraSessionManager | Services/CameraSessionManager.swift | Services | `AVCaptureSession` lifecycle; camera permission; sample buffer delegate; two queues; iPad HD1280x720 / VGA640x480 preset selection | AVFoundation, UIKit, Types | PostureSessionManager |
| PoseDetector | Services/PoseDetector.swift | Services | Vision body pose + face fallback 2-pass detection | Vision, QuartzCore, Types | PostureSessionManager |
| MotionService | Services/MotionService.swift | Services | `@MainActor` gravity via background serial queue; hold rule (0.5s); 30/15/10 Hz | CoreMotion, Types | PostureSessionManager |
| DeviceRotationService | Services/DeviceRotationService.swift | Services | `RotationCoordinator` + KVO preview/capture angles `@Published` on main | AVFoundation, Combine, Types | PostureSessionManager |
| AlertPlayer | Services/AlertPlayer.swift | Services | `AVAudioSession .playback(.duckOthers)`; `.caf` preload; loop start/stop | AVFoundation, Types | PostureSessionManager |

## Session

| Component | File | Layer | Responsibility | Depends On | Used By |
|-----------|------|-------|----------------|------------|---------|
| PostureSessionManager | Session/PostureSessionManager.swift | Session | `@MainActor` session state machine (5 phases); `setPhase` sole write path; coordinates camera/Vision/domain/alert/dim | Services, Domain, Types | UI layer |
| DimPowerPolicy | Session/DimPowerPolicy.swift | Session | Power stage transitions (normal/dimmed/dimmedAbsent); 60s absence threshold | Types | PostureSessionManager |
| FrameThrottle | Session/FrameThrottle.swift | Session | Vision inference throttling (15fps normal, 10fps dimmed) | Types | PostureSessionManager |
| MainHopGate | Session/MainHopGate.swift | Session | Pre-MainActor 3-condition gate; `LockedMainHopGate` with `NSLock` | Types | PostureSessionManager |
| ProlongedAbsenceTracker | Session/ProlongedAbsenceTracker.swift | Session | Long-absence tracking (60s); face fallback throttle 5s | Types | PostureSessionManager |
| SettingsStore | Session/SettingsStore.swift | Session | UserDefaults persistence of 4 settings; legacy-key migration | Types, Foundation | PostureSessionManager, UI |

## UI

| Component | File | Layer | Responsibility | Depends On | Used By |
|-----------|------|-------|----------------|------------|---------|
| RootView | UI/RootView.swift | UI | Phase-based view switching (Splash/Permission/Calibration/Monitor); scenePhase background/foreground handling | PostureSessionManager, SettingsStore | (app root) |
| SplashView | UI/SplashView.swift | UI | Idle-phase screen; "Start calibration" button; compact-height illustration sizing | PostureSessionManager | RootView |
| PermissionView | UI/PermissionView.swift | UI | Camera permission request/denied content; settings-app transition; retry button; calls `bootstrap()` | PostureSessionManager | RootView |
| CalibrationView | UI/CalibrationView.swift | UI | Camera preview + overlay + timer (tap pause/resume) + camera picker; `onAppear` → `startCalibration()` | PostureSessionManager, SettingsStore | RootView |
| MonitorView | UI/MonitorView.swift | UI | Monitoring display, posture indicator, threshold sliders (angle/distance), control buttons, dim overlay | PostureSessionManager, SettingsStore | RootView |
| CameraPreviewView | UI/CameraPreviewView.swift | UI | `UIViewRepresentable` wrapping `AVCaptureVideoPreviewLayer`; subscribes preview angle; `onPreviewLayerAppeared` | DeviceRotationServiceProtocol, AVCaptureSession | RootView/CalibrationView/MonitorView |
| PostureOverlayView | UI/PostureOverlayView.swift | UI | Draws shoulder/ear/near-side lines, reference line, angle/distance guides; AspectFit + `normalizePoint` | SessionSnapshot | CalibrationView/MonitorView |

## Component Counts

- Total Swift source components: 23
- Layers: 5 (Types, Domain, Services, Session, UI)
- Entry points: 1 (`NekozeFixApp` via `@main`)
- External framework boundaries: 8 (AVFoundation, CoreMotion, Vision, QuartzCore, UIKit, Combine, Foundation, SwiftUI)
- Protocols/seams defined in Types: 3 (`VideoRotationConnection`, `DeviceRotationServiceProtocol`, `FaceFallbackGating`)

## Dependency Direction (one-way, downward)

```
UI → Session → Services → Domain → Types
```

Dependencies flow one-way downward, but a layer may reference any lower layer rather than only the adjacent one: Session references Services, Domain, and Types (`PostureSessionManager`); UI references Session, Domain (`CalibrationView` reads `CalibrationLogic.requiredStableDuration`), and Types; Services references Types. Domain does not reference Services (gravity passed by value). UI is the topmost layer and is not called by any other layer.

## God Objects / Coupling Notes

- `PostureSessionManager` is the central coordinator (largest file: 67,457 bytes in the baseline fingerprint). It touches Services, Domain, Types, and UI — the natural integration point but a coupling concentration.
- `PostureTypes.swift` (11,831 bytes) is the universal contract — every layer depends on it, and it depends on nothing.

## Components Excluded from Scope

- `Assets.xcassets/*` — image/icon assets (build assets; only AlertPlayer sound URL path referenced)
- `Resources/usagi-to-kame.caf` — alert audio binary (referenced only as AlertPlayer init path)
- `Info.plist` — build config (camera usage description strings referenced as parameters only)
- `.DS_Store` — OS metadata
