# API Documentation — NekozeFix

## Nature of the API Surface

NekozeFix is a single iOS app with **no network API, no backend, no database, and no public library API**. Its "API surface" consists entirely of boundaries to iOS system frameworks (AVFoundation, CoreMotion, Vision, QuartzCore, UIKit, Combine, Foundation) plus internal Swift module boundaries between the 5 layers (Types → Domain → Services → Session → UI).

The reverse-engineered specs document 15 external API contracts (API-01 … API-15) and the internal layer contracts.

## External Framework API Contracts (from specs/api.md)

| # | Framework | Contract | Operations | Source location |
|---|-----------|----------|------------|-----------------|
| API-01 | AVFoundation | Camera authorization & `AVCaptureSession` lifecycle | `authorizationStatus`, `requestAccess`, `startRunning`, `stopRunning`, sample buffer delegate | CameraSessionManager.swift |
| API-02 | AVFoundation | Session preset & pixel format | `preferredPreset`: iPad は HD 対応時に `.hd1280x720` 優先、非 iPad または iPad で HD 非対応時は `.vga640x480` 優先（いずれも非対応時は `.high` に退行）、`videoSettings = [kCVPixelFormatType_32BGRA]` | CameraSessionManager.swift:162-179, 215-217, 234-237 |
| API-03 | UIKit / AVFoundation | Preview layer & screen info | `AVCaptureVideoPreviewLayer(session:)`, `videoRotationAngle`, `UIScreen.main.brightness` | CameraPreviewView.swift:133-139 |
| API-04 | CoreMotion | Device motion (gravity) | `CMMotionManager.startDeviceMotionUpdates(to:withHandler:)`, `deviceMotion?.gravity` | MotionService.swift:111-113 |
| API-05 | CoreMotion | Motion update frequency control | 30Hz / 15Hz / 10Hz via `MotionUpdateFrequency` | MotionService.swift:102-107 |
| API-06 | Vision | Pose estimation + face fallback | `VNDetectHumanBodyPoseRequest` (4 keypoints), `VNDetectFaceRectanglesRequest` | PoseDetector.swift:99-133 |
| API-07 | QuartzCore | Monotonic time | `CACurrentMediaTime()` → `CFTimeInterval` | FrameThrottle.swift:58-63 |
| API-08 | Combine | Change notification | `@Published` properties via `sink` | SettingsStore / PostureSessionManager / DeviceRotationService |
| API-09 | Foundation | — | (grouped with API-10) | — |
| API-10 | Foundation | Persistence | `UserDefaults.standard` — 4 settings keys | SettingsStore.swift:44-52 |
| API-11 | AVFoundation | Sample buffer delegate | `setSampleBufferDelegate(_:queue:)` → Vision inference | CameraSessionManager.swift:154-158 |
| API-12 | AVFoundation | Device rotation | `AVCaptureDevice.RotationCoordinator`, KVO preview/capture angles | DeviceRotationService.swift:25-47, 93-119 |
| API-13 | AVFoundation | Video data output delegate | `AVCaptureVideoDataOutputSampleBufferDelegate` → `captureOutput` | PostureSessionManager.swift |
| API-14 | Foundation | — | (grouped with API-10) | — |
| API-15 | UIKit / AVFoundation | Preview layer application | `VideoRotationConnection` seam (Types) → `connection.videoRotationAngle` | CameraPreviewView.swift:20-156 |

## Internal Contracts (protocols defined in Types)

| Protocol | Defined in | Purpose | Consumers |
|----------|-----------|---------|-----------|
| `VideoRotationConnection` | PostureTypes.swift:10-15, 17 | `AVCaptureConnection` seam for test fakes | `CameraPreviewView` |
| `DeviceRotationServiceProtocol` | PostureTypes.swift:24-40 | Preview/capture angle distribution, start/stop, recreate | `DeviceRotationService` |
| `FaceFallbackGating` | PostureTypes.swift:236-250 | Face fallback throttle consent + execution record | Types layer contract only |

## API Parameters & Constraints

| Parameter | Type | Required | Constraint | Source |
|-----------|------|----------|------------|--------|
| `position` | `AVCaptureDevice.Position` | Yes | `.front` / `.back` | CameraSessionManager.swift:178-179 |
| `videoSettings` | `[String: Any]` | Yes | `kCVPixelFormatType_32BGRA` | CameraSessionManager.swift:202-204 |
| `sessionPreset` | `AVCaptureSession.Preset` | Yes | iPad は `.hd1280x720` 優先、非 iPad または iPad で HD 非対応時は `.vga640x480` 優先、いずれも非対応時は `.high` に退行 | CameraSessionManager.swift:167-179, 234-237 |
| `slouchThresholdDegrees` | Double | Yes | 1.0–20.0, default 5.0 | SettingsStore.swift:76-85 |
| `slouchDistanceThresholdPercent` | Double | Yes | 1.0–30.0, default 8.0 | SettingsStore.swift:89-98 |
| `isMonitoringEnabled` | Bool | Yes | — | SettingsStore.swift:102-104 |
| `cameraPosition` | `CameraPosition` | Yes | `.front` / `.back`, default `.front` | SettingsStore.swift:108-110 |
| `requiredStableDuration` | Double | — | 5.0 s | CalibrationLogic.swift:10 |
| `dropoutTolerance` | Double | — | 1.0 s | CalibrationLogic.swift:12-18 |
| `slouchGate requiredDuration` | Double | — | 5.0 s | PostureTypes.swift:142 |

## Error Handling at Boundaries

| Boundary | Error condition | Handling |
|----------|----------------|----------|
| Camera device | `AVCaptureDevice` unavailable | Throws `CameraError.cameraNotAvailable` (CameraSessionManager.swift:178-179) |
| Camera permission | `.denied` / `.restricted` | Treated as denied; `permissionDenied` phase; retry / open Settings |
| CoreMotion | `isDeviceMotionAvailable == false` | Gravity nil persists; simulator / unsupported device |
| Vision | No posture observation | Face fallback via `VNDetectFaceRectanglesRequest`. During prolonged absence, face detection is throttled: if less than 5 seconds have passed since the last face detection, `PoseDetector` skips face detection and returns `.absent`. |
| Audio file | `.caf` not found | Console output only; app continues |
| Brightness | `UIScreen.main.brightness = 0.0` | Set on dim, restored on exit (actual device behavior undecidable statically) |

## Undecidable / Deferred API Behaviors

- Camera permission dialog timing (runtime, user-dependent) — `UNKNOWN[undecidable]`
- CoreMotion nil behavior on simulator / unsupported devices — `UNKNOWN[undecidable]`
- KVO delivery thread for `DeviceRotationService` — `UNKNOWN[undecidable]`
- Actual `AlertPlayer` sound output and `UIScreen.main.brightness` device behavior — `UNKNOWN[undecidable]`/`UNKNOWN[deferred]`

## Internal Layer Boundaries

All internal calls flow downward only (Types ← Domain ← Services ← Session ← UI), but a layer may reference any lower layer, not only the adjacent one: Session directly references Services, Domain, and Types; UI references Session, Domain (`CalibrationView` reads `CalibrationLogic.requiredStableDuration`), and Types; Services references Types. Domain never calls Services; gravity is passed by value.
