# Quality Gates — CI Pipeline (MVP)

## Source

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [test-strategy] Standard
- [coverage-floor] 80% line coverage (NFR5, team.md Testing Posture, mvp scope)
- [consumes] build-and-test: build-and-test-summary.md, test-results.md (Target Verification Matrix); code-generation: code-summary.md (all units)

## Quality Gate Definitions

| Gate | Criteria | Stage | Blocks |
|------|----------|-------|--------|
| Lint | Zero lint errors (ktlint / detekt) | Pre-build | Yes |
| Test coverage | >= 80% line coverage on full assembled suite; no coverage decrease | Post-test | Yes |
| Unit tests | All JUnit 5 unit tests pass across all 4 units | Post-test | Yes |
| Integration tests | Cross-unit contract boundaries C-01–C-06 pass | Post-integration | Yes |
| Manual approval | Tech lead + product owner sign-off | Pre-production | Yes |

## Gate Details

### Gate 1: Lint (pre-build)

- **Command**: `./gradlew lint`
- **Criteria**: Zero lint errors from ktlint and detekt.
- **Blocks**: Build and test stages cannot proceed if lint fails.

### Gate 2: Unit tests (post-test)

- **Command**: `./gradlew test`
- **Criteria**: All JUnit 5 unit tests pass for every unit:
  - u-types (~48–50 tests)
  - u1-launch-permission (~32 tests)
  - u2-calibration (~21 tests)
  - u3-monitoring (~18 tests)
- **Blocks**: Coverage gate and subsequent stages cannot proceed if any unit test fails.

### Gate 3: Test coverage (post-test)

- **Command**: `./gradlew jacocoTestReport`
- **Criteria**: >= 80% line coverage on the full assembled test suite; coverage must not decrease versus the previous green run.
- **Rationale**: NFR5 mandates an 80% line-coverage floor for mvp scope; CI execution before merge is required (team.md Testing Posture).
- **Blocks**: Pipeline promotion is blocked if coverage is below 80% or decreased.

### Gate 4: Integration tests (post-integration)

- **Command**: `./gradlew :app:testDebugUnitTest --tests "com.nekozefix.integration.*"` (to be defined when build configuration exists)
- **Criteria**: All cross-unit contract boundary tests pass (IT-C-01–C-06).
- **Blocks**: Pre-production release cannot proceed if integration tests fail.

### Gate 5: Manual approval (pre-production)

- **Approvers**: Tech lead + product owner.
- **Criteria**: Sign-off required before production release (Play Store production track).
- **Blocks**: Production deployment is blocked without both approvals.

## Target Verification Matrix (from Build and Test)

| Target ID | Verdict | Gate |
|-----------|---------|------|
| TVM-U1-TESTS (u-types) | Unverified (no Gradle/Kotlin toolchain) | Gate 2 |
| TVM-U2-TESTS (u1-launch-permission) | Unverified (no Gradle/Kotlin toolchain) | Gate 2 |
| TVM-U3-TESTS (u2-calibration) | Unverified (no Gradle/Kotlin toolchain) | Gate 2 |
| TVM-U4-TESTS (u3-monitoring) | Unverified (no Gradle/Kotlin toolchain) | Gate 2 |
| TVM-COVERAGE | Unverified (no test runner) | Gate 3 |
| TVM-CI | N/A (plan runs no CI Pipeline stage) | N/A |
| TVM-INTEGRATION | Unverified (no Gradle/Kotlin toolchain) | Gate 4 |

## Notes

- 本プロジェクトは完全に端末内処理であり、ネットワーク・バックエンド・データベースを持たない（team.md, project.md Mandated）。CI パイプラインは端末内（ローカル CI / プルリクエスト検証）として実行する。
- アーティファクトリポジトリは使用しない（Q4: なし）。
- ビルド・テスト環境（Gradle/Kotlin ツールチェイン）が未整備のため、すべてのゲートは現時点では `Unverified`。Android アプリケーションリポジトリにビルド設定が追加された時点で有効化する。
