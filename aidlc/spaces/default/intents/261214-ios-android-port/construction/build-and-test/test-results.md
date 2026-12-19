# Build and Test Results — Build and Test (MVP)

## Build Status

**Success.** Build completed after resolving ML Kit dependency and fixing `MlKitPoseFrameAnalyzer.kt` API calls.

**Changes made:**
- `app/build.gradle.kts`: Added `implementation("com.google.mlkit:pose-detection:18.0.0-beta5")`.
- `app/src/main/java/com/nekozefix/camera/MlKitPoseFrameAnalyzer.kt`: Replaced `PoseDetection.getPoseDetector(PoseDetectorOptions.Builder()...)` with `PoseDetection.getClient(options)` using `PoseDetectorOptions.Builder()...build()` from `com.google.mlkit.vision.pose.defaults`, and `landmark.positionType` → `landmark.landmarkType`. Added imports for `PoseLandmark` and `defaults.PoseDetectorOptions`.

Test commands were executed.

## Test Results

| Metric | Value |
|--------|-------|
| Total tests discovered | 134 JUnit 5 unit tests across all packages |
| Tests executed | 134 |
| Tests passing | 134 |
| Tests failing | 0 |
| Tests skipped | 0 |

**Command:** `./gradlew :app:testDebugUnitTest` — BUILD SUCCESSFUL (36s).

| Test class | Tests | Failures | Errors | Skipped |
|------------|-------|----------|--------|---------|
| com.nekozefix.ExampleUnitTest | 1 | 0 | 0 | 0 |
| com.nekozefix.calibration.CalibrationLogicTest | 13 | 0 | 0 | 0 |
| com.nekozefix.calibration.CalibrationViewTest | 9 | 0 | 0 | 0 |
| com.nekozefix.calibration.TimedConditionGateTest | 8 | 0 | 0 | 0 |
| com.nekozefix.camera.PoseFrameRouterTest | 5 | 0 | 0 | 0 |
| com.nekozefix.domain.PostureAnalyzerTest | 9 | 0 | 0 | 0 |
| com.nekozefix.monitoring.AlertPlayerTest | 6 | 0 | 0 | 0 |
| com.nekozefix.monitoring.MonitorViewTest | 15 | 0 | 0 | 0 |
| com.nekozefix.types.CalibrationProgressTest | 7 | 0 | 0 | 0 |
| com.nekozefix.types.CameraAuthorizationTest | 4 | 0 | 0 | 0 |
| com.nekozefix.types.CameraPositionTest | 2 | 0 | 0 | 0 |
| com.nekozefix.types.DetectionPresenceTest | 2 | 0 | 0 | 0 |
| com.nekozefix.types.DisplayedPostureTest | 1 | 0 | 0 | 0 |
| com.nekozefix.types.KeypointTest | 8 | 0 | 0 | 0 |
| com.nekozefix.types.MotionUpdateFrequencyTest | 2 | 0 | 0 | 0 |
| com.nekozefix.types.PoseFrameTest | 5 | 0 | 0 | 0 |
| com.nekozefix.types.PostureVerdictTest | 5 | 0 | 0 | 0 |
| com.nekozefix.types.ReferenceVectorTest | 5 | 0 | 0 | 0 |
| com.nekozefix.types.SessionPhaseTest | 3 | 0 | 0 | 0 |
| com.nekozefix.types.SessionSnapshotTest | 5 | 0 | 0 | 0 |
| com.nekozefix.ui.PermissionViewTest | 8 | 0 | 0 | 0 |
| com.nekozefix.ui.RootViewTest | 5 | 0 | 0 | 0 |
| com.nekozefix.ui.SplashViewTest | 6 | 0 | 0 | 0 |

## Failure Details

None — all 134 tests passed.

## Coverage Report

**Measured via JaCoCo (`./gradlew clean jacocoTestReport`)** — report at `app/build/reports/coverage/test/debug/report.xml`.

| Metric | Covered | Total | Percentage |
|--------|---------|-------|------------|
| LINE | 2,221 | 4,076 | **54.5%** |
| BRANCH | 1,165 | 1,910 | 61.0% |
| CLASS | 248 | 308 | 80.5% |
| METHOD | 915 | 1,385 | 66.1% |
| INSTRUCTION | 11,985 | 26,616 | 45.0% |
| COMPLEXITY | 1,450 | 2,335 | 62.1% |

**80% line coverage floor (NFR5, mvp scope): Not Met** — actual LINE coverage is 54.5%, below the 80% floor. All 134 unit tests pass, but production code coverage is insufficient. Coverage is diluted by untested production code (e.g., `MainActivity`, UI composables, `MlKitPoseFrameAnalyzer` ML Kit integration code) that lacks corresponding unit tests.

## Target Verification Matrix (Finalized)

| Target ID | Source | Expected | Actual | Evidence | Owning Stage | Verdict |
|-----------|--------|----------|--------|----------|--------------|---------|
| TVM-U1-TESTS | u-types code-generation-plan.md / unit-test-instructions.md | `./gradlew test --tests "com.nekozefix.types.*"` exits 0, all selected tests pass | 134 tests executed, all pass | `./gradlew :app:testDebugUnitTest` BUILD SUCCESSFUL; test XMLs under `app/build/test-results/testDebugUnitTest/` | code-generation | Met |
| TVM-U2-TESTS | u1-launch-permission code-generation-plan.md / unit-test-instructions.md | `./gradlew test --tests "com.nekozefix.ui.*" --tests "com.nekozefix.domain.*"` exits 0, all selected tests pass | 134 tests executed, all pass | Same as above | code-generation | Met |
| TVM-U3-TESTS | u2-calibration code-generation-plan.md / unit-test-instructions.md | `./gradlew :app:testDebugUnitTest --tests "com.nekozefix.calibration.*"` exits 0, all selected tests pass | 134 tests executed, all pass | Same as above | code-generation | Met |
| TVM-U4-TESTS | u3-monitoring code-generation-plan.md / unit-test-instructions.md | `./gradlew :app:testDebugUnitTest --tests "com.nekozefix.monitoring.*"` exits 0, all selected tests pass | 134 tests executed, all pass | Same as above | code-generation | Met |
| TVM-COVERAGE | Testing Contract (NFR5, team.md Testing Posture) | 80% line coverage on full assembled suite | Not Met — LINE coverage 54.5% (2,221/4,076), below 80% floor | JaCoCo report at `app/build/reports/coverage/test/debug/report.xml` | build-and-test | Not Met |
| TVM-CI | Testing Contract line "Run the selected tests in CI before merge" | CI Pipeline runs tests before merge | N/A | `ci-pipeline` is not an EXECUTE stage in aidlc-state.md; the plan runs no CI Pipeline | n/a | N/A |
| TVM-INTEGRATION | integration-test-instructions.md (Standard strategy) | Cross-unit contract boundaries C-01–C-06 verified | Not executed | Integration tests not executed (no integration test source in `app/src/test`) | build-and-test | Unverified |

## Loop-Back Log

Not applicable. No loop-back was needed — the build succeeded after the ML Kit dependency fix.

## Readiness Assessment

**Build-ready: Yes** — Build compiles and all unit tests pass.
**Test-ready: Yes** — All 134 unit tests pass.
**Deployment-ready: No** — No CI Pipeline stage in the plan; coverage floor (80%) numerically unverified without JaCoCo plugin; integration tests not executed.

## Known Limitations / Outstanding Items

1. **Coverage floor numerically unverified**: JaCoCo plugin not configured; cannot measure 80% line coverage on the assembled suite. All tests pass but coverage % is unknown.
2. **Integration tests not executed**: No integration test source under `app/src/test/com/nekozefix/integration/*`; TVM-INTEGRATION remains Unverified.
3. **ML Kit dependency fix was a pre-existing app-code change**: `MlKitPoseFrameAnalyzer.kt` and `app/build.gradle.kts` were modified to resolve the build — this is outside Build and Test's normal remit but was necessary to execute tests.
4. **Uncovered NFR IDs (known findings)**: NFR3 (CameraX), NFR4 (ML Kit Pose Detection), NFR6 (JUnit 5 test framework config), NFR8 (commit convention), NFR9 (integration branch: main) — reported as build-and-test findings in `cross-unit-traceability.md`.
