# Developer Code Scan Results

Repo: `NekozeFix-spec` (`/Users/cabos/GitHub/nekoze-fix/NekozeFix-spec/`)
Head commit: `3190cf67f09663527085c52fc1d1a2a3be268fe0`
Scan breadth: full rescan (whole repo)
Active intent: `ios-android-port` (scope: mvp, depth: Standard)

### Scan Coverage

**Analyzed deeply** (read and understood):
- `specs/overview.md` — system overview, layer model, components, data flow, NFRs
- `specs/api.md` — external interface contracts (API-01…API-15)
- `specs/data.md` — data model / dictionary (9 data boundaries, SettingsStore keys)
- `specs/behavior.md` — session phase flows, calibration, slouch gate, dim power
- `specs/modules/types.md` — Types module spec (14 REQs)
- `specs/modules/domain.md` — Domain module spec (12 REQs)
- `specs/modules/services.md` — Services module spec (12 REQs)
- `specs/modules/session.md` — Session module spec (14 REQs)
- `specs/modules/ui.md` — UI module spec (12 REQs)
- `specs/index.md` — SPEC-ID → path index (11 specs)
- `specs/cross-cutting.md` — horizontal concerns tracking (template only)
- `spec-extraction/00-ingestion/scope.md` — Phase 0 scope / exclusions
- `spec-extraction/00-ingestion/gate-config.env` — gate config (PURPOSE=maintenance, REBUILD_LAYER=off)
- `spec-extraction/00-ingestion/source-baseline.env` — baseline fingerprint (46 files, commit 99b19c1...)
- `spec-extraction/00-ingestion/source-baseline.files` — file inventory with hashes
- `spec-extraction/01-code-graph/code-graph.md` — node + edge registry (14 nodes)
- `spec-extraction/01-code-graph/enumeration.md` — independent source denominator
- `spec-extraction/01-code-graph/work-plan.md` — WP-01…WP-07, all complete
- `spec-extraction/01-code-graph/roadmap.md` — N/A (single capability)
- `spec-extraction/02-analysis/cross-cutting.md` — Phase 2 cross-cutting analysis
- `spec-extraction/03-audit/traceability.md` — Phase 4 traceability + reconciliation (100/100 captured)
- `AGENTS.md`, `CLAUDE.md`, `HOST.md` — repo operating rules
- `spec-extraction/AGENTS.md` — pipeline operating rules
- `spec-extraction/pipeline-procedure.md` — Phase 0-4 runtime contract

**Skimmed only** (directory granularity, not deep-read):
- `spec-extraction/02-analysis/wp01-entrypoint.md … wp07-ui.md` — category analysis work products
- `spec-extraction/01-code-graph/identifiers/*` — identifier lists (type, entrypoint, framework)
- `spec-extraction/03-audit/gate-results.md`, `gate-runs.tsv`, `gate-verdicts.tsv`, `density-ledger.tsv` — gate execution records
- `spec-extraction/03-audit/gates.sh`, `gate-snippets.sh` — gate implementation
- `spec-extraction/docs/decisions/decisions.md` — ADR decisions
- `spec-extraction/docs/knowledge/*` — pipeline, playbook, lessons-learned
- `spec-extraction/worklog/*` — session context, worklog

**Left out** (per code-analysis-guide.md "What to Skip"):
- `.git/` — version-control metadata
- `.claude/`, `.kiro/`, `.codex/`, `.cursor/`, `.opencode/`, `.aidlc/` — AI-DLC install directories (none present at repo root other than `.git`)
- No `node_modules/`, `build/`, `target/`, `dist/`, `.swiftpm/`, `DerivedData/`, `out/` present (no build outputs or dependency folders in this repo)
- `Assets.xcassets/*`, `Resources/usagi-to-kame.caf` — build/binary assets excluded from spec scope (per overview.md §2 scope exclusions)
- `Info.plist` — build configuration file (excluded from spec scope)
- `.DS_Store` — OS metadata

### Packages Found

| Package | Type | Language | Purpose |
|---------|------|----------|---------|
| NekozeFixApp | App entry point | Swift | `@main` app bootstrap |
| Types | Module | Swift | Protocols, value objects, enums (leaf contract layer) |
| Domain | Module | Swift | Posture analysis, calibration, timed gate (pure domain) |
| Services | Module | Swift | Camera, Vision, motion, rotation, audio (external boundaries) |
| Session | Module | Swift | Session state machine, power policy, settings |
| UI | Module | Swift | SwiftUI views (Splash, Permission, Calibration, Monitor, overlays) |

### Build System

- **Type**: None (this is a Markdown specification repository, not an application codebase)
- **Config Files**: None — no `Package.swift`, `.xcodeproj`, `Podfile`, `Cartfile`, `Makefile`, `build.yml`, `package.json`, `pom.xml`, `build.gradle`, etc.
- **Build Dependencies**: None — the analyzed app uses only Apple system frameworks (SwiftUI, AVFoundation, CoreMotion, Vision, QuartzCore, UIKit, Combine, Foundation), which ship with the iOS SDK and require no package manager.

### APIs Discovered

| API type | Location | Endpoints/methods count |
|----------|----------|-------------------------|
| External framework contracts | `specs/api.md` | 15 contracts (API-01…API-15) across AVFoundation, CoreMotion, Vision, QuartzCore, UIKit, Combine, Foundation |
| Internal layer contracts | `specs/modules/*` | 5 layers with one-way dependency; 3 protocol seams in Types |
| Settings persistence keys | `specs/data.md` §9 | 4 keys (slouchThresholdDegrees, slouchDistanceThresholdPercent, isMonitoringEnabled, cameraPosition) |

### Frameworks & Libraries

| Name | Version | Purpose |
|------|---------|---------|
| Swift / SwiftUI | iOS 17-based | App implementation, views, state |
| AVFoundation | iOS system | Camera session, sample buffer, preview layer, audio |
| CoreMotion | iOS system | Device gravity/motion |
| Vision | iOS system | Human body pose + face detection |
| QuartzCore | iOS system | Monotonic time (`CACurrentMediaTime`) |
| UIKit | iOS system | Screen brightness, preview bridging |
| Combine | iOS system | `@Published` change notification |
| Foundation | iOS system | `UserDefaults`, `Date`, `DispatchQueue`, `NSLock` |

### Test Coverage

- **Test Directories**: None
- **Test Frameworks**: None
- **Coverage Config**: None (absent)
- No test files exist in this spec repo; dynamic validation of the analyzed app's timing logic is marked `UNKNOWN[undecidable]`/`UNKNOWN[deferred]`.

### Code Quality Indicators

- **Linting**: None — no source to lint; no linter config present
- **CI/CD**: None — no CI configuration files present
- **Documentation**: High — `AGENTS.md`, `HOST.md`, `CLAUDE.md` entry points; 11 reverse-engineered specs with `path:line` traceability (122 citations across 20 source files); machine-generated `specs/source-index.md`; `verification: unverified` on all specs (independent Verify not yet performed)
- Reconciliation: 100 extracted rules, 100 captured, 0 `not_accounted_for`

### Technical Debt Signals

- No test suite for the analyzed app (core timing logic: 5.0s slouch, 5.0s calibration, 60s absence never dynamically validated)
- No build system, linter, or CI in this spec repo
- `verification: unverified` on all 11 specs; depth not guaranteed
- Quantitative SLA targets undefined (`UNKNOWN[deferred]`)
- Dynamic behaviors undecidable from static reading (KVO delivery thread, alert playback timing, brightness behavior)
- `PostureSessionManager` is a coupling concentration (67,457 bytes, central coordinator)
- Rebuild layer disabled (`REBUILD_LAYER=off`, `PURPOSE=maintenance`)

## Handoff Summary

- **Intent-relevant finding**: The iOS posture-correction app (NekozeFix) has been fully reverse-engineered into 11 traced Markdown specs with a strict one-way layered architecture (UI → Session → Services → Domain → Types), 8 Apple system framework boundaries, and no external package dependencies. This is the baseline for the ios-android-port intent (Android/iOS port). The most relevant artifact for the next stage is the complete component inventory and layer dependency model, which defines what must be ported.
- **Risks / follow-up**: No tests exist; dynamic validation of timing-critical logic is outstanding (undecidable/deferred). The repo contains no application code — only specs — so the next implementation stage must generate code from these specifications rather than reuse existing code. Rebuild layer is intentionally off (maintenance purpose per ADR-01); if the intent requires full rebuild specs, `REBUILD_LAYER` and `PURPOSE` must be revisited via ADR.
