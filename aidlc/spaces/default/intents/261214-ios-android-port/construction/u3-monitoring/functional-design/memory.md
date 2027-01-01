<!-- INVARIANT: examples are single-line HTML comments so a fresh template parses to total=0 (MEMORY_EMPTY). Do NOT un-comment or split across lines. t100 guards this. -->
> This file is kept up to date automatically while the stage runs.

## Interpretations
2026-12-15T00:00:00Z — u3-monitoring は UI ユニット。FR4（姿勢モニタリング）、FR5（猫背検知アラート）を実装。entities.md/rules.md は ui kind で produces_kinds に含まれないため生成しない。functional-spec.md と frontend-components.md（ui kind）を生成。

## Deviations
<!-- none -->

## Tradeoffs
2026-12-15T00:00:00Z — モニタリング画面は MonitorView（姿勢インジケータ、スローチゲート、アラート再生）を中心とし、PoseDetector/MotionService/AlertPlayer は U4 のサービス層から値渡しで受け取る（ADR-004 ドメイン純潔）。

## Open questions
<!-- none -->
