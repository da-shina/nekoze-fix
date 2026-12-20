# Functional Design — Behavioural Specification (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment. Walking-skeleton slice: end-to-end launch → splash → permission → posture judgment.
- [contract-summary] C-01 — U1 owns type definitions contract; U2 consumes all types from U1.
- [stories] This unit implements FR1, FR1.1, FR1.2, FR2, FR2.1, FR2.2, FR2.3, FR2.4, FR6, FR6.1, FR6.2 per unit-of-work-story-map.md.

## Session Phase State Machine

The session follows a 4-phase state machine: Splash → Permission → Calibration → Monitoring. Phase transitions occur only via `setPhase` (BR2.7), and exactly one phase is active at a time (BR2.8).

```
mermaid
stateDiagram-v2
    [*] --> Splash
    Splash --> Permission : app launch (BR2.1)
    Permission --> Calibration : camera permission granted (BR2.4)
    Permission --> Permission : permission denied → retry/settings (BR2.5)
    Permission --> Permission : not-determined → wait/retry (BR2.6)
    Calibration --> Monitoring : calibration complete (U3)
    Monitoring --> Permission : slouch gate / reset
```

## Use Case: App Launch and Phase Navigation (FR1, FR1.1, FR1.2)

1. App launches; `NekozeFixApp` owns `PostureSessionManager` and injects it into `RootView`.
2. `RootView` displays `SplashView` (initial phase: splash).
3. On launch, session phase transitions to permission via `setPhase`.
4. `RootView` switches view based on session phase:
   - phase == splash → show `SplashView`
   - phase == permission → show `PermissionView`
   - phase == calibration → show `CalibrationView`
   - phase == monitoring → show `MonitorView`

## Use Case: Camera Permission Lifecycle (FR2, FR2.1–FR2.4)

1. On app launch, request camera access; set `PermissionFlow.state` to `requested` (BR2.3).
2. If `CameraAuthorization.status` == `granted` → transition session phase to calibration (BR2.4).
3. If `CameraAuthorization.status` == `denied` → show retry/settings path; set `PermissionFlow.state` to `denied` (BR2.5).
4. If `CameraAuthorization.status` == `not_determined` → wait and retry permission request; set `PermissionFlow.state` to `not_determined` (BR2.6).

### Retry/Settings Interaction Flow (FR2.3, FR2.4)

- When permission is denied, `PermissionView` shows a retry button and a settings button.
- Retry: re-request camera permission; if granted → proceed to calibration; if still denied → show denied content again.
- Settings: open app settings for camera permission; user returns after granting → re-check permission status → if granted → proceed to calibration.
- When permission is not-determined, `PermissionView` waits and retries the permission request after a short interval.

## Use Case: Background/Foreground Resume (FR6, FR6.1, FR6.2)

1. On app background → pause camera and audio; maintain monitoring flag (BR2.9).
2. On app foreground → if monitoring flag is true and calibration is complete → resume monitoring (BR2.10); otherwise remain in current phase.

## Domain Logic: PostureAnalyzer

`PostureAnalyzer` performs pure domain posture judgment (no Services references; gravity and vector data passed by value per ADR-004):

1. Receive a `PoseFrame` (timestamp, keypoints, presence) and a `ReferenceVector` (gravity, shoulderLine, imageVertical).
2. Select the near side (left/right) from detected keypoints.
3. Compute the shoulder-ear angle from the selected near-side keypoints.
4. Compute the forward-protrusion distance from the reference vector.
5. Emit a `PostureVerdict` (good / slouch / not_detected) based on angle and distance thresholds.

## Entity-Relationship Diagram

```mermaid
erDiagram
    SessionPhase ||--o{ SessionSnapshot : references
    CameraAuthorization ||--o{ PermissionFlow : has
    PostureVerdict ||--o{ SessionSnapshot : references
    SessionSnapshot }o--|| SessionPhase : references
    SessionSnapshot }o--|| DisplayedPosture : references
    ViewTransition }o--|| SessionPhase : from
    ViewTransition }o--|| SessionPhase : to
```

## Rules Summary

| Rule ID | Statement | Source |
|---|---|---|
| BR2.1 | App launches and shows SplashView, then navigates to RootView | FR1.1 |
| BR2.2 | RootView switches views based on session phase | FR1.2 |
| BR2.3 | App requests camera access on launch | FR2.1 |
| BR2.4 | Granted permission proceeds to calibration | FR2.2 |
| BR2.5 | Denied permission shows retry/settings path | FR2.3 |
| BR2.6 | Not-determined permission waits and retries | FR2.4 |
| BR2.7 | Session phase transitions only via setPhase | FR1, BR1.6 (u-types) |
| BR2.8 | Only one session phase active at a time | FR1, BR1.7 (u-types) |
| BR2.9 | On background, pause camera/audio; maintain monitoring flag | FR6.1 |
| BR2.10 | On foreground, resume monitoring if flag true and calibration complete | FR6.2 |

## Notes

- All type definitions (SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot) are owned by U1 (u-types) per contract C-01.
- PermissionFlow and ViewTransition are unit-local workflow entities owned by u1-launch-permission.
- PostureAnalyzer domain logic is pure — no Services references; gravity/reference-vector data passed by value (ADR-004).
- Backend/foreground resume behavior follows FR6 for the walking skeleton.
