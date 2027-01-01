# NFR Requirements — Tech Stack Decisions (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment.
- [requirements] NFR1–NFR9 from requirements-analysis/requirements.md.

## Tech Stack Decisions

| Decision | Selection | Rationale | NFR Reference |
|----------|-----------|-----------|---------------|
| Language | Kotlin | Team convention (camelCase, ktlint/detekt), Android idiom, domain purity | NFR7 (team.md Code Style) |
| Build system | Gradle (Android Gradle Plugin) | Standard Android build; required for CI execution (NFR5) | NFR5 (team.md Testing Posture) |
| Camera API | CameraX | CameraX for camera capture and lifecycle-aware management | NFR3 (requirements.md Q2) |
| Pose detection | ML Kit via CameraX MLKit integration | On-device pose detection; no network | NFR4 (requirements.md Q3) |
| Test framework | JUnit 5 (Jupiter) | JUnit 5 for unit tests; no UI tests for MVP | NFR6 (requirements.md Q6) |
| Android SDK | minSdk 26 / targetSdk 34 | Android 8.0 Oreo / Android 14 | NFR2 (requirements.md Q1) |
| Alert sound | MediaPlayer + raw resource (MP3/WAV/OGG) | Looping playback via Android media framework | NFR1 (requirements.md Q5) |
| Commit convention | Conventional commit prefixes (`fix/`, `feat/`, `refactor/`, `docs/`, `test/`) with Japanese description | Team convention; required for all commits | NFR8 (requirements.md Q6) |
| Integration branch | `main`; trunk-based GitHub Flow with short-lived feature/fix branches | Team convention; linear history on main | NFR9 (requirements.md Q6) |

## Notes

- All processing is on-device (NFR1); no network, server, or database dependencies.
- CameraX and ML Kit are Android framework/third-party APIs managed by CameraSessionManager (Services layer, U4 concept) — u1-launch-permission consumes via PostureSessionManager coordination.
- No external public boundaries; all contracts are in-process synchronous Kotlin interfaces (contract-summary Q1).
- DimPowerPolicy and SettingsStore excluded from MVP (ADR-008/009).
