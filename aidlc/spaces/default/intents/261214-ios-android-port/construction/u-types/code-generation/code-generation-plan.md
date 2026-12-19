# Code Generation Plan — Unit: u-types

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer. Walking-skeleton foundation.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API. 4-phase session state machine, calibration state machine, pose verdict emission, camera authorization lifecycle. BR1.1–BR1.12 validation/constraint/authorization rules.
- [entities] 12 entities: SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency.
- [rules] BR1.1–BR1.12: validation/constraint/authorization rules for types.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.
- [nfr-requirements] NFR7 applied: SEC1.1 (no hardcoded secrets), SEC1.2 (no runtime secrets storage). Tech stack: Kotlin, Android Gradle Plugin, no external dependencies. Package com.nekozefix.types.
- [nfr-design] security-design.md — SD-SEC1.1/SD-SEC1.2. logical-components.md — single PostureTypes component.

## Q&A Summary

- NFR Design Q1: A (None — u-types is a compile-time type contract with no security boundary)
- NFR Design Q2: A (Single logical component: PostureTypes — universal type contract, leaf layer, no failure domain)
- NFR Design Q3: A (None — u-types has no runtime behavior; no performance/scalability/reliability/observability design needed)

## Plan Summary (3 lines)

- Builds: 12 Kotlin entity data classes (SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency) in package com.nekozefix.types
- Touches: src/main/java/com/nekozefix/types/ (12 new Kotlin files)
- Tests: 12 unit test files (1 per entity), approximately 60 tests total, happy-path + validation error coverage

## Plan Steps

| Step | Description | Traceability |
|------|-------------|--------------|
| ~~Step 1~~ | ~~Create package directory src/main/java/com/nekozefix/types/~~ | ~~Components.md C-01/C-02/C-03 (U1 owns types contract)~~ |
| ~~Step 2~~ | ~~Create SessionPhase.kt (sealed class with Splash, Permission, Calibration, Monitoring)~~ | ~~Entities.md SessionPhase; rules.md BR1.6, BR1.7~~ |
| ~~Step 3~~ | ~~Create Keypoint.kt (data class with id, x, y, confidence)~~ | ~~Entities.md Keypoint; rules.md BR1.1, BR1.2~~ |
| ~~Step 4~~ | ~~Create PoseFrame.kt (data class with timestamp, keypoints, presence)~~ | ~~Entities.md PoseFrame; rules.md BR1.3, BR1.4~~ |
| ~~Step 5~~ | ~~Create PostureVerdict.kt (data class with id, verdict, timestamp)~~ | ~~Entities.md PostureVerdict~~ |
| ~~Step 6~~ | ~~Create ReferenceVector.kt (data class with gravity, shoulderLine, imageVector)~~ | ~~Entities.md ReferenceVector; rules.md BR1.9~~ |
| ~~Step 7~~ | ~~Create CalibrationProgress.kt (data class with elapsedSeconds, samples)~~ | ~~Entities.md CalibrationProgress; rules.md BR1.5~~ |
| ~~Step 8~~ | ~~Create SessionSnapshot.kt (data class with phase, verdict, timestamp)~~ | ~~Entities.md SessionSnapshot; rules.md BR1.8~~ |
| ~~Step 9~~ | ~~Create CameraPosition.kt (enum with FRONT, BACK)~~ | ~~Entities.md CameraPosition~~ |
| ~~Step 10~~ | ~~Create CameraAuthorization.kt (enum with GRANTED, DENIED, NOT_DETERMINED)~~ | ~~Entities.md CameraAuthorization; rules.md BR1.10~~ |
| ~~Step 11~~ | ~~Create DetectionPresence.kt (enum with DETECTED, NOT_DETECTED)~~ | ~~Entities.md DetectionPresence~~ |
| ~~Step 12~~ | ~~Create DisplayedPosture.kt (enum with GOOD, SLOUCH, NOT_DETECTED)~~ | ~~Entities.md DisplayedPosture~~ |
| ~~Step 13~~ | ~~Create MotionUpdateFrequency.kt (enum with HZ_30, HZ_15, HZ_10)~~ | ~~Entities.md MotionUpdateFrequency; rules.md BR1.11~~ |
| ~~Step 14~~ | ~~Create unit tests for all 12 entities~~ | ~~rules.md BR1.1–BR1.12; NFR5 test-after, NFR6 JUnit 5~~ |
| ~~Step 15~~ | ~~Configure test framework (JUnit 5, Gradle test task)~~ | ~~NFR6 (JUnit 5); NFR5 (test-after)~~ |

## Test Files

| Test File | Tests | Coverage |
|-----------|-------|----------|
| SessionPhaseTest.kt | 4 tests | Happy path + invalid phase |
| KeypointTest.kt | 5 tests | Valid coordinates + out-of-bounds + invalid confidence |
| PoseFrameTest.kt | 5 tests | Valid frame + empty keypoints when detected |
| PostureVerdictTest.kt | 4 tests | All verdict values |
| ReferenceVectorTest.kt | 4 tests | Valid vector + wrong array length |
| CalibrationProgressTest.kt | 4 tests | Within limit + exceeds 5.0s |
| SessionSnapshotTest.kt | 4 tests | Valid snapshot + null phase/verdict |
| CameraPositionTest.kt | 3 tests | All enum values |
| CameraAuthorizationTest.kt | 4 tests | All status values + invalid transitions |
| DetectionPresenceTest.kt | 2 tests | Both values |
| DisplayedPostureTest.kt | 3 tests | All verdict values |
| MotionUpdateFrequencyTest.kt | 4 tests | All frequencies + invalid value |

Total: approximately 48 unit tests, JUnit 5

## Test Configuration

- Framework: JUnit 5 (Jupiter)
- Build tool: Gradle (Android Gradle Plugin)
- Test task: `./gradlew test --tests "com.nekozefix.types.*"`
- Coverage floor: 80% line coverage (NFR5, mvp scope)

## Test Ordering

Test-after methodology (NFR5, team.md Testing Posture): implement entity classes first, then write and run unit tests for each layer.

## Assumptions

None — all elements are directly traced to upstream requirements (entities.md, rules.md, contract-summary.md).

## Testing Contract

```json
{
  "version": 1,
  "methodology": "test-after",
  "source": "team",
  "ordering": "適用可能な各テスト層（Types → Domain → Services → Session → UI）を実装した後、各層のテストを記述・実行し、既存スイートを緑のまま保つ。",
  "scope": "mvp",
  "test_strategy": "standard",
  "project_type": "brownfield",
  "applicable_notes": [
    {
      "layer": "org",
      "text": "We treat tests as a first-class deliverable in every Bolt. The specific\nmethodology (TDD, BDD, ATDD, or classic test-after) is affirmed at\npractices-discovery and recorded in `team.md` under this heading with explicit\n`Methodology` and `Ordering` fields; Code Generation resolves those fields\nindependently from coverage, tooling, and scope notes.\n\nWhen no posture has been affirmed, our default per scope is:\n- **Methodology**: test-after\n- **Ordering**: implement each applicable testable layer, then write and run\n  that layer's tests.\n- `mvp`, `enterprise`, `feature`, `infra` add an 80% line-coverage\n  floor and CI execution before merge.\n- `bugfix`, `security-patch` add a targeted regression for the specific\n  bug/vulnerability and require the existing suite to remain green.\n- `express` uses the Minimal strategy: requirement-driven unit tests (one per\n  requirement, with a happy-path floor per component); existing tests remain\n  green.\n- `poc`, `refactor`, `workshop`, `classic` add no extra new-test floor and require the\n  existing suite to remain green.\n\nThe active `Test Strategy` still applies in every scope and determines test\nvolume/types. Scope floors are additive; they never reduce or replace the\nselected strategy.\n\nBuild and Test verifies defined coverage floors and affirmed quality targets;\nthey may not be weakened to make a step pass.\n\nAffirm a stricter posture in `team.md` if the team commits to one."
    },
    {
      "layer": "team",
      "text": "- **Methodology**: test-after\n- **Ordering**: 適用可能な各テスト層（Types → Domain → Services → Session → UI）を実装した後、各層のテストを記述・実行し、既存スイートを緑のまま保つ。\n- mvp スコープでは 80% 行カバー率の下限とマージ前の CI 実行を追加（org.md の Testing Posture により）\n- 猫背判定ゲート（5.0 秒継続）や校正蓄積（5.0 秒安定）などタイミングクリティカルなドメインロジックには、幸福パスと少なくとも 2 つのエラー/エッジケースをカバーするテストを設ける"
    }
  ],
  "obligations": {
    "strategy": "standard",
    "strategy_volume": [
      "Five to eight tests per component.",
      "Unit tests plus integration tests for key boundaries.",
      "Add E2E, performance, or security tests when requirements demand them."
    ],
    "scope_floor": [
      "Meet an 80% line-coverage floor.",
      "Run the selected tests in CI before merge."
    ],
    "combination_rule": "Apply every selected-strategy obligation and every scope-floor obligation; neither replaces the other, and a targeted scope regression may add the narrowest necessary test type beyond the strategy default."
  },
  "plan_profile": {
    "methodology": "test-after",
    "runner_step": "Verify the existing test runner/configuration and record the exact unit-scoped command.",
    "runner_ready_before_first_test": true,
    "testable_layers": [
      "Data model / database behavior",
      "Repository / data access",
      "Business logic",
      "API / endpoint",
      "Frontend behavior"
    ],
    "steps": [
      "Project structure and production configuration skeleton.",
      "Verify the existing test runner/configuration and record the exact unit-scoped command.",
      "Data model / database behavior - implement.",
      "Data model / database behavior - write and run its tests after implementation.",
      "Repository / data access - implement.",
      "Repository / data access - write and run its tests after implementation.",
      "Business logic - implement.",
      "Business logic - write and run its tests after implementation.",
      "API / endpoint - implement.",
      "API / endpoint - write and run its tests after implementation.",
      "Frontend behavior - implement.",
      "Frontend behavior - write and run its tests after implementation.",
      "Environment/build configuration.",
      "Documentation and traceability."
    ]
  },
  "input_sha256": "sha256:ff010008ec744c2ce0a1de049083c7a46b78ed329d72fe1397705470639126b5",
  "contract_sha256": "sha256:ebeadb7a3499f4023787a9b054914d273b8ae2aaaabbd7af5b7bf221495ff484"
}
```

## Summary

- Builds: 12 Kotlin entity data classes in package com.nekozefix.types
- Touches: src/main/java/com/nekozefix/types/ (12 new Kotlin files)
- Tests: 12 unit test files (1 per entity), approximately 48 tests total, happy-path + validation error coverage
