<!-- INVARIANT: examples are single-line HTML comments so a fresh template parses to total=0 (MEMORY_EMPTY). Do NOT un-comment or split across lines. t100 guards this. -->
> This file is kept up to date automatically while the stage runs.

## Interpretations
2026-12-15T00:00:00Z — u3-monitoring は UI ユニット。NFR 設計は scalability/observability は service kind のみ（ui は対象外）。logical-components に UI 境界のみ記載。

## Deviations
<!-- none -->

## Tradeoffs
2026-12-15T00:00:00Z — セキュリティ設計は「on-device only / zero secrets」を徹底し、暗号化・認証・輸送層セキュリティは不要（ネットワークなしのため）。

## Open questions
<!-- none -->
