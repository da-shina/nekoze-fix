# Code Summary — Unit: u-types

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.
- [nfr-requirements] NFR5 — Testing posture: test-after; NFR6 — Test framework: JUnit 5 for unit tests; no UI tests for MVP.
- [code-generation-plan] Plan Steps 1–15 marked complete.

## Files Created

### Production code — `src/main/java/com/nekozefix/types/` (12 files)

| File | Type | Description | Traces To |
|------|------|-------------|-----------|
| SessionPhase.kt | sealed class | 4-phase session state machine (Splash, Permission, Calibration, Monitoring) | Entities.md SessionPhase; rules.md BR1.6, BR1.7 |
| Keypoint.kt | data class | Detected body keypoint (id, x, y, confidence) with init validation | Entities.md Keypoint; rules.md BR1.1, BR1.2 |
| PoseFrame.kt | data class | Camera frame pose result (timestamp, keypoints, presence) with init validation | Entities.md PoseFrame; rules.md BR1.3, BR1.4, BR1.12 |
| PostureVerdict.kt | data class | Posture judgment outcome (id, verdict, timestamp) | Entities.md PostureVerdict; rules.md BR1.8 |
| ReferenceVector.kt | data class | Reference vector (gravity, shoulderLine, imageVertical) with array-length validation | Entities.md ReferenceVector; rules.md BR1.9 |
| CalibrationProgress.kt | data class | Calibration accumulation state (elapsedSeconds, samples) with validation | Entities.md CalibrationProgress; rules.md BR1.5 |
| SessionSnapshot.kt | data class | Session snapshot for overlay/monitoring (id, phase, verdict, timestamp) | Entities.md SessionSnapshot; rules.md BR1.8 |
| CameraPosition.kt | enum | Camera position (FRONT, BACK) | Entities.md CameraPosition |
| CameraAuthorization.kt | enum | Camera permission status (GRANTED, DENIED, NOT_DETERMINED) with lifecycle transitions | Entities.md CameraAuthorization; rules.md BR1.10 |
| DetectionPresence.kt | enum | Person detection flag (DETECTED, NOT_DETECTED) | Entities.md DetectionPresence |
| DisplayedPosture.kt | enum | Displayed posture value (GOOD, SLOUCH, NOT_DETECTED) | Entities.md DisplayedPosture |
| MotionUpdateFrequency.kt | enum | Gravity sensor frequency (HZ_30, HZ_15, HZ_10) with hz value | Entities.md MotionUpdateFrequency; rules.md BR1.11 |

### Unit tests — `src/test/java/com/nekozefix/types/` (12 files, JUnit 5)

| File | Tests | Coverage |
|------|-------|----------|
| CameraPositionTest.kt | 3 | All enum values |
| CameraAuthorizationTest.kt | 4 | All status values + invalid transitions |
| DetectionPresenceTest.kt | 1 | Both values |
| DisplayedPostureTest.kt | 3 | All verdict values |
| MotionUpdateFrequencyTest.kt | 4 | All frequencies + invalid value |
| KeypointTest.kt | 8 | Happy path + boundaries + 4 error cases |
| PoseFrameTest.kt | 5 | Valid frame + empty keypoints when detected |
| PostureVerdictTest.kt | 5 | All verdict values |
| ReferenceVectorTest.kt | 6 | Valid vector + wrong array length |
| CalibrationProgressTest.kt | 6 | Within limit + exceeds 5.0s |
| SessionPhaseTest.kt | 5 | All phases + transition validation |
| SessionSnapshotTest.kt | 5 | Valid snapshot + null phase/verdict |

**Total: approximately 50 unit tests**

## Key Implementation Decisions

- All production files are pure Kotlin stdlib (enums, data classes), zero dependencies, package `com.nekozefix.types` (leaf layer)
- Validation via `init` blocks with `require()` throwing `IllegalArgumentException` on BR rule violations (BR1.1–BR1.12)
- No mocking needed — u-types has no dependencies
- Domain purity (ADR-004): no Services references; all types are pure value objects/enums
- Kotlin idiom, camelCase naming (NFR7)
- On-device only processing (NFR1): no network, no server, no database

## Test Coverage Summary

- Approximately 50 JUnit 5 unit tests across 12 test files
- Happy-path + validation error coverage per BR1.1–BR1.12
- Test-after methodology (NFR5, team.md Testing Posture)
- 80% line coverage floor (NFR5, mvp scope) — unit tests target 100% line coverage on these simple data classes

## Tests Written But Not Executed

- All 48–50 unit tests are written but not executed in this stage — Build and Test stage runs them separately
- Reason: `./gradlew test` cannot run until build configuration (build.gradle/settings.gradle) is added by a later stage; not in this unit's plan scope

## Deviations from Plan

None — all 15 plan steps completed as planned.
