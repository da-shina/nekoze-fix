# Functional Design — Frontend Components (Unit: u2-calibration)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U3 — u2-calibration (ui): Calibration flow — calibration screen (CalibrationView), 5.0s stable accumulation (CalibrationLogic), timed condition gate (TimedConditionGate).
- [contract-summary] C-02 — U1 owns type definitions contract; U3 consumes CalibrationProgress, SessionSnapshot from U1.

## Component Hierarchy

```
CalibrationView
├── CameraPreview
├── PostureOverlay
├── CalibrationTimer
├── PauseResumeButton
└── StartCalibrationButton
```

## Component Specifications

### CalibrationView

**Purpose:** Calibration screen with camera preview, overlay, 5.0s timer, tap pause/resume for calibration.

**Props:**
- `calibrationProgress: CalibrationProgress` — current calibration state (elapsedSeconds, samples)
- `calibrationLogic: CalibrationLogic` — domain accumulation logic
- `timedConditionGate: TimedConditionGate` — gate condition state

**State:**
- `isCalibrating: Boolean` — whether calibration is active
- `isPaused: Boolean` — whether calibration is paused

**Interaction Flows:**
- On appear → display calibration screen with camera preview and overlay
- On Start calibration button tap → set isCalibrating to true; start calibration accumulation (BR3.1)
- On tap during calibration → pause/resume (BR3.4)
- On 5.0s stable accumulation complete → apply baseline posture; transition to monitoring phase (BR3.3)

### CameraPreview (sub-component)

**Purpose:** Camera preview surface for calibration.

**Props:** None (reads camera state from shared session state)

**State:** None

**Interaction Flows:**
- On appear → start camera preview
- On calibration pause → pause camera preview
- On calibration resume → resume camera preview

### PostureOverlay (sub-component)

**Purpose:** Posture overlay drawing on camera preview.

**Props:**
- `postureVerdict: PostureVerdict` — current posture judgment

**State:** None

**Interaction Flows:**
- On verdict update → redraw overlay with posture feedback

### CalibrationTimer (sub-component)

**Purpose:** 5.0s calibration timer display.

**Props:**
- `elapsedSeconds: Float` — elapsed calibration time

**State:** None

**Interaction Flows:**
- On elapsedSeconds update → update timer display
- On 5.0s reached → signal calibration complete

### PauseResumeButton (sub-component)

**Purpose:** Tap to pause/resume calibration.

**Props:**
- `isPaused: Boolean` — current pause state

**State:** None

**Interaction Flows:**
- On tap → toggle pause/resume state (BR3.4)

### StartCalibrationButton (sub-component)

**Purpose:** Start calibration button.

**Props:** None

**State:** None

**Interaction Flows:**
- On tap → start calibration accumulation (BR3.1)

## Form Validation Rules

- Calibration must be started via tap before accumulation (BR3.1)
- Calibration elapsedSeconds must not exceed 5.0 (BR3.6)
- Exactly one calibration state active at a time (isCalibrating)

## API Integration Points

- `CalibrationLogic`: 5.0s stable posture accumulation domain logic
- `TimedConditionGate`: requiredDuration continuous-condition gate
- `PostureSessionManager` (U2): session phase state machine, setPhase sole write path

## Notes

- CalibrationView is a pure UI component — no Services references directly; coordination goes through CalibrationLogic and TimedConditionGate (ADR-004 domain purity).
- Type definitions (CalibrationProgress, SessionSnapshot) are consumed from U1 per contract C-02.
- Portrait-only orientation for MVP (landscape out of scope per requirements.md).
