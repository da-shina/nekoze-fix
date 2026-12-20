<!-- INVARIANT: examples are single-line HTML comments so a fresh template parses to total=0 (MEMORY_EMPTY). Do NOT un-comment or split across lines. t100 guards this. -->
> This file is kept up to date automatically while the stage runs.

## Interpretations
2026-12-15T00:00:00Z — u2-calibration は UI ユニット。code-generation は test-after / standard 戦略。DB/ネットワークなし（NFR1）なので data model/repository/endpoint 層は対象外。CalibrationLogic/TimedConditionGate（ビジネスロジック）と CalibrationView（フロントエンド行動）を実装・テスト。

## Deviations
<!-- none -->

## Tradeoffs
2026-12-15T00:00:00Z — spec repo は Markdown only（Android ビルドシステム/テスト/CI なし）。Kotlin 実装コードはワークスペースルートではなくアプリリポジトリに出す（この spec リポジトリには生成しない）。計画・テスト指示・サマリ・トレーサビリティは record dir に生成。

## Open questions
<!-- none -->
