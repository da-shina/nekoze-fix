# Performance Design — u2-calibration (MVP)

## Sources

- NFR2.1–NFR2.6 [nfr-requirements/performance-requirements.md]
- Functional design: calibration 5.0s stable accumulation, median ±5°, dropout tolerance 1.0s [functional-spec.md]
- Tech stack: Kotlin, CameraX, ML Kit Pose Detection [nfr-requirements/tech-stack-decisions.md]

## Design Decisions

| ID | Requirement | Design Solution | Rationale |
|----|-------------|-----------------|-----------|
| NFR2.1 | CalibrationView renders within 500ms of phase entry | Lazy inflate CalibrationView only when phase enters Calibration; keep view hierarchy shallow (<10 levels) | Minimize first-frame latency on entry |
| NFR2.2 | CalibrationLogic accumulates posture samples at ≥30Hz | Single-threaded accumulation loop on main thread with Choreographer frame callbacks; drop frames if processing exceeds 16ms | Predictable 30Hz cadence without thread-hopping overhead |
| NFR2.3 | TimedConditionGate detects 5.0s stable accumulation with ≤100ms timing error | Monotonic clock (SystemClock.elapsedRealtime) for elapsedDuration; check at each frame boundary | Monotonic clock is immune to wall-clock adjustments |
| NFR2.4 | Median ±5° stability check completes per sample within 16ms | Fixed-size circular buffer of last N samples; median computed via selection on sorted copy | Bounded O(N) work per frame, fits 60fps budget |
| NFR2.5 | CameraX preview frame delivery sustains 30fps during calibration | CameraX Analysis use case with ImageAnalysis backend, output resolution capped at 720p (iPad landscape per ADR-0020) | 720p reduces pixel processing while keeping pose accuracy |
| NFR2.6 | CalibrationLogic + TimedConditionGate heap under 8MB | No allocations per sample beyond circular buffer reuse; pre-allocate buffer capacity | Avoid GC pressure during calibration |

## Performance Budgets

- CalibrationView first render: ≤500ms
- Per-frame posture processing: ≤16ms
- Calibration gate timing error: ≤100ms
- CalibrationLogic heap: ≤8MB

## Code Snippets (illustrative, ≤15 lines)

```kotlin
// TimedConditionGate: monotonic-clock based 5.0s gate
class TimedConditionGate(private val requiredDurationMs: Long) {
    private var startTimeMs: Long = -1
    private var fired = false

    fun check(conditionMet: Boolean, nowMs: Long): Boolean {
        if (!conditionMet) { startTimeMs = -1; fired = false; return false }
        if (startTimeMs < 0) startTimeMs = nowMs
        if (!fired && nowMs - startTimeMs >= requiredDurationMs) { fired = true; return true }
        return false
    }
}
```
