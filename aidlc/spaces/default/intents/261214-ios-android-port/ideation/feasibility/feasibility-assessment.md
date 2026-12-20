# Feasibility Assessment — nekozefix iOS → Android Port

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md" — grounded through intent-statement.md (ideation/intent-capture)
- [scope] Workflow-selected scope: `mvp`.
- [Q1] Integration: A — None (standalone app).
- [Q2] Regulation: A — None.
- [Q3] Tech stack/skills: A — iOS/Swift team; Android/Kotlin or Jetpack Compose skills to be acquired or hired.
- [Q4] Budget/timeline: A — No fixed budget/timeline — MVP first release, iterate after.
- [Q5] Organizational blockers: A — None known.
- [Q6] AWS: A — None.

**Upstream artifact**: `ideation/intent-capture/intent-statement.md` — intent statement (Problem Statement, Target Customer, Success Metrics, Initiative Trigger, Initial Scope Signal) consumed as input to this feasibility assessment.

## Overall Feasibility

**Feasible.** Porting the iOS nekozefix posture-detection app to Android as an MVP is technically viable. The app is standalone (no backend integration), has no regulatory constraints, and its core logic (posture analysis, calibration, slouch gate, dim-power policy) is pure computation over camera frames and device motion — portable across platforms.

## Technical Viability

| Area | iOS Equivalent | Android Equivalent | Feasibility |
|------|----------------|--------------------|-------------|
| Camera capture | AVFoundation (`AVCaptureSession`) | CameraX / Camera2 | High — direct mapping |
| Pose detection | Vision (`VNDetectHumanBodyPoseRequest`, `VNDetectFaceRectanglesRequest`) | ML Kit Pose Detection / Android Vision API | High — equivalent body-pose and face-detection capabilities exist |
| Device motion/gravity | CoreMotion (`CMMotionManager`) | Android SensorManager (`TYPE_ACCELEROMETER`, `TYPE_GYROSCOPE`, rotation vector) | High — gravity and rotation vector sensors available |
| UI layer | SwiftUI / UIKit | Jetpack Compose | Medium — UI must be rewritten; Compose is the modern Android equivalent |
| Screen brightness | `UIScreen.main.brightness` | `WindowManager.LayoutParams.screenBrightness` / `Window.setAttributes` | High — direct API exists |
| Audio alert | `AVAudioSession` `.playback` + `.caf` | `AudioManager` / `MediaPlayer` + raw resource | High — direct mapping |
| Settings persistence | `UserDefaults` | `SharedPreferences` / DataStore | High — direct mapping |
| Idle timer | `isIdleTimerDisabled` | `Window.addFlags(FLAG_KEEP_SCREEN_ON)` | High — direct mapping |
| Combine publishers | `Combine` | Kotlin Coroutines / Flow / StateFlow | Medium — reactive model differs but equivalent patterns exist |

## Risk Analysis

| Risk | Impact | Likelihood | Mitigation |
|------|--------|------------|------------|
| Team lacks Android/Kotlin experience | Medium | High | Acquire skills or hire; pair with Android specialist; use Compose (modern, well-documented) |
| Vision pose-detection parity | Medium | Medium | Validate ML Kit accuracy against iOS Vision results on representative devices; adjust confidence thresholds per-device |
| Device fragmentation (camera APIs, sensors) | Medium | High | Target a defined device set for MVP; test on multiple physical devices |
| Screen brightness / dim-power control | Low | Medium | Some OEMs restrict brightness API; degrade gracefully (keep app usable without dimming) |

## Conclusion

The port is feasible for an MVP. Primary risk is team skill gap (iOS → Android), not technical impossibility. Scope (MVP with listed exclusions) keeps effort bounded.

## Assumptions & Open Questions

None.
