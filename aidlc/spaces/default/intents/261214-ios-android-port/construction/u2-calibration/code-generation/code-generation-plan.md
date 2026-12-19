# Code Generation Plan — u2-calibration (MVP)

## Summary

- Builds: CalibrationView, CalibrationLogic, TimedConditionGate (Kotlin, JUnit 5) for the calibration flow unit u2-calibration
- Touches: src/main/java/com/nekozefix/calibration/CalibrationView.kt, CalibrationLogic.kt, TimedConditionGate.kt and their JUnit 5 test files
- Tests: JUnit 5 unit tests — happy path plus 2+ error/edge cases per component; 80% line coverage floor

## Sources

- Functional design: `construction/u2-calibration/functional-design/functional-spec.md` (FR3.1–FR3.4, BR3.1–BR3.6)
- Contract C-02: `inception/contract-design/contract-summary.md` — CalibrationProgress, SessionSnapshot from U1 (`com.nekozefix.types`)
- Contract C-04: `inception/contract-design/contract-summary.md` — CalibrationListener/CalibrationResult from U2 (`com.nekozefix.session`)
- NFR design: `construction/u2-calibration/nfr-design/` (performance, security, reliability, observability)
- Unit definition: `inception/units-generation/unit-of-work.md` — U3 (u2-calibration, ui), depends on U1 and U2
- Requirements: `inception/requirements-analysis/requirements.md` (NFR1–NFR9)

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

## Plan Steps

Step 1 — Verify the existing test runner/configuration and record the exact unit-scoped command.
- Confirm JUnit 5 is available for this unit's test scope; record the exact unit-scoped test command in `unit-test-instructions.md`.

Step 2 — Business logic: implement CalibrationLogic (pure domain posture accumulation).
- Receive posture samples, accumulate stable samples with median ±5° stability check, apply 1.0s dropout tolerance, signal completion on 5.0s stable accumulation.
- No Services references; gravity/reference-vector passed by value (ADR-004 domain purity).

Step 3 — Business logic: implement TimedConditionGate (generic timed condition gate).
- Track continuous condition duration, fire once at requiredDuration (5.0s), reset when condition becomes false.
- Uses monotonic clock; exactly-once semantics.

Step 4 — Frontend behavior: implement CalibrationView (calibration screen).
- Camera preview, posture overlay, 5.0s timer display, tap Start/Pause/Resume, `isCalibrating` state, elapsedSeconds ≤ 5.0.
- `data-testid` on interactive UI elements for test automation.
- Depends on CalibrationLogic and TimedConditionGate; consumes CalibrationProgress/SessionSnapshot from U1 via C-02.

Step 5 — Integration: wire CalibrationLogic/TimedConditionGate to U2's CalibrationListener via C-04.
- `onCalibrationResult(Completed)` triggers U2's `setPhase` to transition Calibration → Monitoring (BR3.3).
- `Failed(Timeout|Unstable|Dropout|Cancelled)` handled without silent failure.

Step 6 — Business logic: write and run CalibrationLogic tests (JUnit 5).
- Happy path: 5.0s stable accumulation → Completed.
- Error/edge cases: timeout instability, dropout reset, median ±5° instability.

Step 7 — Business logic: write and run TimedConditionGate tests (JUnit 5).
- Happy path: fires once at required duration.
- Error/edge cases: reset on condition false, dropout gap tolerance.

Step 8 — Frontend behavior: write and run CalibrationView tests (JUnit 5).
- Happy path: start calibration, render within 500ms, elapsedSeconds progression.
- Error/edge cases: tap pause/resume mid-accumulation, denied camera permission path.

Step 9 — Environment/build configuration and documentation.
- Confirm minSdk 26 / targetSdk 34, ktlint/detekt configuration, no hardcoded secrets (project.md Forbidden).
- Record test command and coverage target (80%) in `unit-test-instructions.md`.

## Assumptions

None — every element above is requested by upstream artifacts (functional-spec, contract-summary C-02/C-04, NFR design).
