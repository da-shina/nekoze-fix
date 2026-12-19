# Code Structure — NekozeFix

## Repository Nature

This is a **specification/documentation repository**, not an application codebase. It contains reverse-engineered Markdown specifications of an iOS Swift app plus the extraction pipeline assets that produced them. There is no buildable application code, no package manager manifest, no test suite, and no CI configuration within this repo.

The original application source (23 Swift files) lives outside this repo at `/Users/cabos/GitHub/nekoze-fix/NekozeFix` and is reference-only (not copied into this repo).

## Directory Layout

```
NekozeFix-spec/
├── AGENTS.md                  # Repo entry point / operating rules
├── CLAUDE.md                  # Pointer to AGENTS.md
├── HOST.md                    # Host-specific harness rules
├── .gitattributes
├── .gitignore
├── specs/                     # Reverse-engineered specifications (the deliverables)
│   ├── AGENTS.md
│   ├── index.md               # SPEC-ID → file path index (11 specs)
│   ├── api.md                 # SPEC-api-01 — external interface contracts
│   ├── behavior.md            # SPEC-behavior-01 — state/behavior flows
│   ├── cross-cutting.md       # Horizontal concerns tracking (template only)
│   ├── data.md                # SPEC-data-01 — data model / dictionary
│   ├── overview.md            # SPEC-overview-01 — system overview
│   ├── modules/
│   │   ├── _template.md
│   │   ├── domain.md          # SPEC-mod-domain-01
│   │   ├── services.md        # SPEC-mod-services-01
│   │   ├── session.md         # SPEC-mod-session-01
│   │   ├── types.md           # SPEC-mod-types-01
│   │   └── ui.md              # SPEC-mod-ui-01
│   └── rebuild/
│       ├── _capability-template.md
│       ├── _job-spec-template.md
│       ├── _nonfunctional-template.md
│       ├── _report-spec-template.md
│       ├── _screen-map-template.md
│       └── _template.md
├── spec-extraction/           # Extraction pipeline assets & records
│   ├── AGENTS.md              # Pipeline operating rules
│   ├── pipeline-procedure.md  # Phase 0-4 runtime contract (1549 lines)
│   ├── 00-ingestion/          # Phase 0: ingestion / scope
│   │   ├── gate-config.env
│   │   ├── references.md
│   │   ├── scope.md
│   │   ├── source-baseline.env
│   │   └── source-baseline.files (46 files, fingerprinted)
│   ├── 01-code-graph/         # Phase 1: code graph
│   │   ├── code-graph.md      # node + edge registry (14 nodes)
│   │   ├── enumeration.md     # independent source denominator
│   │   ├── roadmap.md         # N/A (single capability)
│   │   ├── work-plan.md       # WP-01..WP-07, all complete
│   │   ├── identifiers/       # entrypoint.txt, framework.txt, type.txt, type.excluded
│   │   └── ...enum/type files
│   ├── 02-analysis/           # Phase 2: category analysis
│   │   ├── _template.md
│   │   ├── cross-cutting.md
│   │   └── wp01-entrypoint.md .. wp07-ui.md
│   ├── 03-audit/              # Phase 4: audit
│   │   ├── claude-verify-check.sh
│   │   ├── density-ledger.tsv
│   │   ├── gate-details.log
│   │   ├── gate-results.md
│   │   ├── gate-runs.tsv
│   │   ├── gate-snippets.sh
│   │   ├── gate-verdicts.tsv
│   │   ├── gates.sh
│   │   ├── observed-anomalies.md
│   │   ├── rebuild-readiness.md
│   │   └── traceability.md
│   ├── docs/
│   │   ├── decisions/decisions.md
│   │   └── knowledge/ (FRAMEWORK-VERSION, HOST-APPLIED, lessons-learned.md, pipeline.md, playbook.md)
│   ├── pipeline-procedure.md
│   ├── procedures/rebuild-layer.md
│   └── worklog/               # session-context.md, worklog.md, templates
└── .DS_Store
```

## File Classification

| File/Directory | Type | Classification | Purpose |
|----------------|------|----------------|---------|
| `specs/overview.md` | Markdown spec | Deliverable | System overview (ISO 29148 §1-§2) |
| `specs/api.md` | Markdown spec | Deliverable | External interface contracts |
| `specs/data.md` | Markdown spec | Deliverable | Data model / dictionary |
| `specs/behavior.md` | Markdown spec | Deliverable | Behavior / state flows |
| `specs/modules/*.md` (6 files) | Markdown spec | Deliverable | Per-module specs (Types, Domain, Services, Session, UI + template) |
| `specs/rebuild/_*.md` (6 files) | Markdown template | Deliverable | Rebuild-layer templates (unused — REBUILD_LAYER=off) |
| `specs/index.md` | Markdown index | Deliverable | SPEC-ID → path index |
| `specs/cross-cutting.md` | Markdown spec | Deliverable | Horizontal concerns tracking |
| `spec-extraction/*` | Various | Work asset | Extraction pipeline inputs/records/outputs |
| `*.env`, `*.files`, `*.tsv`, `*.log`, `*.sh` | Config/data | Work asset | Gate config, baseline fingerprints, audit logs |
| `*.md` under `spec-extraction/docs/` | Markdown | Work asset | Decisions (ADR), knowledge (pipeline, playbook, lessons) |

## Code Patterns Observed (from specs)

The analyzed app followed these Swift patterns (documented, not present as code in this repo):

- **Value objects & enums** in `Types/PostureTypes.swift` — 39 types total, 17 with business logic individually analyzed, 22 pure data types intentionally not individualized.
- **`@MainActor` state machine** — `PostureSessionManager` serializes all state transitions; `setPhase` is the sole write path.
- **Protocol seams** in Types — `VideoRotationConnection`, `DeviceRotationServiceProtocol`, `FaceFallbackGating` allow test fakes.
- **Two-queue camera architecture** — `sessionQueue` (control) and `detectionQueue` (Vision inference) separated; `alwaysDiscardsLateVideoFrames = true`.
- **3-stage reference vector resolution** — gravity → shoulderLine → imageVertical; gravity only applies (θ−90°) rotation.
- **Timed condition gate** — fires once after `requiredDuration` of continuous condition, resets immediately on false.
- **Settings via UserDefaults** — 4 persisted items with range validation and legacy-key migration.

## Code Quality Indicators (from specs)

- All spec articles carry `path:line` traceability to the original source (122 citations across 11 specs, 20 source files).
- Reconciliation: 100 extracted rules, 100 captured, 0 not_accounted_for.
- Every spec article has a `Verification` section stating inspection method and marking dynamic behaviors as `UNKNOWN[undecidable]`/`UNKNOWN[deferred]`.
- Verification status is `verification: unverified` across all specs (independent Verify not yet performed).

## Left Out (per "What to Skip")

No AI-DLC install directories, build outputs, dependency folders, or IDE caches were opened. The repo contains no such folders at top level other than `.git/` (skipped). The `spec-extraction/` pipeline assets were read for context but the analyzed application source itself is **not present** in this repo (reference path only).
