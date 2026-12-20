# Code Generation Plan — u3-monitoring (MVP)

## Summary

- Builds: MonitorView, AlertPlayer integration, UI components (PostureIndicator, ThresholdSlider, ControlButtons, DimOverlay, AlertStateBanner) for the monitoring & alert flow unit u3-monitoring
- Touches: src/main/java/com/nekozefix/monitoring/MonitorView.kt, AlertPlayer.kt and UI component files + their JUnit 5 test files
- Tests: JUnit 5 unit tests — happy path plus 2+ error/edge cases per component; 80% line coverage floor

## Sources

- Functional design: `construction/u3-monitoring/functional-design/functional-spec.md` (FR4, FR4.1, FR4.2, FR5, FR5.1, FR5.2, FR5.3)
- Frontend design: `construction/u3-monitoring/functional-design/frontend-components.md`
- Contract C-03: `inception/contract-design/contract-summary.md` — PostureVerdict, MotionUpdateFrequency from U1 (`com.nekozefix.types`)
- Contract C-05: `inception/contract-design/contract-summary.md` — PostureEvent, SessionController from U2 (`com.nekozefix.session`)
- Contract C-06: `inception/contract-design/contract-summary.md` — CalibrationBaseline from U3 (`com.nekozefix.calibration`)
- NFR design: `construction/u3-monitoring/nfr-design/` (performance, security, logical-components)
- Unit definition: `inception/units-generation/unit-of-work.md` — U4 (u3-monitoring, ui), depends on U1, U2, U3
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

Step 2 — Business logic: implement AlertPlayer (MediaPlayer looping alert playback).
- Start/stop alert loop on slouch gate events via C-05 SessionController.startAlertLoop/stopAlertLoop.
- MediaPlayer looping playback of raw resource (MP3/WAV/OGG); loops continuously while active (FR5.3).
- Handles SessionError gracefully per C-05 error-path policy (no retry, log only, no crash).

Step 3 — Frontend behavior: implement MonitorView (monitoring screen).
- Posture indicator (good/slouch/not-detected), 5.0s timer, threshold sliders (deferred to post-MVP), control buttons, dim overlay.
- `data-testid` on interactive UI elements for test automation.
- Depends on AlertPlayer; receives posture verdict and alert state via C-05.

Step 4 — Frontend behavior: implement UI sub-components (PostureIndicator, ControlButtons, DimOverlay, AlertStateBanner).
- Renders verdict with color coding; tap start/stop/reset; shows alert active state; dims overlay during prolonged absence.

Step 5 — Integration: wire MonitorView/AlertPlayer to U2's PostureSessionManager via C-05.
- `onPostureEvent(PostureEvent.VerdictReceived)` updates verdict display.
- `SlouchDetected` → startAlertLoop; `SlouchCleared` → stopAlertLoop (BR5.1, BR5.2).
- Error handling (CameraUnavailable, SessionNotInitialized) per C-05 policy.

Step 6 — Business logic: write and run AlertPlayer tests (JUnit 5).
- Happy path: alert starts on SlouchDetected, stops on SlouchCleared.
- Error/edge cases: start failure, stop failure, SessionError propagation.

Step 7 — Frontend behavior: write and run MonitorView tests (JUnit 5).
- Happy path: verdict display updates on posture change; alert banner shows active state.
- Error/edge cases: camera unavailable, session not initialized, calibration incomplete (monitoring not entered).

Step 8 — Environment/build configuration and documentation.
- Confirm minSdk 26 / targetSdk 34, ktlint/detekt configuration, no hardcoded secrets (project.md Forbidden).
- Record test command and coverage target (80%) in `unit-test-instructions.md`.

## Assumptions

- Test execution: this stage environment has no Gradle/Kotlin build configuration (build.gradle / settings.gradle), so the unit-scoped test command `./gradlew :app:testDebugUnitTest --tests "com.nekozefix.monitoring.*"` cannot run here. Test execution and 80% line-coverage measurement must be performed when the Android project configuration exists (Build and Test stage). This is an environment precondition, not a plan deviation.
