# Unit Test Instructions — u2-calibration (MVP)

## Test Framework Setup

- Framework: JUnit 5 (NFR6)
- No UI tests for MVP (NFR6)
- Assertion library: JUnit 5 assertions (`org.junit.jupiter.api.Assertions`)
- Mocking: none required — CalibrationLogic and TimedConditionGate are pure domain logic with no external dependencies (ADR-004 domain purity)

## How to Run This Unit's Tests

Run from the workspace root. Exact unit-scoped command (no project-wide `npm test`/`gradle test`):

```
# Unit-scoped: compile and run only u2-calibration calibration tests
./gradlew :app:testDebugUnitTest --tests "com.nekozefix.calibration.*"
```

This command must be runnable before the first test-first cycle. It targets only the u2-calibration test package; it does not rerun other units' suites.

## Expected Coverage Targets

- Line coverage floor: 80% (mvp scope floor, NFR5)
- Build and Test checks this floor on the full assembled test suite, not on this unit's run alone
- A unit-scoped run that exits non-zero only on the coverage threshold (with every selected test passing) is not a failed test; record it with this unit's test results

## Mocking/Stubbing Guidance

- CalibrationLogic and TimedConditionGate take value inputs and return sealed results — no mocks needed
- CalibrationView tests use a fake CalibrationLogic/TimedConditionGate or verify behavior via `data-testid` and state assertions; no Android framework mocking beyond what the test runner provides
- U2's CalibrationListener (C-04) is not mocked in u2-calibration tests; the integration step records the call contract, not a mock expectation

## Test Data Management

- Posture samples: synthetic `Keypoint` lists with controlled confidence values
- Time: use `SystemClock.elapsedRealtime` equivalents or injectable `nowMs` parameter for deterministic timing tests
- CalibrationProgress/SessionSnapshot: constructed from U1 types (`com.nekozefix.types`) per C-02

## Components and Test Counts

| Component | Test kind | Tests | Coverage |
|-----------|-----------|-------|----------|
| CalibrationLogic | Unit (JUnit 5) | 5–8 (happy path + 2+ error/edge) | 80% floor |
| TimedConditionGate | Unit (JUnit 5) | 5–8 (happy path + 2+ error/edge) | 80% floor |
| CalibrationView | Unit (JUnit 5) | 5–8 (happy path + 2+ error/edge) | 80% floor |

Total: approximately 15–24 JUnit 5 unit tests.

## Deviations from Plan

None at plan time. Deviations, if any, are recorded in `code-summary.md` after generation.
