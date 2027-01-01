# Units Generation — Clarifying Questions

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [component-inventory] 21 Android components across 5 layers (DimPowerPolicy and SettingsStore excluded from MVP per ADR-008).
- [team-practices] Trunk-based GitHub Flow, test-after, 80% line coverage floor, Kotlin idiom, on-device-only processing. Construction Checkpoints enabled, Construction Execution serial unit-major. Walking Skeleton: Android 移植における最小の統合済みスライス（Types → Domain → Services → Session → UI が一貫して動作する一端）。
- [decisions] ADR-001 (5-layer one-way dependency), ADR-002 (single Session component), ADR-003 (single Types component), ADR-004 (domain purity), ADR-008/009 (MVP exclusions, intra-Session coordination via shared state).
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.

## Q1. Unit boundary strategy

How should the 21 components be grouped into Units (implementable work units)?

A. By layer — one Unit per layer (Types, Domain, Services, Session, UI): 5 coarse-grained Units
B. By feature — one Unit per end-to-end feature flow (launch, permission, calibration, monitoring): feature-sliced Units
C. By component — one Unit per component: 21 fine-grained Units
D. Hybrid — layer-based grouping with the first Unit as a walking-skeleton slice crossing all layers end to end

X. Other (please specify)

[Answer]: B

## Q2. Unit granularity preference

Should Units be coarse-grained (fewer, larger Units) or fine-grained (more, smaller Units)?

A. Coarse-grained — 3–5 Units, each owning a significant slice of the system
B. Fine-grained — 8–12 Units, each owning a narrow responsibility
C. One Unit per component (finest granularity)

X. Other (please specify)

[Answer]: A

## Q3. Dependency ordering preferences

The unit-of-work-dependency.md DAG describes topology only (Delivery Planning picks the economic build order). Should independent Units (no edge between them) be allowed to build in parallel?

A. Yes — Units with no dependency edge may be built in parallel in separate project copies
B. No — strict topological order only, one Unit at a time

X. Other (please specify)

[Answer]: A (Yes)

## Q4. Deployment model for MVP

The spec repo is Markdown-only; no build system, linter, tests, or CI within it. How should the MVP deployment model be treated in Units Generation?

A. Single monolithic deploy — all Units ship together as one Android app
B. Hybrid — library Units (Types, Domain) + ui Units (views) + packaging Unit (build config), shipped together
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q5. Walking Skeleton first Unit (skeleton-on)

team.md affirms skeleton-on: the first Unit must be the smallest working integrated slice where Types → Domain → Services → Session → UI all work end to end. Which component set should the first Unit cover?

A. Types + Domain + one Service (CameraSessionManager) + Session (PostureSessionManager) + one UI (RootView/SplashView) — minimal end-to-end slice
B. Types + Domain + all Services + Session + all UI — full app in one Unit
C. Types + Domain only — foundation layer first, UI later
D. Not yet defined

X. Other (please specify)

[Answer]: A

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: B (By feature — one Unit per end-to-end feature flow)
- Q2: A (Coarse-grained — 3–5 Units)
- Q3: A (Yes — independent Units may build in parallel)
- Q4: A (Single monolithic deploy — all Units ship as one Android app)
- Q5: A (Types + Domain + CameraSessionManager + PostureSessionManager + RootView/SplashView — minimal end-to-end walking-skeleton slice)

- Looks correct
- Request changes

[Answer]: Looks correct
