# Code Generation Plan — Unit: u1-launch-permission

## Summary

- Builds: RootView, SplashView, PermissionView UI components; PostureSessionManager session state machine; Camera permission lifecycle; PostureAnalyzer domain logic — end-to-end walking-skeleton slice (launch → splash → permission → posture judgment).
- Touches: `src/main/java/com/nekozefix/ui/` (RootView, SplashView, PermissionView), `src/main/java/com/nekozefix/session/PostureSessionManager.kt`, `src/main/java/com/nekozefix/camera/CameraPermissionManager.kt`, `src/main/java/com/nekozefix/domain/PostureAnalyzer.kt`, plus 4 unit test files under `src/test/java/com/nekozefix/`.
- Tests: 4 unit test files (RootViewTest, SplashViewTest, PermissionViewTest, PostureAnalyzerTest), approximately 32 tests total (8 per component per Standard strategy), happy-path + error/edge coverage.

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment. Walking-skeleton slice: end-to-end launch → splash → permission → posture judgment.
- [functional-design] construction/u1-launch-permission/functional-design/functional-spec.md — session phase state machine (Splash → Permission → Calibration → Monitoring), camera permission lifecycle, background/foreground resume, PostureAnalyzer domain logic.
- [rules] construction/u1-launch-permission/functional-design/rules.md — BR2.1–BR2.10.
- [entities] construction/u1-launch-permission/functional-design/entities.md — SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot (U1-owned, consumed per C-01), PermissionFlow, ViewTransition (unit-local).
- [contract-summary] inception/contract-design/contract-summary.md — C-01: U1 owns type definitions contract; U2 consumes all types from U1.
- [performance-design] construction/u1-launch-permission/nfr-design/performance-design.md — launch < 500ms; permission callback < 2s; setPhase < 16ms; PostureAnalyzer verdict < 33ms; view switch < 100ms; test suite < 60s.
- [security-design] construction/u1-launch-permission/nfr-design/security-design.md — SEC1.1 no hardcoded secrets; SEC1.2 no runtime secrets storage.
- [tech-stack-decisions] construction/u1-launch-permission/nfr-design/tech-stack-decisions.md — Kotlin, Gradle, CameraX, ML Kit, JUnit 5, minSdk 26/targetSdk 34, MediaPlayer.
- [unit-of-work] inception/units-generation/unit-of-work.md — U2 depends on U1 (u-types); imports all type definitions from U1.
- [unit-of-work-story-map] inception/units-generation/unit-of-work-story-map.md — U2 covers FR1, FR1.1, FR1.2, FR2, FR2.1, FR2.2, FR2.3, FR2.4, FR6, FR6.1, FR6.2.
- [requirements] inception/requirements-analysis/requirements.md — FR1–FR6, NFR1–NFR9.

## Plan Steps

| Step | Description | Traceability |
|------|-------------|--------------|
| Step 1 | Create `src/main/java/com/nekozefix/ui/RootView.kt` — phase-based view switching, background/foreground lifecycle | FR1.1, FR1.2, FR6.1, FR6.2; BR2.1, BR2.2, BR2.9, BR2.10; functional-spec Use Case: App Launch and Phase Navigation; Use Case: Background/Foreground Resume |
| Step 2 | Create `src/main/java/com/nekozefix/ui/SplashView.kt` — idle-phase screen with Start calibration button | FR1.1; functional-spec Use Case: App Launch and Phase Navigation |
| Step 3 | Create `src/main/java/com/nekozefix/ui/PermissionView.kt` — camera permission request, denied → retry/settings, not-determined → wait/retry | FR2, FR2.1–FR2.4; BR2.3–BR2.6; functional-spec Use Case: Camera Permission Lifecycle |
| Step 4 | Create `src/main/java/com/nekozefix/session/PostureSessionManager.kt` — 4-phase session state machine; setPhase sole write path | FR1, FR1.1, FR1.2; BR2.7, BR2.8; functional-spec Session Phase State Machine |
| Step 5 | Create `src/main/java/com/nekozefix/camera/CameraPermissionManager.kt` — camera permission request lifecycle via CameraX | FR2.1; BR2.3; functional-spec Camera Permission Lifecycle |
| Step 6 | Create `src/main/java/com/nekozefix/domain/PostureAnalyzer.kt` — pure domain posture judgment; near-side selection, shoulder-ear angle, forward-protrusion distance | functional-spec Domain Logic: PostureAnalyzer; BR1.9 |
| Step 7 | Create `src/test/java/com/nekozefix/ui/RootViewTest.kt` — 8 tests: happy path + error/edge cases | FR1.1, FR1.2, FR6.1, FR6.2; Standard strategy 5-8 tests per component |
| Step 8 | Create `src/test/java/com/nekozefix/ui/SplashViewTest.kt` — 8 tests: happy path + error/edge cases | FR1.1; Standard strategy 5-8 tests per component |
| Step 9 | Create `src/test/java/com/nekozefix/ui/PermissionViewTest.kt` — 8 tests: happy path + error/edge cases | FR2, FR2.1–FR2.4; Standard strategy 5-8 tests per component |
| Step 10 | Create `src/test/java/com/nekozefix/domain/PostureAnalyzerTest.kt` — 8 tests: happy path + error/edge cases | functional-spec Domain Logic: PostureAnalyzer; Standard strategy 5-8 tests per component |
| Step 11 | Create `src/test/java/com/nekozefix/ui/RootViewTest.kt` configuration — JUnit 5 test runner setup | NFR6 (JUnit 5); NFR5 (80% line coverage floor) |
| Step 12 | Create `unit-test-instructions.md` — exact unit-scoped test command | NFR5, NFR6; Testing Contract |

## Test Configuration

- Framework: JUnit 5 (Jupiter)
- Build tool: Gradle (Android Gradle Plugin)
- Test command: `./gradlew test --tests "com.nekozefix.ui.*" --tests "com.nekozefix.domain.*"`
- Coverage floor: 80% line coverage (NFR5, mvp scope) — checked by Build and Test on the full suite
- Test-after methodology (NFR5, team.md Testing Posture): implement components first, then write and run unit tests

## Assumptions

None — all elements are directly traced to upstream requirements (functional-spec.md, rules.md, contract-summary.md, entities.md).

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
