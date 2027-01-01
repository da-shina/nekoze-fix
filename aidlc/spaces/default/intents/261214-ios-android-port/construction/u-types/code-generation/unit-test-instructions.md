# Unit Test Instructions — Unit: u-types

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer.
- [nfr-requirements] NFR5 — Testing posture: test-after; NFR6 — Test framework: JUnit 5 for unit tests; no UI tests for MVP.
- [nfr-design] logical-components.md — single PostureTypes component, library kind.

## Test Framework Setup

- Test framework: JUnit 5 (Jupiter)
- Build tool: Gradle (Android Gradle Plugin)
- Source set: src/test/java/com/nekozefix/types/
- Production source set: src/main/java/com/nekozefix/types/
- Assertion library: JUnit 5 Assertions (org.junit.jupiter.api.Assertions)

## How to Run This Unit's Tests

Run from the workspace root:

```bash
./gradlew test --tests "com.nekozefix.types.*"
```

This command is scoped to the u-types unit only. It will not run tests for other units (U2, U3, U4).

## Expected Coverage Targets

- Line coverage floor: 80% (NFR5, mvp scope), measured by Build and Test on the full test suite of the assembled project
- This unit's tests should achieve 100% line coverage on the 12 entity classes (all are simple data classes/enums with no complex branching)

## Mocking/Stubbing Guidance

- No mocking frameworks needed — u-types entities are pure Kotlin stdlib data classes/enums with no dependencies
- No external dependencies (Kotlin stdlib only)
- No Android framework dependencies in tests (pure unit tests)

## Test Data Management

- All test data is constructed inline within each test method
- No shared fixtures between tests
- Each test creates its own entity instances with valid or invalid values as needed

## Test Files

| Test File | Tests | Coverage |
|-----------|-------|----------|
| SessionPhaseTest.kt | 4 | All enum values + phase transition validation |
| KeypointTest.kt | 5 | Valid coordinates + out-of-bounds + invalid confidence |
| PoseFrameTest.kt | 5 | Valid frame + empty keypoints when detected |
| PostureVerdictTest.kt | 4 | All verdict values |
| ReferenceVectorTest.kt | 4 | Valid vector + wrong array length |
| CalibrationProgressTest.kt | 4 | Within limit + exceeds 5.0s |
| SessionSnapshotTest.kt | 4 | Valid snapshot + null phase/verdict |
| CameraPositionTest.kt | 3 | All enum values |
| CameraAuthorizationTest.kt | 4 | All status values + invalid transitions |
| DetectionPresenceTest.kt | 2 | Both values |
| DisplayedPostureTest.kt | 3 | All verdict values |
| MotionUpdateFrequencyTest.kt | 4 | All frequencies + invalid value |

Total: approximately 48 unit tests

## Test Strategy

Test-after methodology (NFR5, team.md Testing Posture): implement entity classes first, then write and run unit tests for each layer.

## Note

- A coverage floor failure on this unit's tests alone does not fail the build — Build and Test checks the 80% line coverage floor on the full assembled project suite
- If this unit's test command exits non-zero only on the coverage threshold with every selected test passing, record that with this unit's test results; it is not a failed test
