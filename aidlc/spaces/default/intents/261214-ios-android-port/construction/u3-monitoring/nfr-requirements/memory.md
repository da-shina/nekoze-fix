<!-- INVARIANT: examples are single-line HTML comments so a fresh template parses to total=0 (MEMORY_EMPTY). Do NOT un-comment or split across lines. t100 guards this. -->
> This file is kept up to date automatically while the stage runs.

## Interpretations
2026-12-15T00:00:00Z — u3-monitoring は UI ユニット。NFR 要件は NFR1–NFR9 から導出。scalability-requirements / observability-requirements は produces_kinds で [service] のみ（ui kind は対象外）のため生成しない。

## Deviations
<!-- none -->

## Tradeoffs
2026-12-15T00:00:00Z — 監視アラートは 5.0s 連続スローチゲートで MediaPlayer ループ再生。すべて端末内処理（NFR1 準拠）。

## Open questions
<!-- none -->
