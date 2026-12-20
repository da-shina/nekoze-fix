<!-- INVARIANT: examples are single-line HTML comments so a fresh template parses to total=0 (MEMORY_EMPTY). Do NOT un-comment or split across lines. t100 guards this. -->
> This file is kept up to date automatically while the stage runs.

## Interpretations
- 2026-12-14T09:18:00Z — u-types is a library unit with no runtime execution; NFR Design produces security-design.md (SEC1.1/SEC1.2 from NFR7), logical-components.md (single PostureTypes component), and traceability.json mapping SEC1.1/SEC1.2 to SD-SEC1.1/SD-SEC1.2.
- 2026-12-14T09:18:00Z — No performance/scalability/reliability/observability design needed for u-types (no runtime behavior).
- 2026-12-14T09:18:00Z — Single logical component: PostureTypes — universal type contract, leaf layer, no failure domain, no blast radius.

## Deviations
<!-- example: 2026-05-29T10:14:32Z — skipped the optional caching layer the stage prose suggested; the dataset is small enough that it adds risk -->

## Tradeoffs
- 2026-12-14T09:18:00Z — Chose to document NFR7 compliance (SEC1.1/SEC1.2) even though u-types has no runtime behavior, to explicitly record security design decisions for the type contract.

## Open questions
<!-- example: 2026-05-29T10:14:32Z — confirm the retention window with compliance before the next stage hardens the schema -->
