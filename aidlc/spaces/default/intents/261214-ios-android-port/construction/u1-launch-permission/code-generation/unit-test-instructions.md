# Unit Test Instructions — Unit: u1-launch-permission

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment.
- [testing-contract] Test-after methodology (NFR5, team.md Testing Posture); Standard strategy; 5-8 tests per component; happy-path + error/edge coverage; 80% line coverage floor.
- [framework] JUnit 5 (Jupiter), Gradle (Android Gradle Plugin).

## Test Framework Setup

- JUnit 5 (Jupiter) is the test framework (NFR6).
- Tests are written in Kotlin under `src/test/java/com/nekozefix/`.
- No mocking framework needed — u1-launch-permission components are pure Kotlin with in-process dependencies (types from U1 consumed per contract C-01).
- Test configuration: standard JUnit 5 Gradle test task; no additional configuration files needed.

## How to Run This Unit's Tests

Run from the workspace root:

```
./gradlew test --tests "com.nekozefix.ui.*" --tests "com.nekozefix.domain.*"
```

This command is scoped to this unit only (ui and domain packages). It does not run the whole project suite — Build and Test executes every unit's commands separately.

## Expected Coverage Targets

- 80% line coverage floor (NFR5, mvp scope) — checked by Build and Test on the full test suite of the assembled project, not on this unit's run alone.
- Approximately 32 tests total across 4 test files (8 tests per component).
- Happy-path + error/edge coverage per component per Standard strategy and team Testing Posture.

## Mocking/Stubbing Guidance

- No mocking needed — all components are pure Kotlin with in-process dependencies.
- Types (SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot) are consumed from U1 per contract C-01; use real instances in tests.
- Camera permission state is Android system-managed; tests verify the app's reaction to each CameraAuthorization status (BR2.4/BR2.5/BR2.6) without mocking Android APIs.

## Test Data Management

- All test data is constructed inline in test methods (no external fixtures).
- SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot instances are created directly in tests.

## Notes

- Test-after methodology: implement components first, then write and run unit tests.
- A coverage threshold failure on this unit's run with every selected test passing is not a failed test — Build and Test checks the floor on the full suite.
- All run commands exit non-zero only on the coverage floor threshold; no step after such a command depends on the threshold exit.
