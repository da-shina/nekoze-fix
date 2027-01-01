# Technology Stack — NekozeFix

## Analyzed Application Stack (reverse-engineered, source not in this repo)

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

## Build / Tooling (NOT present in this repo)

This repository is a Markdown specification repository. It contains **no** application code, **no** `Package.swift`, **no** `.xcodeproj`/`.xcworkspace`, **no** `Podfile`, **no** `Cartfile`, **no** `Makefile`, and **no** `build.yml`. Consequently:

- **Build system**: None in this repo. The original iOS app would be built with Xcode / SwiftPM (not in scope).
- **Package manager**: None declared in this repo.
- **Dependency versions**: None declared in this repo (the 8 iOS frameworks are system frameworks, not external dependencies).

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

## Repo-Level Tooling (this spec repo)

| Item | Status | Notes |
|------|--------|-------|
| Build system | Absent | Markdown docs repo; nothing to build |
| Linter | Absent | No source to lint |
| Test framework | Absent | No tests in repo |
| CI config | Absent | No CI files |
| Formatters | Absent | No code to format |

## Version Constraints / Assumptions

- iOS 17-based (stated in overview.md §7 compatibility).
- Portrait and landscape supported; front/back camera switching.
- Vision buffer: `kCVPixelFormatType_32BGRA`, orientation `.up` (iPadOS 18+ auto-rotation noted).
- Keypoint confidence: portrait 0.3, landscape 0.1.
