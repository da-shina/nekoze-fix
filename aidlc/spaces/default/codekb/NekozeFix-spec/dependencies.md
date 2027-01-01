# Dependencies — NekozeFix

## External Dependencies

This repository contains the iOS/iPadOS app source under `NekozeFix/` (23 Swift files) and tests under `NekozeFixTests/`, plus its documentation and specs. It declares **zero external package dependencies**; only Apple system frameworks are used. The following package manifests are absent:

- No `Package.swift` (SwiftPM)
- No `Podfile` (CocoaPods)
- No `Cartfile` (Carthage)
- No `build.gradle` / `settings.gradle` (Gradle)
- No `pom.xml` (Maven)
- No `package.json` (npm)
- No `requirements.txt` / `pyproject.toml` (Python)
- No `go.mod` (Go)
- No `Cargo.toml` (Rust)
- No `Gemfile` (Ruby)
- No `composer.json` (PHP)
- No `build.sbt` (Scala)

The reverse-engineered app depends only on **Apple system frameworks** (included with the iOS SDK, not versioned as external packages):

| Framework | Category | Role in app |
|-----------|----------|-------------|
| SwiftUI | UI framework | Views, state management, scene lifecycle |
| AVFoundation | Media/camera | `AVCaptureSession`, sample buffer, preview layer, audio session |
| CoreMotion | Sensors | Device gravity / motion |
| Vision | ML/vision | Human body pose + face rectangle detection |
| QuartzCore | Timing | `CACurrentMediaTime()` monotonic clock |
| UIKit | UI/screen | `UIScreen.main.brightness`, preview layer bridging |
| Combine | Reactive | `@Published` change notification |
| Foundation | Base | `UserDefaults`, `Date`, `DispatchQueue`, `OperationQueue`, `NSLock` |

These are **system frameworks**, not external dependencies requiring a package manager. No versions are pinned (they come with the iOS SDK / deployment target iOS 17).

## Internal (Cross-Package / Cross-Layer) Dependencies

Within the app, dependencies follow a one-way downward direction (UI → Session → Services → Domain → Types), but a layer may reference any lower layer rather than only the adjacent one (for example Session depends on Services, Domain, and Types):

| From (layer) | To (layer) | Mechanism | Examples |
|--------------|------------|-----------|----------|
| UI | Session | `@EnvironmentObject` references | RootView, MonitorView, CalibrationView read `PostureSessionManager` / `SettingsStore` |
| UI | Domain | Direct static constant reference | `CalibrationView` reads `CalibrationLogic.requiredStableDuration` |
| Session | Services | Direct service instances | `cameraManager`, `poseDetector`, `motionService`, `rotationService`, `alertPlayer` |
| Session | Domain | Direct domain calls | `PostureAnalyzer.analyze`, `CalibrationLogic.ingest`, `TimedConditionGate.tick` |
| Session | Types | Value objects & enums | `SessionPhase`, `SessionSnapshot`, `CalibrationProgress` |
| Services | Types | Protocol seams | `VideoRotationConnection`, `DeviceRotationServiceProtocol`, `FaceFallbackGating` |
| Domain | Types | Value objects only | `Keypoint`, `PoseFrame`, `AngleSample`, `ReferenceVector`, `Side` |
| UI | Types | Protocols + value objects | `DeviceRotationServiceProtocol`, `SessionSnapshot` |
| Types | (none) | — | Types is the leaf; depends on no other layer |

### Non-adjacent downward dependencies

Non-adjacent downward references are part of the current design: Session depends directly on Services, Domain, and Types; UI depends directly on Session, Domain, and Types; Services depends directly on Types. No upward references or cycles were observed. The specs state (ARCH-06, NFR-03) that Domain does not reference Services (gravity is passed by value).

## Dependency Count Summary

| Category | Count |
|----------|-------|
| External package dependencies | 0 |
| Apple system frameworks | 8 |
| Internal layers | 5 |
| Internal layer dependency pairs (any lower layer) | 8 (UI→Session, UI→Domain, UI→Types, Session→Services, Session→Domain, Session→Types, Services→Types, Domain→Types) |
| Protocol seams in Types | 3 |

## Dependency Risk Notes

- **No external dependency risk**: no third-party libraries, no version pinning concerns, no supply-chain surface.
- **All coupling is internal and one-way**: low risk of circular dependencies; domain is pure.
- **Tightest coupling**: `PostureSessionManager` (Session) coordinates all Services, Domain, and Types — it is the integration hub and natural concentration point.
- **Most depended-on**: `PostureTypes.swift` — every layer imports it; it imports nothing.
