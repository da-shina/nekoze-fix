# Functional Design — Clarifying Questions (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [component-inventory] 21 Android components across 5 layers (DimPowerPolicy and SettingsStore excluded from MVP per ADR-008).
- [decisions] ADR-001 (5-layer one-way dependency), ADR-002 (single Session component), ADR-003 (single Types component), ADR-004 (domain purity), ADR-008/009 (MVP exclusions, intra-Session coordination via shared state).
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry (NekozeFixApp), root view switching (RootView), splash screen (SplashView), camera permission (PermissionView), camera lifecycle (CameraSessionManager), session coordination (PostureSessionManager), plus Domain posture judgment (PostureAnalyzer) so the first Unit delivers the affirmed walking skeleton end to end.
- [unit-of-work-story-map] U2 covers FR1, FR1.1, FR1.2, FR2, FR2.1, FR2.2, FR2.3, FR2.4, FR6, FR6.1, FR6.2.
- [contract-summary] C-01 — U1 owns type definitions contract consumed by U2.

## Q1. Frontend component hierarchy

u1-launch-permission is a UI unit. Should frontend-components.md be produced with the component hierarchy for SplashView, PermissionView, and RootView?

A. Yes — produce frontend-components.md with component hierarchy, props/state, and interaction flows for SplashView, PermissionView, RootView
B. No — skip frontend-components.md (functional-spec.md covers UI workflows)
C. Not yet defined

## Q2. PostureAnalyzer inclusion

U2 includes Domain posture judgment (PostureAnalyzer) so the walking skeleton delivers end-to-end launch → splash → permission → posture judgment. Should functional-spec.md specify PostureAnalyzer's near-side selection, shoulder-ear angle computation, and forward-protrusion distance as domain logic?

A. Yes — specify PostureAnalyzer domain logic in functional-spec.md
B. No — PostureAnalyzer is covered by Domain Design; skip in functional-spec.md
C. Not yet defined

## Q3. Camera permission retry flow

FR2.3 (denied → retry/settings) and FR2.4 (not-determined → wait/retry) define the camera permission lifecycle. Should functional-spec.md detail the retry/settings screen interaction flow?

A. Yes — detail retry/settings interaction flow in functional-spec.md
B. No — keep permission lifecycle at state-machine level only
C. Not yet defined

[X. Other (please specify)]

[Answer]: Q1: A — Yes, produce frontend-components.md with component hierarchy, props/state, and interaction flows for SplashView, PermissionView, RootView
[Answer]: Q2: A — Yes, specify PostureAnalyzer domain logic in functional-spec.md
[Answer]: Q3: A — Yes, detail retry/settings interaction flow in functional-spec.md
