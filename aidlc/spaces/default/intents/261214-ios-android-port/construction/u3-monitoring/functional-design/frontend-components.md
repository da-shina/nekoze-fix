# Frontend Components — u3-monitoring (MVP)

## Sources

- [unit-of-work] U4 — u3-monitoring (ui): Monitoring & alert flow.
- [contract-summary] C-05 — U2 → U4 PostureEvent / SessionController. C-06 — U3 → U4 CalibrationBaseline / BaselineProvider.
- [functional-design] functional-spec.md (Monitoring phase state machine, slouch detection alert).

## Component Hierarchy

```
MonitorView (root, UI)
├── PostureIndicator (good / slouch / not-detected)
├── ThresholdSlider (angle / distance)
├── ControlButtons (start / stop / reset)
└── DimOverlay (dimmed power state overlay)
  └── AlertStateBanner (alert active / inactive)
```

## Component Design

| Component | Props | State | Interaction |
|-----------|-------|-------|-------------|
| MonitorView | sessionState (SessionPhase, DisplayedPosture), calibrationBaseline (CalibrationBaseline) | isMonitoring, currentVerdict, alertActive | Receives phase/verdict from PostureSessionManager via C-05; renders posture indicator; delegates to sub-components |
| PostureIndicator | verdict (DisplayedPosture) | none | Renders good/slouch/not-detected with color coding; updates on verdict change |
| ThresholdSlider | angleThreshold, distanceThreshold | sliderValue | User adjusts posture judgment thresholds; emits threshold change to session |
| ControlButtons | onStart, onStop, onReset | none | Tap buttons to control monitoring session; delegates to PostureSessionManager |
| DimOverlay | isDimmed | overlayOpacity | Shows dimmed overlay during prolonged absence (ProlongedAbsenceTracker, 60s threshold) |
| AlertStateBanner | alertActive | none | Shows alert active state when slouch gate fires (FR5.1); hidden when cleared (FR5.2) |

## Data Flow

1. `PoseDetector` → `PoseFrame` → domain analysis (near-side selection, hysteresis, reference vector resolution) → `PostureVerdict`.
2. `PostureSessionManager` (U2) receives `PostureVerdict` via C-05 `onPostureEvent`.
3. `PostureSessionManager` updates `MonitorView` via `SessionController`: posture verdict, alert start/stop.
4. Slouch gate (5.0s continuous slouch) → `SlouchDetected` → `AlertPlayer` starts looping alert (FR5.1, FR5.3).
5. Posture improves → `SlouchCleared` → `AlertPlayer` stops alert immediately (FR5.2).
6. `MotionService` gravity + `DeviceRotationService` rotation → reference vector for posture judgment.
7. `ProlongedAbsenceTracker` → absence event → `DimOverlay` dims screen (60s absence).
8. `FrameThrottle` → 15fps normal / 10fps dimmed inference frequency.
9. `MainHopGate` → serializes all session state mutations on main thread.

## Validation Rules

- Posture verdict must be one of: GOOD, SLOUCH, NOT_DETECTED (DisplayedPosture enum).
- Slouch alert fires only after 5.0s continuous slouch (TimedConditionGate, exactly once).
- Alert stops immediately on posture improvement (SlouchCleared).
- Threshold sliders adjust angle/distance thresholds for posture judgment (deferred to post-MVP per requirements.md Out of Scope — slider UI present but values fixed for MVP).

## Notes

- `data-testid` on interactive UI elements for test automation.
- All processing on-device; no network, server, or database (NFR1).
- UI components depend on Session (PostureSessionManager) and Types only (one-way dependency UI → Session → Types per ADR-001).
