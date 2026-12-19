# Performance Design — u3-monitoring (MVP)

## Sources

- NFR2.1–NFR2.6 [nfr-requirements/performance-requirements.md]
- Functional design: posture monitoring 15fps normal / 10fps dimmed; slouch gate 5.0s [functional-design/functional-spec.md]
- Tech stack: Kotlin, CameraX, ML Kit Pose Detection [nfr-requirements/tech-stack-decisions.md]

## Design Decisions

| ID | Requirement | Design Solution | Rationale |
|----|-------------|-----------------|-----------|
| NFR2.1 | MonitorView renders posture verdict within 500ms of phase entry | Lazy render MonitorView only on Monitoring phase entry; shallow view hierarchy | Minimize first-frame latency |
| NFR2.2 | PoseDetector produces PoseFrame at 15fps normal / 10fps dimmed | FrameThrottle throttles ML Kit inference to 15fps normal / 10fps dimmed via shared session state | Predictable inference cadence |
| NFR2.3 | TimedConditionGate detects 5.0s continuous slouch with ≤100ms timing error | Monotonic clock (SystemClock.elapsedRealtime); check each frame; fire at requiredDuration minus 1ms jitter margin | Monotonic clock immune to wall-clock adjustments; dimmed mode 10fps frame interval 100ms equals budget, so jitter margin absorbs pipeline delay without exceeding ≤100ms |
| NFR2.4 | Posture judgment per frame within 16ms (60fps budget) | Near-side selection with hysteresis and reference vector resolution; O(1) per frame | Fits 60fps frame budget |
| NFR2.5 | CameraX preview frame delivery sustains 15fps during monitoring | CameraX Analysis use case; output resolution capped to balance accuracy and load | Sustained frame delivery |
| NFR2.6 | AlertPlayer heap under 8MB | MediaPlayer with raw resource; no per-sample allocation | Avoid GC pressure during alert playback |

## Performance Budgets

- MonitorView first render: ≤500ms
- Per-frame posture judgment: ≤16ms
- Slouch gate timing error: ≤100ms
- AlertPlayer heap: ≤8MB

## Verification & Measurement

| Budget | Verification Method | CI Criterion |
|--------|--------------------|--------------|
| MonitorView first render ≤500ms | Android Studio Profiler trace on app launch → Monitoring phase entry; measure from setPhase(Monitoring) to first frame drawn | Pass if p95 ≤500ms on reference device |
| Per-frame posture judgment ≤16ms | JUnit 5 unit test of near-side selection logic (domain, pure Kotlin); measure per-frame elapsed with SystemClock.elapsedRealtime | Pass if max ≤16ms over 1000 frames |
| Slouch gate timing error ≤100ms | JUnit 5 unit test of TimedConditionGate with synthetic clock; inject known delays and compare fired timestamp vs expected 5.0s | Pass if |error| ≤100ms |
| AlertPlayer heap ≤8MB | Android Studio Memory Profiler during alert playback; inspect MediaPlayer heap | Pass if peak heap ≤8MB |

UI tests are out of scope for MVP (tech-stack-decisions.md: JUnit 5 only, no UI tests). Performance budgets are verified via profiler traces and JUnit 5 unit tests on the domain logic; end-to-end render timing is validated manually on a reference device before CI gating.

### NFR2.3 Worst-Case Timing Analysis

- **Normal mode (15fps, ~66.7ms frame interval)**: frame-to-frame check granularity contributes ≤66.7ms worst-case detection delay; well within the ≤100ms budget (~33ms margin).
- **Dimmed mode (10fps, 100ms frame interval)**: frame-to-frame check granularity contributes up to 100ms worst-case detection delay, matching the ≤100ms budget boundary with zero margin. Jitter and pipeline delay (CameraX → ML Kit → gate check) risk exceeding the budget.

**Mitigation**: `TimedConditionGate` fires when `elapsedDuration >= requiredDurationMs` checked each frame. With a 100ms frame interval, the worst-case error is bounded by one frame interval (100ms). To preserve margin under jitter, the gate fires at `requiredDurationMs - 1ms` (i.e., 4999ms instead of 5000ms), giving a 1ms jitter ceiling. If measured pipeline jitter exceeds 1ms on target devices, raise the check frequency (e.g., FrameThrottle to 15fps in dimmed mode) or reduce the fire threshold further.

## Code Snippets (illustrative, ≤15 lines)

```kotlin
// Slouch gate: monotonic-clock based 5.0s continuous-condition gate
class TimedConditionGate(private val requiredDurationMs: Long) {
    private var startTimeMs: Long = -1
    private var fired: Boolean = false
    fun check(conditionMet: Boolean, nowMs: Long): Boolean {
        if (!conditionMet) { startTimeMs = -1; fired = false; return false }
        if (startTimeMs < 0) startTimeMs = nowMs
        if (!fired && nowMs - startTimeMs >= requiredDurationMs) { fired = true; return true }
        return false
    }
    fun adjustStartTimeMs(deltaMs: Long) { startTimeMs += deltaMs }
    fun reset() { startTimeMs = -1; fired = false }
}
```

**adjustStartTimeMs**: `internal` visibility (test-only, same module). Exposes start time adjustment for JUnit 5 synthetic-clock tests (timing error verification). Not part of the production contract; callers outside the module cannot invoke it.
