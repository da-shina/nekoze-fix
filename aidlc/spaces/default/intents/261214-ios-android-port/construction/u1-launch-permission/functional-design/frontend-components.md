# Functional Design — Frontend Components (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination.
- [contract-summary] C-01 — U1 owns type definitions contract; U2 consumes all types from U1.

## Component Hierarchy

```
RootView
├── SplashView
├── PermissionView
│   ├── RetryButton
│   └── SettingsButton
├── CalibrationView
└── MonitorView
```

## Component Specifications

### RootView

**Purpose:** Phase-based view switching and background/foreground lifecycle handling.

**Props:**
- `sessionPhase: SessionPhase` — current session phase (consumed from PostureSessionManager)
- `monitoringFlag: Boolean` — whether monitoring is active
- `calibrationComplete: Boolean` — whether calibration has completed

**State:**
- `currentView: ViewType` — derived from sessionPhase

**Interaction Flows:**
- On `sessionPhase` change → recompute `currentView` and switch the displayed view
- On app background → pause camera/audio, maintain monitoring flag (BR2.9)
- On app foreground → if monitoring flag true and calibration complete → resume monitoring (BR2.10)

### SplashView

**Purpose:** Idle-phase screen shown before calibration starts. Displays a Start calibration button.

**Props:** None (reads session phase from shared state)

**State:** None

**Interaction Flows:**
- On appear → display idle-phase screen
- On Start calibration button tap → request calibration start via PostureSessionManager

### PermissionView

**Purpose:** Camera permission request, denied content, and retry/settings path.

**Props:**
- `cameraAuthorization: CameraAuthorization` — current permission status

**State:**
- `permissionState: PermissionFlow.State` — [requested, granted, denied, not_determined, retry, settings, waiting]

**Interaction Flows:**
- On appear → request camera access; set state to `requested` (BR2.3)
- On `cameraAuthorization` == `granted` → proceed to calibration phase (BR2.4)
- On `cameraAuthorization` == `denied` → show retry/settings path; set state to `denied` (BR2.5)
- On `cameraAuthorization` == `not_determined` → wait and retry; set state to `not_determined` (BR2.6)
- On Retry button tap → re-request camera permission
- On Settings button tap → open app settings for camera permission; on return, re-check status

### CalibrationView

**Purpose:** Camera preview with posture overlay, 5.0s timer, tap pause/resume for calibration.

**Props:**
- `calibrationPhase: Boolean` — whether calibration is active

**State:**
- `calibrationTimer: Long` — elapsed calibration time in milliseconds
- `isPaused: Boolean` — whether calibration is paused

**Interaction Flows:**
- On appear → call `startCalibration()` to begin accumulation
- On tap → pause/resume calibration (FR3.4)
- On 5.0s stable accumulation complete → apply baseline posture and transition to monitoring phase (FR3.3)

### MonitorView

**Purpose:** Monitoring display with posture indicator, threshold sliders, control buttons, and dim overlay.

**Props:**
- `postureVerdict: PostureVerdict` — current posture judgment
- `alertActive: Boolean` — whether the alert is currently firing

**State:**
- `angleThreshold: Float` — slouch detection angle threshold
- `distanceThreshold: Float` — forward-protrusion distance threshold

**Interaction Flows:**
- On posture verdict update → display posture indicator (good / slouch / person not detected) (FR4.1)
- On slouch detected for 5.0s continuous → fire alert (FR5.1)
- On posture improvement → stop alert immediately (FR5.2)

## Form Validation Rules

- Camera permission must be requested before calibration can start (BR2.3)
- Session phase must be one of [splash, permission, calibration, monitoring] (BR2.8)
- Exactly one view is displayed at a time, matching the current session phase (BR2.2)

## API Integration Points

- `CameraSessionManager`: camera lifecycle, permission request, sample buffer delivery
- `PostureSessionManager`: session phase state machine, `setPhase` sole write path
- `PostureAnalyzer`: domain posture judgment (near-side selection, angle computation, forward-protrusion distance)
- `AlertPlayer`: repeating alert sound via MediaPlayer raw resource

## Notes

- All components are pure UI — no Services references directly; coordination goes through PostureSessionManager (ADR-004 domain purity, ADR-002 single Session component).
- Type definitions (SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot) are consumed from U1 per contract C-01.
- Portrait-only orientation for MVP (landscape out of scope per requirements.md).
