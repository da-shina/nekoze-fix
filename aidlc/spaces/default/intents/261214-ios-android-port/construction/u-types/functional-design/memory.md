<!-- INVARIANT: examples are single-line HTML comments so a fresh template parses to total=0 (MEMORY_EMPTY). Do NOT un-comment or split across lines. t100 guards this. -->
> This file is kept up to date automatically while the stage runs.

## Interpretations
- 2026-12-14T07:41:34Z — u-types is a library unit with zero dependencies; all 12 PostureTypes entities captured as pure data contracts with no behavior; domain purity enforced (no Services references).
- 2026-12-14T07:41:34Z — Q2 answered Yes to add validation rules BR1.1–BR1.12 even though u-types has no business logic; these are data-validation rules owned by the types contract.
- 2026-12-14T07:41:34Z — Q3 answered No to skip frontend-components.md because u-types is library kind (frontend-components produces_kinds: [ui] only).

## Deviations
<!-- example: 2026-05-29T10:14:32Z — skipped the optional caching layer the stage prose suggested; the dataset is small enough that it adds risk -->

## Tradeoffs
- 2026-12-14T07:41:34Z — Chose to capture all 12 entities with full attributes/constraints rather than only core domain entities, because u-types is the universal contract and every other Unit imports from it.

## Open questions
<!-- example: 2026-05-29T10:14:32Z — confirm the retention window with compliance before the next stage hardens the schema -->
