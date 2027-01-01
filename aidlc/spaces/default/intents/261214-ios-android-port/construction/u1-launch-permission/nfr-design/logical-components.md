# NFR Design — Logical Components (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment (PostureAnalyzer).
- [contract-summary] C-01 — U1 owns type definitions contract; U2 consumes all types from U1.
- [functional-spec] Session phase state machine, PostureAnalyzer domain logic, view transitions.

## Logical Component Inventory

| Component | Kind | Responsibility | Failure Domain | Isolation |
|-----------|------|----------------|----------------|-----------|
| NekozeFixApp | UI | Application entry point; owns PostureSessionManager; injects into RootView | App process | Process boundary |
| RootView | UI | Phase-based view switching (Splash/Permission/Calibration/Monitor); background/foreground lifecycle | UI thread | UI layer |
| SplashView | UI | Idle-phase screen; Start calibration button | UI thread | UI layer |
| PermissionView | UI | Camera permission request; denied → retry/settings; not-determined → wait/retry | UI thread | UI layer |
| PostureSessionManager | Session | 4-phase session state machine; sole phase write path via setPhase | Session state | Session layer |
| CameraAuthorization | Types | Camera permission status (GRANTED/DENIED/NOT_DETERMINED) | Type contract | Types layer (U1) |
| SessionPhase | Types | Current phase of 4-phase state machine | Type contract | Types layer (U1) |
| PostureAnalyzer | Domain | Near-side selection; shoulder-ear angle; forward-protrusion distance; PostureVerdict emission | Domain logic | Domain layer |
| CameraSessionManager | Services | CameraX lifecycle; permission request; sample-buffer delivery | Camera hardware | Services layer |

## Component Boundaries

- **UI → Session**: RootView reads session phase from PostureSessionManager; switches views accordingly. One-way dependency (ADR-001).
- **UI → Types**: Views consume SessionPhase, CameraAuthorization, PostureVerdict from U1 per contract C-01.
- **Session → Domain**: PostureSessionManager sends PoseFrame to PostureAnalyzer; receives PostureVerdict.
- **Domain → Types**: PostureAnalyzer consumes PoseFrame, ReferenceVector, PostureVerdict from U1 (ADR-004 domain purity — no Services references).
- **Services → Session**: CameraSessionManager delivers frames and permission state to PostureSessionManager via shared session state.

## Failure Domains

- **App process failure**: All components fail together; no internal process isolation (single monolithic app, NFR9).
- **UI thread**: View switching and session state mutations occur on main thread via MainHopGate serialization; no deadlock.
- **Camera hardware**: CameraSessionManager releases camera on background (BR2.9); reacquires on foreground; no leaked camera resources.

## Blast Radius Mapping

- **PostureSessionManager change**: Affects all views (SplashView, PermissionView, CalibrationView, MonitorView) — high blast radius; single Session component per ADR-002.
- **CameraAuthorization change**: Affects PermissionView and phase transition to calibration — medium blast radius; consumed from U1 types.
- **PostureAnalyzer change**: Affects verdict emission only; views read verdict from shared state — low blast radius; pure domain logic.

## Shared Resource Identification

- **PostureSessionManager**: Single instance; shared by all views and domain components; owned by NekozeFixApp.
- **CameraX camera instance**: Single instance managed by CameraSessionManager; released on background to conserve battery.

## Notes

- Logical components bridge NFR design decisions with Infrastructure Design by providing a component-level view of where NFR patterns apply.
- DimPowerPolicy and SettingsStore excluded from MVP (ADR-008/009).
- All processing on-device (NFR1); no network, server, or database components.
