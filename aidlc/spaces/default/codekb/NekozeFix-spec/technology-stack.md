# Technology Stack — NekozeFix

## Application Stack (`NekozeFix/` source in this repo)

| Layer | Technology | Version | Purpose | Source evidence |
|-------|-----------|---------|---------|-----------------|
| Language | Swift | — (SwiftUI-era) | Application implementation | overview.md §4 |
| UI framework | SwiftUI | iOS 17-based | Views (`@StateObject`, `@EnvironmentObject`, `scenePhase`, `UIViewRepresentable`) | overview.md §4.2 |
| Camera | AVFoundation | iOS | `AVCaptureSession`, `AVCaptureVideoDataOutput`, `AVCaptureVideoPreviewLayer`, `AVCaptureDevice.Position`, `kCVPixelFormatType_32BGRA`, VGA640x480 preset | overview.md §5, api.md API-01/02/03/11/13 |
| Motion sensing | CoreMotion | iOS | `CMMotionManager`, device motion gravity, update frequency | overview.md §5, api.md API-04/05 |
| Pose estimation | Vision | iOS | `VNDetectHumanBodyPoseRequest`, `VNDetectFaceRectanglesRequest` | overview.md §5, api.md API-06 |
| Monotonic time | QuartzCore | iOS | `CACurrentMediaTime()` | api.md API-07 |
| Screen brightness | UIKit | iOS | `UIScreen.main.brightness` | api.md API-03 |
| Audio | AVFoundation (AVAudioSession) | iOS | `AVAudioSession` category `.playback` (`.duckOthers`), `.caf` looping | overview.md §5, api.md, services.md ARCH-22 |
| Reactive | Combine | iOS | `@Published` change notification via `sink` | api.md API-08 |
| Persistence | Foundation (UserDefaults) | iOS | 4 settings keys | api.md API-10, data.md §9 |
| Concurrency | Swift concurrency / GCD | iOS | `@MainActor`, `DispatchQueue`, `OperationQueue`, `NSLock`, `Task { @MainActor }` | overview.md §6, behavior.md |

## Build / Tooling

This repository contains the iOS/iPadOS app source under `NekozeFix/`, the XCTest suite under `NekozeFixTests/`, and the Xcode project `NekozeFix.xcodeproj` (scheme `NekozeFix`). Build and test commands are documented in `README.md:28-40` (`xcodebuild -project NekozeFix.xcodeproj -scheme NekozeFix ... build` / `test`). There is no `Package.swift`, `Podfile`, `Cartfile`, `Makefile`, or `build.yml` in the repo.

- **Build system**: Xcode (`NekozeFix.xcodeproj`); no SwiftPM manifest.
- **Package manager**: None declared (Apple system frameworks only).
- **Dependency versions**: None pinned; system frameworks ship with the iOS SDK (deployment target iOS 17.0).

## Frameworks & Libraries Summary

| Name | Type | Role |
|------|------|------|
| Swift / SwiftUI | Language + UI framework | App implementation |
| AVFoundation | System framework | Camera, audio, preview layer |
| CoreMotion | System framework | Device gravity/motion |
| Vision | System framework | Human body pose + face detection |
| QuartzCore | System framework | Monotonic time |
| UIKit | System framework | Screen brightness, preview layer bridging |
| Combine | System framework | `@Published` change notification |
| Foundation | System framework | `UserDefaults`, `Date`, `DispatchQueue`, `NSLock` |

## Repo-Level Tooling

| Item | Status | Notes |
|------|--------|-------|
| Build system | Present | `NekozeFix.xcodeproj`; build command in `README.md:28-40` |
| Linter | Absent | No `.swiftlint.yml` / lint config observed |
| Test framework | Present | XCTest; `NekozeFixTests/` (34 test files + 1 test double); `README.md` test command |
| CI config | Absent | No CI workflow files observed |
| Formatters | Absent | No `.swift-format` / formatter config observed |
| Project docs | Present | `README.md`, `CONTEXT.md`, `.kiro/steering/`, `.kiro/specs/`, `docs/adr/` |

## Version Constraints / Assumptions

- iOS 17-based (stated in overview.md §7 compatibility).
- Portrait and landscape supported; front/back camera switching.
- Vision buffer: `kCVPixelFormatType_32BGRA`, orientation `.up` (iPadOS 18+ auto-rotation noted).
- Keypoint confidence: portrait 0.3, landscape 0.1.
