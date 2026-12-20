# Performance Requirements — u2-calibration (MVP)

## Sources

- NFR2 — Android SDK minSdk 26 / targetSdk 34 [requirements.md]
- NFR4 — Pose detection via ML Kit / CameraX MLKit integration [requirements.md]
- Functional design: calibration 5.0s stable accumulation, median ±5°, dropout tolerance 1.0s [functional-spec.md]
- Rules: BR3.2 (stable accumulation), BR3.6 (elapsedSeconds ≤ 5.0) [rules.md]

## Requirements

| ID | Requirement | Target | Source |
|----|-------------|--------|--------|
| NFR2.1 | CalibrationView renders within 500ms of phase entry | ≤500ms | NFR2, functional-spec |
| NFR2.2 | CalibrationLogic accumulates posture samples at ≥30Hz | ≥30Hz | NFR4, functional-spec |
| NFR2.3 | TimedConditionGate detects 5.0s stable accumulation with ≤100ms timing error | ≤100ms | NFR4, BR3.2 |
| NFR2.4 | Median ±5° stability check completes per sample within 16ms (60fps frame budget) | ≤16ms/sample | NFR4 |
| NFR2.5 | CameraX preview frame delivery to posture pipeline sustains 30fps during calibration | ≥30fps | NFR3, NFR4 |
| NFR2.6 | Memory footprint of CalibrationLogic + TimedConditionGate stays under 8MB heap | ≤8MB | NFR1 (on-device only) |
