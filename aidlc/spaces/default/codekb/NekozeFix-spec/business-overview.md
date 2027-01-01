# Business Overview — NekozeFix

## System Identity

| Item | Value |
|------|-------|
| System name | NekozeFix |
| Type | iOS posture-correction / slouch-detection mobile app |
| Primary purpose | Detect slouching posture via front camera + Vision + CoreMotion and alert the user with sound |
| Repo role | iOS/iPadOS app repository (SwiftUI source, XCTest suite, Xcode project, Kiro specs/ADRs) |
| Repo root | Repository root (`NekozeFix/`, `NekozeFixTests/`, `NekozeFix.xcodeproj/`, `.kiro/`, `docs/`) |
| Build / test | `xcodebuild -project NekozeFix.xcodeproj -scheme NekozeFix ...`（手順は `README.md:28-40`） |
| Analysis scope | 23 Swift source files (Assets.xcassets image/audio assets, Resources audio, Info.plist excluded) |
| Specification purpose | Rebuild (implementation to completion) — not maintenance or evaluation |
| Head commit (analysis cross-section) | 3190cf67f09663527085c52fc1d1a2a3be268fe0 |
| Scope commit declared in specs | 99b19c1fa15950e84c7a8786a01d766ef124bfbe |

## Problem Addressed

Users develop poor posture (slouching / forward head posture) while working at a desk. NekozeFix detects when the user's posture degrades beyond a configurable threshold and provides real-time feedback through an on-screen indicator and a repeating alert sound, enabling self-correction.

## Key Functionality

- **Camera-based pose detection**: Front camera captures video frames; Vision framework performs human body pose estimation (both ears, both shoulders — 4 keypoints).
- **Posture analysis**: Domain layer resolves a reference vector (gravity → shoulder line → image vertical), selects the near side with hysteresis, and judges slouch via angle delta OR forward-protrusion ear-to-shoulder distance.
- **Calibration**: 5.0-second stable accumulation with median±5° stability check and 1.0-second dropout tolerance to establish the user's baseline posture.
- **Slouch alert**: 5.0 seconds of continuous slouch triggers a repeating `.caf` alert sound (AVAudioSession `.playback`, `.duckOthers`); stops immediately on improvement.
- **Power management**: Tapping the dim button enters dim mode: screen dims to 0.0 brightness and inference/gravity frequencies drop from normal upper limits of 15fps/30Hz to dimmed upper limits of 10fps/15Hz (FrameThrottle upper bounds; actual frequency may be lower depending on frame arrival and inference time). While dimmed, 60 seconds of confirmed absence advances `dimmed` → `dimmedAbsent` (10fps/10Hz); person detection returns to `dimmed`, and exiting dim restores normal.
- **Session lifecycle**: 5 phases — `awaitingPermission` / `permissionDenied` / `calibrating` / `idle` / `monitoring`. `SessionSnapshot` starts in `idle`; `bootstrap()` moves to `calibrating`, `permissionDenied`, or `awaitingPermission`; calibration completion transitions directly from `calibrating` to `monitoring` (not via `idle`); stop/background moves to `idle`, and foreground resume restarts `monitoring` when monitoring is enabled and calibrated. Camera/audio start/stop on background/foreground transitions.
- **User-configurable thresholds**: Slouch angle (1–20°, default 5.0°) and forward-protrusion distance (1–30%, default 8.0%) persisted via UserDefaults.

## Intended Users

Desk workers who want posture self-correction feedback on iOS. The app runs entirely on-device; no network or backend is involved.

## Business Constraints

- iOS 17-based; supports portrait and landscape; front/back camera switching.
- All processing is on-device (Vision + CoreMotion); no server, no database.
- Persistence is limited to 4 settings in UserDefaults.
- Keypoint confidence thresholds: portrait 0.3, landscape 0.1.
