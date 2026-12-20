# Logical Components — u3-monitoring (MVP)

## Sources

- Functional design: MonitorView, AlertPlayer, PoseDetector integration [functional-design/functional-spec.md]
- Frontend components: MonitorView, PostureIndicator, ThresholdSlider, ControlButtons, DimOverlay, AlertStateBanner [functional-design/frontend-components.md]
- Contract C-03, C-05 [contract-summary.md]
- ADR-001 (5-layer one-way dependency), ADR-004 (domain purity) [contract-summary.md]

## Component Inventory

| Component | Kind | Responsibility | Dependencies | Failure Domain |
|-----------|------|----------------|--------------|----------------|
| MonitorView | UI | Monitoring screen; renders posture indicator; delegates to sub-components | PostureSessionManager via C-05, value types from U1 via C-03 | UI thread; frame drops degrade UX only |
| PostureIndicator | UI | Renders good/slouch/not-detected verdict with color coding | MonitorView (props) | UI only |
| ThresholdSlider | UI | Angle/distance threshold adjustment (deferred to post-MVP) | MonitorView (props) | UI only |

### ThresholdSlider Deferral — NFR Impact

ThresholdSlider is deferred to post-MVP, so angle/distance thresholds use fixed default values for MVP. NFR2.4 (≤16ms per-frame posture judgment) is unaffected: threshold adjustment is a UI input concern, not a per-frame computation cost. The judgment logic (near-side selection, hysteresis, reference vector resolution) remains O(1) per frame regardless of whether thresholds are user-adjustable or fixed. No NFR degradation from the deferral; posture judgment accuracy bounds are fixed at MVP defaults and revisited when ThresholdSlider is implemented.
| ControlButtons | UI | Start/stop/reset monitoring session | MonitorView (props) | UI only |
| DimOverlay | UI | Dimmed overlay during prolonged absence (60s) | ProlongedAbsenceTracker via shared session state | UI only |
| AlertStateBanner | UI | Shows alert active/inactive state | AlertPlayer state via SessionController | UI only |
| AlertPlayer | Service | MediaPlayer looping alert playback; start/stop on slouch events | PostureSessionManager via C-05 | MediaPlayer resource; alert stops on posture improvement |

## Boundaries and Blast Radius

- **MonitorView → PostureSessionManager**: one-way via C-05 SessionController (onPostureEvent, startAlertLoop/stopAlertLoop). U4 calls into U2; U2 does not import U4. DAG edge U4→U2 preserved.
- **MonitorView → U1 types**: via C-03 shared types library. Values passed by value (ADR-004 domain purity).
- **Blast radius**: A defect in MonitorView/AlertPlayer affects monitoring display and alert playback only; calibration and permission phases are isolated.

## Shared Resources

- CameraX preview stream owned exclusively by u3-monitoring (U4) during monitoring; not shared with U2 or U3. functional-spec.md and contract-summary.md contain no CameraX U2/U3 sharing claim; the prior shared/exclusive assertion is withdrawn.
- No shared database, no shared preferences, no network (NFR1).
- Exclusivity mechanism: single unit (U4) holds the CameraX Analysis use case; no cross-unit locking or lifecycle coordination required because no other unit accesses the stream.

## Bridges to Infrastructure Design

Logical component boundaries indicate where NFR patterns apply:
- Performance: FrameThrottle (15/10fps), TimedConditionGate for slouch gate
- Security: memory-only state, no persistence, zero secrets
- Reliability: exactly-once slouch gate fire, sealed PostureEvent/SessionError
- Observability: JUnit 5 tests (NFR5/NFR6), no production instrumentation (MVP)

## Applicability Note

This unit is `ui` kind; `scalability-design` and `observability-design` are declared for `service` kind only in `produces_kinds`. The single-device, single-user design above is the complete position for u3-monitoring — no service-tier scaling/observability constructs apply.
