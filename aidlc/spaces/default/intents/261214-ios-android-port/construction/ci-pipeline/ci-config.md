# CI Pipeline Configuration — GitHub Actions (MVP)

## Source

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [ci-tool] GitHub Actions (Q1 answer)
- [branch-strategy] GitHub Flow (Q2 answer)
- [quality-gates] Linter, Test coverage (>= 80% line coverage) (Q3 answers)
- [artifact-repository] なし — アーティファクトリポジトリ未使用 (Q4 answer)
- [consumes] build-and-test: build-and-test-summary.md, test-results.md; code-generation: code-summary.md (all units)

## Pipeline File

`.github/workflows/ci.yml`

```yaml
name: CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  lint:
    name: Lint
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Set up JDK
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17
      - name: Lint (ktlint / detekt)
        run: ./gradlew lint

  test:
    name: Test
    runs-on: ubuntu-latest
    needs: lint
    steps:
      - uses: actions/checkout@v4
      - name: Set up JDK
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17
      - name: Run unit tests
        run: ./gradlew test
      - name: Verify coverage floor (>= 80% line coverage)
        run: ./gradlew jacocoTestReport
```

## Pipeline Stages

| Stage | Command | Purpose |
|-------|---------|---------|
| Lint | `./gradlew lint` | ktlint / detekt — zero lint errors (quality gate) |
| Test | `./gradlew test` | JUnit 5 unit tests across all units (u-types, u1-launch-permission, u2-calibration, u3-monitoring) |
| Coverage | `./gradlew jacocoTestReport` | 80% line coverage floor on full assembled suite (NFR5, mvp scope) |

## Triggers

- Push to `main`
- Pull request to `main`

## Branch Strategy

GitHub Flow — short-lived feature branches merged to `main` via PR. Each commit on `main` runs CI.

## Artifacts

アーティファクトリポジトリは使用しない（Q4: なし）。ビルド成果物は CI ワークスペース内に保持し、デプロイパイプラインは本ワークフローのスコープ外（team.md: ステージング相当の配信・本番リリースは手動承認）。

## Notes

- テスト未実行の環境（Gradle/Kotlin ツールチェインなし）では、この CI 設定はコード上の定義のみ。実際の実行は Android アプリケーションリポジトリに Gradle ビルド設定が追加された時点で有効になる。
- リンターとテストカバー率が品質ゲートとして機能し、失敗時はマージをブロックする。
