# Integration Test Instructions — Build and Test (MVP, Standard Strategy)

## Test Type

Integration tests (middle layer of the test pyramid, ~20%): verify cross-unit interaction between U1 (types), U2 (launch/permission + domain posture judgment), U3 (calibration), and U4 (monitoring & alert).

## Test Framework Setup

- Framework: JUnit 5 (Jupiter) — same as unit tests (NFR6)
- No UI tests for MVP
- No mocking frameworks — all components are pure Kotlin with in-process dependencies
- Tests consume real instances of U1 types (`com.nekozefix.types`) per contracts C-01–C-03

## How to Run Integration Tests (Not Executable — Environment Limitation)

This environment has no Gradle wrapper or Kotlin compiler, so integration tests cannot be executed here. When the Android application repository provides the build configuration, run from the workspace root:

```
# Example unit-scoped integration test command (to be adapted to the application repo)
./gradlew :app:testDebugUnitTest --tests "com.nekozefix.integration.*"
```

The exact command and test package are to be defined when the build configuration exists. Build and Test records this as a deferred target until the environment provides a runnable command.

## Test Cases (Planned)

| Test ID | Requirement | Description | Type |
|---------|-------------|-------------|------|
| IT-C-01 | C-01 (U1→U2 types) | U2 components import SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot from `com.nekozefix.types` without redefinition | Integration (type contract) |
| IT-C-02 | C-02 (U1→U3 types) | U3 imports CalibrationProgress, SessionSnapshot from `com.nekozefix.types` | Integration (type contract) |
| IT-C-03 | C-03 (U1→U4 types) | U4 imports PostureVerdict, MotionUpdateFrequency from `com.nekozefix.types` | Integration (type contract) |
| IT-C-04 | C-04 (U2→U3 calibration) | U3's CalibrationLogic/TimedConditionGate calls U2's CalibrationListener.onCalibrationResult(Completed); U2's PostureSessionManager.setPhase transitions Calibration→Monitoring | Integration (boundary) |
| IT-C-05 | C-05 (U2→U4 posture/alert) | U2's PostureSessionManager.onPostureEvent receives VerdictReceived/SlouchDetected/SlouchCleared; startAlertLoop/stopAlertLoop return Result<Unit, SessionError> | Integration (boundary) |
| IT-C-06 | C-06 (U3→U4 baseline) | U4's MonitorView consumes CalibrationBaseline via BaselineProvider.getBaseline(); baseline applied at startMonitoring | Integration (boundary) |
| IT-BR1.10 | BR1.10 | CameraAuthorization lifecycle: GRANTED→GRANTED self-loop, NOT_DETERMINED→NOT_DETERMINED self-loop | Integration (rule) |
| IT-BR3.3 | BR3.3 | Calibration complete → setPhase(Monitoring) → U4 monitoring phase entered | Integration (phase transition) |
| IT-BR5.1/BR5.2 | BR5.1/BR5.2 | 5.0s continuous slouch → SlouchDetected → alert starts; posture improves → SlouchCleared → alert stops immediately | Integration (alert flow) |

## Test Data Management

- All test data constructed inline (U1 types, U2/U3/U4 contract types)
- No shared fixtures between tests
- Each integration test creates its own type instances

## Expected Coverage Targets

- Standard strategy: integration tests cover key boundaries (unit-to-unit contracts C-01–C-06)
- Line coverage floor: 80% (measured on full assembled project suite by Build and Test)
- Integration tests do not replace per-unit unit tests; they add cross-unit interaction coverage

## Known Limitations

- Tests cannot be executed in this environment (no Gradle/Kotlin toolchain)
- Integration test package and command to be defined when build configuration exists
