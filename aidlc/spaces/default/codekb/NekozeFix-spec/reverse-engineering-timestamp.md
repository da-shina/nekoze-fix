# Reverse Engineering Timestamp — NekozeFix

## Run Record

- Date: 2026-12-14
- Commit: 3190cf67f09663527085c52fc1d1a2a3be268fe0
- Source repository: iOS NekozeFix app repository (SwiftUI source, analyzed externally; cross-referenced in `business-overview.md` as analysis cross-section commit)
- Note: `specs/` and `spec-extraction/` paths referenced in this file belong to the source analysis repository, not this port repository. Analysis results were reverse-engineered into Markdown under `aidlc/spaces/default/codekb/NekozeFix-spec/`.

## Scope of Analysis

```yaml
scope_version: 1
kind: partial
intent: ios-android-port
fingerprint: 35f7e9a076e2a2937fb2f36027e10d1222a0bfa9
analyzed:
  paths:
    - specs/
    - spec-extraction/00-ingestion/
    - spec-extraction/01-code-graph/
    - spec-extraction/02-analysis/cross-cutting.md
    - spec-extraction/03-audit/traceability.md
    - AGENTS.md
    - CLAUDE.md
    - HOST.md
    - spec-extraction/AGENTS.md
    - spec-extraction/pipeline-procedure.md
  components:
    - NekozeFixApp
    - Types
    - Domain
    - Services
    - Session
    - UI
shallow:
  paths:
    - spec-extraction/02-analysis/wp01-entrypoint.md
    - spec-extraction/02-analysis/wp02-frameworks.md
    - spec-extraction/02-analysis/wp03-types.md
    - spec-extraction/02-analysis/wp04-domain.md
    - spec-extraction/02-analysis/wp05-services.md
    - spec-extraction/02-analysis/wp06-session.md
    - spec-extraction/02-analysis/wp07-ui.md
    - spec-extraction/01-code-graph/enumeration.md
    - spec-extraction/01-code-graph/code-graph.md
    - spec-extraction/01-code-graph/work-plan.md
    - spec-extraction/01-code-graph/roadmap.md
    - spec-extraction/03-audit/gate-results.md
    - spec-extraction/03-audit/density-ledger.tsv
    - spec-extraction/03-audit/gates.sh
    - spec-extraction/docs/decisions/decisions.md
    - spec-extraction/docs/knowledge/pipeline.md
    - spec-extraction/docs/knowledge/playbook.md
    - spec-extraction/docs/knowledge/lessons-learned.md
    - spec-extraction/worklog/worklog.md
    - spec-extraction/worklog/session-context.md
```
