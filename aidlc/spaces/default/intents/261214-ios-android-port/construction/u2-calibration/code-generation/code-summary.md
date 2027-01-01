# Code Summary — u2-calibration (MVP)

## Files Created

| Path | Kind | Purpose |
|------|------|---------|
| src/main/java/com/nekozefix/calibration/CalibrationLogic.kt | Main | Pure domain posture accumulation (median ±5°, 1.0s dropout tolerance, 5.0s stable accumulation → Completed) |
| src/main/java/com/nekozefix/calibration/TimedConditionGate.kt | Main | Generic timed condition gate (monotonic clock, exactly-once fire, reset on false) |
| src/main/java/com/nekozefix/calibration/CalibrationView.kt | Main | Calibration screen (camera preview, posture overlay, 5.0s timer, tap start/pause/resume, data-testid) |
| src/main/java/com/nekozefix/session/CalibrationResult.kt | Main | C-04 sealed interface CalibrationResult (Completed / Failed) + CalibrationFailure (Timeout / Unstable / Dropout / Cancelled) |
| src/main/java/com/nekozefix/session/CalibrationListener.kt | Main | C-04 CalibrationListener interface (onCalibrationResult) |
| src/test/java/com/nekozefix/calibration/CalibrationLogicTest.kt | Test | JUnit 5 — 7 tests (happy path + error/edge cases) |
| src/test/java/com/nekozefix/calibration/TimedConditionGateTest.kt | Test | JUnit 5 — 6 tests (happy path + error/edge cases) |
| src/test/java/com/nekozefix/calibration/CalibrationViewTest.kt | Test | JUnit 5 — 8 tests (happy path + error/edge cases) |

## Key Implementation Decisions

- CalibrationLogic/TimedConditionGate are pure Kotlin domain classes with no Services references (ADR-004 domain purity); gravity/reference-vector passed by value.
- CalibrationResult and CalibrationListener live in `com.nekozefix.session` (U2 package) per contract C-04; u2-calibration (U3) consumes them only.
- CalibrationProgress/SessionSnapshot imported from `com.nekozefix.types` (U1) per contract C-02; no type redefinition in u2-calibration.
- CalibrationView.onSample → logic.addSample → onResult → on Completed: `session.completeCalibration()` (setPhase to Monitoring, BR3.3) + `listener.onCalibrationResult` (C-04). On Failed(Timeout|Unstable|Dropout|Cancelled): `listener.onCalibrationResult(result)` (C-04).
- `CalibrationLogic.addSample` now checks `hasTimedOut(nowMs)` first and returns `Failed(Timeout)` after 5.0s (fixes Critical review finding: no silent timeout failure).
- `CalibrationView.clock` default is monotonic (`System.nanoTime() / 1_000_000`), not wall-clock (fixes Major review finding: NFR2.3 monotonic clock requirement).
- `CalibrationView.resume` calls `logic.resumeSampleTracking(nowMs)` and `logic.adjustStartTimeMs(pauseDurationMs)` so the pause blank counts neither toward the 1.0s dropout tolerance nor the 5.0s timeout (fixes Major review finding: BR3.2/BR3.4 consistency, timeout not falsely triggered after long pause).
- `CalibrationLogic.adjustStartTimeMs(deltaMs)` advances the 5.0s timeout start time and the `TimedConditionGate` start time by the pause duration, so pause blanks are excluded from both timeout and 5.0s stable-accumulation calculations.
- All processing on-device; no network, server, or database (NFR1). No hardcoded secrets (project.md Forbidden).
- `data-testid` on interactive UI elements for test automation.
- Clock injectable in CalibrationView for deterministic tests.
- Kotlin idiom, camelCase, Japanese KDoc, `require` validation in data class init.

## Test Coverage Summary

- Framework: JUnit 5 (NFR6), no UI tests for MVP.
- Total tests: 21 JUnit 5 unit tests (7 + 6 + 8).
- Strategy: test-after; 5–8 tests per component (standard strategy), happy path + 2+ error/edge cases per component.
- Coverage floor: 80% line coverage (mvp scope floor, NFR5).

## Tests Written but Not Executed

- All 21 JUnit 5 tests: not executed in this stage. Reason: this environment has no Kotlin compiler / Gradle installed, so the unit-scoped command `./gradlew :app:testDebugUnitTest --tests "com.nekozefix.calibration.*"` cannot run here. Compile and test execution must be performed on a machine with a Gradle environment. Build and Test will run them on the assembled project.

## Deviations from Plan

None. Implemented per plan and unit-test-instructions.
