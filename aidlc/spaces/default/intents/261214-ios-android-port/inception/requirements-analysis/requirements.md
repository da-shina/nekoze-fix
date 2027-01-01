# Requirements Analysis — nekozefix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md" — grounded through intent-statement.md (ideation/intent-capture)
- [scope] Workflow-selected scope: `mvp`.

**Upstream artifacts**: `ideation/intent-capture/intent-statement.md` and `ideation/scope-definition/scope-document.md` — consumed as inputs to this requirements analysis.
- [Q1] Android SDK: C — minSdk 26 (Android 8.0 Oreo) / targetSdk 34 (Android 14).
- [Q2] Camera library: A — CameraX.
- [Q3] Pose detection: B — CameraX MLKit integration.
- [Q4] Calibration/slouch thresholds: A — keep 5.0s calibration and 5.0s slouch gate unchanged, same as iOS.
- [Q5] Alert sound: A — MediaPlayer + raw resource (MP3/WAV/OGG), looping playback.
- [Q6] Test framework: B — JUnit 5 only, no UI tests for MVP.

## Intent Analysis

Port the iOS nekozefix posture-detection app to Android as a Minimum Viable Product, covering core flows for version 1.0. Current iOS users cannot use equivalent features on Android. [desc][Q1]

Target customer: external customers — current iOS nekozefix users who want an Android version. [desc]

## Functional Requirements

**FR1 — App launch and phase navigation**
- **FR1.1**: App launches and displays a splash screen, then navigates to the root view. [desc][Q1]
- **FR1.2**: Root view switches between PermissionView, CalibrationView, MonitorView, and SplashView based on session phase. [desc][architecture]

**FR2 — Camera permission**
- **FR2.1**: App requests camera access on launch. [desc][Q2]
- **FR2.2**: Granted state proceeds to calibration. [desc][Q2]
- **FR2.3**: Denied state shows a retry/settings path. [desc][Q2]
- **FR2.4**: Not-determined state waits and retries. [desc][Q2]

**FR3 — Calibration**
- **FR3.1**: User starts calibration via a tap. [desc]
- **FR3.2**: Calibration accumulates stable posture samples for 5.0 seconds (median ±5° stability, dropout tolerance 1.0s). [Q4]
- **FR3.3**: On completion, calibration applies the baseline posture and transitions to monitoring phase. [Q4]
- **FR3.4**: User can pause/resume calibration by tapping. [desc]

**FR4 — Posture monitoring**
- **FR4.1**: Monitoring phase displays a posture indicator (good / slouch / person not detected). [desc]
- **FR4.2**: Posture is judged using near-side selection with hysteresis and reference vector resolution (gravity → shoulderLine → imageVertical). [architecture]

**FR5 — Slouch detection alert**
- **FR5.1**: Continuous slouch for 5.0 seconds fires a repeating alert sound. [Q4]
- **FR5.2**: Alert stops immediately when posture improves. [Q4]
- **FR5.3**: Alert sound loops via MediaPlayer with a raw resource (MP3/WAV/OGG). [Q5]

**FR6 — Background/foreground resume**
- **FR6.1**: On background, camera and audio pause; monitoring flag is maintained. [desc]
- **FR6.2**: On foreground, if monitoring flag is true and calibration is complete, monitoring resumes. [desc]

## Non-Functional Requirements

- **NFR1 — On-device processing only**: All posture detection and analysis runs on-device; no network, no server, no database. [desc][project.md Mandated]
- **NFR2 — Android SDK**: minSdk 26 (Android 8.0 Oreo), targetSdk 34 (Android 14). [Q1]
- **NFR3 — Camera API**: CameraX for camera capture and lifecycle-aware management. [Q2]
- **NFR4 — Pose detection**: ML Kit Pose Detection via CameraX MLKit integration. [Q3]
- **NFR5 — Testing posture**: test-after methodology; implement each testable layer, then write and run that layer's tests; 80% line coverage floor + CI execution before merge (mvp scope). [team.md Testing Posture]
- **NFR6 — Test framework**: JUnit 5 for unit tests; no UI tests for MVP. [Q6]
- **NFR7 — Code style**: Kotlin idiom, ktlint/detekt, camelCase, no hardcoded secrets. [team.md Code Style]
- **NFR8 — Commit convention**: Conventional commit prefixes (`fix/`, `feat/`, `refactor/`, `docs/`, `test/`) with Japanese description. [team.md Way of Working]
- **NFR9 — Integration branch**: `main`; trunk-based GitHub Flow with short-lived feature/fix branches. [team.md Way of Working]

## Constraints

- All processing is on-device (Vision + CoreMotion equivalents on Android); no server, no database. [desc][project.md Mandated]
- iOS source (23 Swift files) exists outside this repo at `/Users/cabos/GitHub/nekoze-fix/NekozeFix` (reference only; no application code in the spec repo). [architecture]
- The spec repo is Markdown-only; no build system, linter, tests, or CI within it. [desc]
- No hardcoded credentials/API keys/secrets — use environment variables or secrets manager at runtime. [project.md Forbidden]
- Domain layer must remain pure (no Services references; gravity passed by value). [project.md Mandated]

## Assumptions

- Calibration threshold: 5.0 seconds stable accumulation, median ±5°, dropout tolerance 1.0s (same as iOS). [Q4]
- Slouch gate: 5.0 seconds continuous slouch fires alert; alert stops immediately on improvement (same as iOS). [Q4]
- Alert sound: MediaPlayer looping playback of a raw resource. [Q5]
- Test framework: JUnit 5 only, no UI tests for MVP. [Q6]
- minSdk 26 / targetSdk 34. [Q1]

## Out of Scope (MVP Version 1.0)

- Threshold-adjustment sliders (deferred to post-MVP). [scope]
- Front/back camera switching (deferred to post-MVP). [scope]
- Metrics logging (deferred to post-MVP). [scope]
- Landscape orientation (portrait-only for MVP). [scope]

## In Scope (MVP Version 1.0 — added per implementation)

- Dim-power mode (DimPowerPolicy): 省電力段階遷移ポリシー (通常・暗転・長時間不在の3値)。不在しきい値 60秒。
- Settings persistence (SettingsStore): 猫背閾値・前出し距離閾値・監視フラグ・カメラ位置の SharedPreferences 永続化。

## Open Questions

None.
