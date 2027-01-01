# Unit Test Instructions — u3-monitoring (MVP)

## Test Framework Setup

- Framework: JUnit 5 (NFR6)
- No UI tests for MVP (NFR6)
- Assertion library: JUnit 5 assertions (`org.junit.jupiter.api.Assertions`)
- Mocking: none required — AlertPlayer and MonitorView are tested via behavior assertions; no Android framework mocking beyond what the test runner provides

## How to Run This Unit's Tests

Run from the workspace root. Exact unit-scoped command (no project-wide `npm test`/`gradle test`):

```
# Unit-scoped: compile and run only u3-monitoring monitoring tests
./gradlew :app:testDebugUnitTest --tests "com.nekozefix.monitoring.*"
```

This command must be runnable before the first test-first cycle. It targets only the u3-monitoring test package; it does not rerun other units' suites.

## Expected Coverage Targets

- Line coverage floor: 80% (mvp scope floor, NFR5)
- Build and Test checks this floor on the full assembled test suite, not on this unit's run alone
- A unit-scoped run that exits non-zero only on the coverage threshold (with every selected test passing) is not a failed test; record it with this unit's test results

## Mocking/Stubbing Guidance

- AlertPlayer tests use a fake MediaPlayer or verify behavior via state assertions; no Android framework mocking beyond what the test runner provides
- MonitorView tests use a fake AlertPlayer or verify behavior via `data-testid` and state assertions; no Android framework mocking beyond what the test runner provides
- U2's SessionController (C-05) is not mocked in u3-monitoring tests; the integration step records the call contract, not a mock expectation

## Test Data Management

- PostureVerdict: constructed from U1 types (`com.nekozefix.types`) per C-03
- PostureEvent: VerdictReceived / SlouchDetected / SlouchCleared per C-05
- CalibrationBaseline: constructed from U1 types (`com.nekozefix.types.ReferenceVector`) per C-06
- Time: use injectable `nowMs` parameter for deterministic timing tests

## Components and Test Counts

| Component | Test kind | Tests | Coverage |
|-----------|-----------|-------|----------|
| AlertPlayer | Unit (JUnit 5) | 5–8 (happy path + 2+ error/edge) | 80% floor |
| MonitorView | Unit (JUnit 5) | 5–8 (happy path + 2+ error/edge) | 80% floor |
| UI sub-components | Unit (JUnit 5) | 5–8 (happy path + 2+ error/edge) | 80% floor |

Total: approximately 15–24 JUnit 5 unit tests.

## Deviations from Plan

None at plan time. Deviations, if any, are recorded in `code-summary.md` after generation.
