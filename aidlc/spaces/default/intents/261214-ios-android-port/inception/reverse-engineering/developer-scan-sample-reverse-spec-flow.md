## Developer Code Scan Results

### Scan Coverage

**Analyzed deeply** (read and understood):
- README.md — product overview, quick start, purpose
- README_ja.md — Japanese version of README
- CLAUDE.md — host guidance, framework nature, single main command
- AGENTS.md.template — generated spec-repo rules, placeholders
- init.sh — main initialization script (full read)
- pipeline.md — GP-N generation pipeline regulations (full read)
- playbook.md — SB-N spec quality invariants (full read)
- docs/overview-for-business.md — business-facing explanation
- docs/overview-for-engineers.md — design ideas, output examples
- docs/how-it-works.md — workflow mechanics
- docs/release-notes.md — version history
- docs/authoring-playbook.md — how to write a new Playbook
- docs/designs/verifier-isolation.md — verifier isolation design
- hosts/README.md — AI tool support status
- templates/analysis.md.template, capability-spec.md.template, code-graph.md.template, cross-cutting.md.template, decisions.md.template, density-ledger.tsv, gates.sh, investigation.md.template, lessons-learned.md.template, observed-anomalies.md.template, pipeline-procedure.md.template, procedures/rebuild-layer.md, rebuild-readiness.md.template, references.md.template, roadmap.md.template, root-AGENTS.md.template, session-context.md.template, specs-AGENTS.md.template, subtask-plan.md.template, traceability.md.template, work-plan.md.template — generation templates
- dev/developing-the-framework.md — framework modification notes
- pipeline.md / playbook.md summary tables

**Skimmed only** (directory granularity, not deep-read):
- dev/*.md — backport, completion-run, host-adapter, kiro-session, verifier-column docs
- dev/*.py — kiro-approvals-extract.py, kiro-session-extract.py
- hosts/*/entry.md, profile.env, placement.sh, MEASURED.md, verify scripts
- hosts/*/agents/spec-verifier.md — verifier agent rules
- skills/*/SKILL.md — density-verify, spec-adversarial-audit skills
- playbooks/*/enumeration.md, practices.md, gate-snippets.sh, README.md, spec-appendix.md
- hosts/_template/*, hosts/_place-common.sh, hosts/_resolve.sh
- apply-host.sh, init.sh (cr*lf_guard re-read already covered)

**Left out** (per code-analysis-guide.md "What to Skip"):
- .git/ — git metadata
- Any build output, dependency folders, IDE caches: none exist in this repo (no build system, no dependencies)

### Packages Found
- No packages/modules found. This repository is a **framework** (reverse-spec-flow), not an application. It contains no language packages, modules, or libraries — only bash scripts and Markdown documentation/templates.

### Build System
- **Type**: None (no build system, no compile step)
- **Config Files**: .gitattributes, .gitignore (git config only)
- **Build Dependencies**: None — requires only `bash` and `git` (macOS/Linux; WSL on Windows)

### APIs Discovered
- No external/internal APIs discovered. The framework does not expose network APIs; it is a local CLI workflow driven by `init.sh` and bash scripts. `init.sh` is the sole entry point (a shell script, not a network service).

### Frameworks & Libraries
- Bash (POSIX shell) — runtime for init.sh, gates.sh, placement.sh, apply-host.sh, etc.
- git — version control for the generated spec repository
- Markdown — documentation/template format

### Test Coverage
- **Test Directories**: None
- **Test Frameworks**: None
- **Coverage Config**: Absent — no tests exist in this repository

### Code Quality Indicators
- **Linting**: None configured (no linter)
- **CI/CD**: None — no CI pipeline files
- **Documentation**: README.md (15.8K), README_ja.md (17.8K), docs/ directory (6 files), CLAUDE.md (host guidance), CONTRIBUTING.md — comprehensive but all in Japanese except README.md
- selftest.sh (1.2M) — a self-test script for validating framework changes

### Technical Debt Signals
- All documentation and most agent-facing docs are Japanese-only; README.md is the only English entry point (init.sh, docs/*, templates/*, AGENTS.md.template are Japanese)
- selftest.sh is large (1.2M bytes) and complex — heavy maintenance surface for framework changes
- No automated test suite exists; framework correctness relies on selftest.sh + gates.sh manual gate scripts
- pipleline.md / playbook.md use GP-N / SB-N numbered entry system with manual under-id risk (missing numbers held as stubs)

## Handoff Summary

- **Intent-relevant finding**: The target repo `sample-reverse-spec-flow` is a **specification-generation framework**, not an application — it produces specs from other source code via `init.sh` + templates. There is no build system, no dependency manifest, no test suite, and no API surface to reverse-engineer. The most relevant artifact for the ios-android-port intent is the framework's own structure (init.sh single entry point, Phase 0–4 pipeline, GP-2/SB-2 code-graph coverage discipline), which the architect should treat as the "application under analysis" rather than looking for app code that does not exist. Key files: `init.sh` (lines 1–1325), `pipeline.md`, `playbook.md`, `AGENTS.md.template`.
- **Risks / follow-up**: None — the repo is a self-contained framework with no external dependencies, secrets, or integration points to preserve. No code changes are required of this repo; the scan output feeds the architect's synthesis only.
