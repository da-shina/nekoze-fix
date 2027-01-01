# Performance Requirements — u3-monitoring (MVP)

## Sources

- NFR2 — Android SDK minSdk 26 / targetSdk 34 [requirements.md]
- NFR3 — CameraX for camera capture [requirements.md]
- NFR4 — Pose detection via ML Kit / CameraX MLKit integration [requirements.md]
- Functional design: posture monitoring frame rate 15fps normal / 10fps dimmed; slouch gate 5.0s [functional-spec.md]
- Rules: BR5.1 (slouch 5.0s fires alert), BR5.2 (alert stops on improvement) [functional-spec.md]

## Requirements

| ID | Requirement | Target | Source |
|----|-------------|--------|--------|
| NFR2.1 | MonitorView renders posture verdict within 500ms of phase entry to Monitoring | ≤500ms | NFR2, functional-spec |
| NFR2.2 | PoseDetector produces PoseFrame at ≥15fps normal / ≥10fps dimmed | 15/10fps | NFR3, NFR4, BR4.2 |
| NFR2.3 | TimedConditionGate detects 5.0s continuous slouch with ≤100ms timing error | ≤100ms | NFR4, BR5.1 |
| NFR2.4 | Posture judgment (near-side selection, hysteresis, reference vector) completes per frame within 16ms (60fps budget) | ≤16ms/frame | NFR4 |
| NFR2.5 | CameraX preview frame delivery sustains 15fps during monitoring | ≥15fps | NFR3 |
| NFR2.6 | AlertPlayer memory footprint under 8MB heap (MediaPlayer looping) | ≤8MB | NFR1 (on-device only) |
