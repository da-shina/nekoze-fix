<!-- INVARIANT: examples are single-line HTML comments so a fresh template parses to total=0 (MEMORY_EMPTY). Do NOT un-comment or split across lines. t100 guards this. -->
> This file is kept up to date automatically while the stage runs.

## Interpretations
2026-12-15T00:00:00Z — u2-calibration は UI ユニット。NFR 設計は端末内完結（NFR1 準拠）、サーバー/DB なし。 scalability/observability は [service] kind のみだが、u2-calibration は UI なので対象外とし、logical-components に UI 境界のみ記載。

## Deviations
<!-- none -->

## Tradeoffs
2026-12-15T00:00:00Z — セキュリティ設計は「on-device only / zero secrets」を徹底し、暗号化・認証・輸送層セキュリティは不要（ネットワークなしのため）。

## Open questions
<!-- none -->
