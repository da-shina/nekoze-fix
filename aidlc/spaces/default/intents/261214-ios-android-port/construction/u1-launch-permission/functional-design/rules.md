# Functional Design — Business Rules (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment.
- [contract-summary] C-01 — U1 owns type definitions contract; U2 consumes all types from U1.
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.

## Rules.md — Source of Truth

```yaml
rules:
  - id: BR2.1
    statement: The app launches and displays SplashView, then navigates to RootView.
    category: validation
    applies_to: App launch flow
    trigger: On app launch
    logic: IF app is launched THEN display SplashView, then navigate to RootView via session phase transition
    violation_behavior: Reject launch; show splash screen until phase transitions
    source: FR1.1

  - id: BR2.2
    statement: RootView switches between PermissionView, CalibrationView, MonitorView, and SplashView based on session phase.
    category: constraint
    applies_to: RootView phase-based view switching
    trigger: On session phase change
    logic: IF phase == splash THEN show SplashView; IF phase == permission THEN show PermissionView; IF phase == calibration THEN show CalibrationView; IF phase == monitoring THEN show MonitorView
    violation_behavior: Reject invalid view; show view matching current phase
    source: FR1.2

  - id: BR2.3
    statement: The app requests camera access on launch.
    category: validation
    applies_to: Camera permission request
    trigger: On app launch
    logic: IF app launches THEN request camera permission; set PermissionFlow.state to requested
    violation_behavior: Do not proceed to calibration until permission requested
    source: FR2.1

  - id: BR2.4
    statement: Granted camera permission state proceeds to calibration phase.
    category: constraint
    applies_to: CameraAuthorization status
    trigger: On camera authorization granted
    logic: IF status == granted THEN transition session phase to calibration
    violation_behavior: Do not proceed to calibration; remain in permission phase
    source: FR2.2

  - id: BR2.5
    statement: Denied camera permission state shows retry/settings path.
    category: constraint
    applies_to: CameraAuthorization status
    trigger: On camera authorization denied
    logic: IF status == denied THEN show retry/settings path; set PermissionFlow.state to denied
    violation_behavior: Do not show calibration; show retry/settings content
    source: FR2.3

  - id: BR2.6
    statement: Not-determined camera permission state waits and retries.
    category: constraint
    applies_to: CameraAuthorization status
    trigger: On camera authorization not_determined
    logic: IF status == not_determined THEN wait and retry permission request; set PermissionFlow.state to not_determined
    violation_behavior: Do not proceed; retry permission request
    source: FR2.4

  - id: BR2.7
    statement: Session phase transitions only via setPhase (sole write path).
    category: constraint
    applies_to: SessionPhase.phase
    trigger: On session phase change
    logic: IF phase change not through setPhase THEN reject with unauthorized_transition error
    violation_behavior: Reject the change; log security error
    source: FR1, BR1.6 (u-types)

  - id: BR2.8
    statement: Only one session phase is active at a time.
    category: constraint
    applies_to: SessionPhase
    trigger: On session phase read or transition
    logic: IF more than one phase marked active THEN reject with multiple_active_phases error
    violation_behavior: Reject; reset to last valid phase
    source: FR1, BR1.7 (u-types)

  - id: BR2.9
    statement: On background, camera and audio pause; monitoring flag is maintained.
    category: validation
    applies_to: Background/foreground lifecycle
    trigger: On app background
    logic: IF app goes to background THEN pause camera and audio; maintain monitoring flag
    violation_behavior: Do not pause camera/audio on background
    source: FR6.1

  - id: BR2.10
    statement: On foreground, if monitoring flag is true and calibration is complete, monitoring resumes.
    category: constraint
    applies_to: Background/foreground lifecycle
    trigger: On app foreground
    logic: IF monitoring flag == true AND calibration complete THEN resume monitoring
    violation_behavior: Do not resume monitoring; remain in current phase
    source: FR6.2
```

## Rules Summary (human-readable)

| Rule ID | Statement | Category | Applies To | Source |
|---|---|---|---|---|
| BR2.1 | App launches and shows SplashView, then navigates to RootView | validation | App launch flow | FR1.1 |
| BR2.2 | RootView switches views based on session phase | constraint | RootView view switching | FR1.2 |
| BR2.3 | App requests camera access on launch | validation | Camera permission request | FR2.1 |
| BR2.4 | Granted permission proceeds to calibration | constraint | CameraAuthorization | FR2.2 |
| BR2.5 | Denied permission shows retry/settings path | constraint | CameraAuthorization | FR2.3 |
| BR2.6 | Not-determined permission waits and retries | constraint | CameraAuthorization | FR2.4 |
| BR2.7 | Session phase transitions only via setPhase | constraint | SessionPhase.phase | FR1, BR1.6 (u-types) |
| BR2.8 | Only one session phase active at a time | constraint | SessionPhase | FR1, BR1.7 (u-types) |
| BR2.9 | On background, pause camera/audio; maintain monitoring flag | validation | Background/foreground lifecycle | FR6.1 |
| BR2.10 | On foreground, resume monitoring if flag true and calibration complete | constraint | Background/foreground lifecycle | FR6.2 |

## Notes

- Rules BR2.7 and BR2.8 reference u-types rules BR1.6 and BR1.7, owned by U1. This unit enforces them at the session coordination level.
- All rules are pure validation/constraints — no Services references (ADR-004 domain purity).
- Rules BR2.9 and BR2.10 cover background/foreground resume (FR6) for the walking skeleton.
