# Contract Design — NekozeFix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [component-inventory] 21 Android components across 5 layers (DimPowerPolicy and SettingsStore excluded from MVP per ADR-008).
- [decisions] ADR-001 (5-layer one-way dependency), ADR-002 (single Session component), ADR-003 (single Types component), ADR-004 (domain purity), ADR-008/009 (MVP exclusions, intra-Session coordination via shared state).
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.
- [team-practices] Construction Checkpoints enabled, Construction Execution serial unit-major. On-device only processing.
- [unit-of-work] 4 Units: U1 (u-types, library), U2 (u1-launch-permission, ui), U3 (u2-calibration, ui), U4 (u3-monitoring, ui). Single monolithic deploy.
- [unit-of-work-dependency] DAG: u-types → u1-launch-permission → u2-calibration → u3-monitoring.

## Q&A Summary

- Q1: A — All in-process synchronous Kotlin interfaces / shared types (no REST, no events, no network).
- Q2: A — The provider unit owns each contract.
- Q3: A — Kotlin exceptions / sealed result types returned synchronously across boundaries.
- Q4: A — Breaking changes allowed with coordinated unit updates (single app, single version).
- Q5: A — No external API surface; fully on-device (NFR1).

## Contracts Table

| # | Provider Unit | Consumer | Mechanism | Owner |
|---|---------------|----------|-----------|-------|
| C-01 | U1 (u-types) | U2 (u1-launch-permission) | Shared Kotlin types library (in-process) | U1 |
| C-02 | U1 (u-types) | U3 (u2-calibration) | Shared Kotlin types library (in-process) | U1 |
| C-03 | U1 (u-types) | U4 (u3-monitoring) | Shared Kotlin types library (in-process) | U1 |
| C-04 | U2 (u1-launch-permission) | U3 (u2-calibration) | Synchronous Kotlin interface (in-process) | U2 |
| C-05 | U2 (u1-launch-permission) | U4 (u3-monitoring) | Synchronous Kotlin interface (in-process) | U2 |
| C-06 | U3 (u2-calibration) | U4 (u3-monitoring) | Synchronous Kotlin interface (in-process) | U3 |

**External/public boundaries:** None (Q5: A — fully on-device, no external consumers).

## Per-Contract Specifications

All contracts are in-process synchronous Kotlin interfaces within a single monolithic Android app. No OpenAPI/AsyncAPI specs are needed because there are no HTTP or event-driven boundaries (Q1: A).

### C-01: Type definitions — U1 → U2

All shared type definitions (SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency) are owned by U1 and consumed by U2.

```kotlin
// Contract C-01 — Provider: U1 (u-types) — Consumer: U2 (u1-launch-permission)
// Package: com.nekozefix.types
// Error behaviour: N/A (type definitions only — no runtime errors)

package com.nekozefix.types

sealed class SessionPhase {
    object Splash : SessionPhase()
    object Permission : SessionPhase()
    object Calibration : SessionPhase()
    object Monitoring : SessionPhase()
}

data class Keypoint(val id: Int, val x: Float, val y: Float, val confidence: Float)

data class PoseFrame(val timestamp: Long, val keypoints: List<Keypoint>, val presence: DetectionPresence)

data class PostureVerdict(val id: String, val verdict: DisplayedPosture, val timestamp: Long)

data class ReferenceVector(val gravity: FloatArray, val shoulderLine: FloatArray, val imageVertical: FloatArray)

data class CalibrationProgress(val elapsedSeconds: Float, val samples: Int)

data class SessionSnapshot(val phase: SessionPhase, val verdict: DisplayedPosture, val timestamp: Long)

enum class CameraPosition { FRONT, BACK }

enum class CameraAuthorization { GRANTED, DENIED, NOT_DETERMINED }

enum class DetectionPresence { DETECTED, NOT_DETECTED }

enum class DisplayedPosture { GOOD, SLOUCH, NOT_DETECTED }

enum class MotionUpdateFrequency { HZ_30, HZ_15, HZ_10 }
```

**Ownership:** U1 owns this contract. Breaking changes to any type require coordinated updates across all consuming units (Q4: A). Additive changes are safe — consumers ignore unknown enum values or fields.

### C-02: Type definitions — U1 → U3

All shared type definitions (CalibrationProgress, SessionSnapshot, etc. used by CalibrationLogic and TimedConditionGate) are owned by U1 and consumed by U3.

```kotlin
// Contract C-02 — Provider: U1 (u-types) — Consumer: U3 (u2-calibration)
// Package: com.nekozefix.types
// Error behaviour: N/A (type definitions only)

package com.nekozefix.types

sealed class SessionPhase {
    object Splash : SessionPhase()
    object Permission : SessionPhase()
    object Calibration : SessionPhase()
    object Monitoring : SessionPhase()
}

data class Keypoint(val id: Int, val x: Float, val y: Float, val confidence: Float)

data class PoseFrame(val timestamp: Long, val keypoints: List<Keypoint>, val presence: DetectionPresence)

data class PostureVerdict(val id: String, val verdict: DisplayedPosture, val timestamp: Long)

data class ReferenceVector(val gravity: FloatArray, val shoulderLine: FloatArray, val imageVertical: FloatArray)

data class CalibrationProgress(val elapsedSeconds: Float, val samples: Int)

data class SessionSnapshot(val phase: SessionPhase, val verdict: DisplayedPosture, val timestamp: Long)

enum class CameraPosition { FRONT, BACK }

enum class CameraAuthorization { GRANTED, DENIED, NOT_DETERMINED }

enum class DetectionPresence { DETECTED, NOT_DETECTED }

enum class DisplayedPosture { GOOD, SLOUCH, NOT_DETECTED }

enum class MotionUpdateFrequency { HZ_30, HZ_15, HZ_10 }
```

**Ownership:** U1 owns this contract. Same versioning policy as C-01.

### C-03: Type definitions — U1 → U4

All shared type definitions (PostureVerdict, MotionUpdateFrequency, etc. used by PoseDetector, MotionService, AlertPlayer) are owned by U1 and consumed by U4.

```kotlin
// Contract C-03 — Provider: U1 (u-types) — Consumer: U4 (u3-monitoring)
// Package: com.nekozefix.types
// Error behaviour: N/A (type definitions only)

package com.nekozefix.types

sealed class SessionPhase {
    object Splash : SessionPhase()
    object Permission : SessionPhase()
    object Calibration : SessionPhase()
    object Monitoring : SessionPhase()
}

data class Keypoint(val id: Int, val x: Float, val y: Float, val confidence: Float)

data class PoseFrame(val timestamp: Long, val keypoints: List<Keypoint>, val presence: DetectionPresence)

data class PostureVerdict(val id: String, val verdict: DisplayedPosture, val timestamp: Long)

data class ReferenceVector(val gravity: FloatArray, val shoulderLine: FloatArray, val imageVertical: FloatArray)

data class CalibrationProgress(val elapsedSeconds: Float, val samples: Int)

data class SessionSnapshot(val phase: SessionPhase, val verdict: DisplayedPosture, val timestamp: Long)

enum class CameraPosition { FRONT, BACK }

enum class CameraAuthorization { GRANTED, DENIED, NOT_DETERMINED }

enum class DetectionPresence { DETECTED, NOT_DETECTED }

enum class DisplayedPosture { GOOD, SLOUCH, NOT_DETECTED }

enum class MotionUpdateFrequency { HZ_30, HZ_15, HZ_10 }
```

**Ownership:** U1 owns this contract. Same versioning policy as C-01.

### C-04: Calibration completion → session phase transition — U2 → U3

U2 (PostureSessionManager) provides the CalibrationListener callback that U3 (CalibrationLogic, TimedConditionGate) calls to report calibration completion, which transitions the session phase from calibration to monitoring. U3 imports U2's session package — consistent with the DAG edge U3→U2 (U3 depends on U2).

```kotlin
// Contract C-04 — Provider: U2 (u1-launch-permission) — Consumer: U3 (u2-calibration)
// Package: com.nekozefix.session
// Error behaviour: sealed result type returned synchronously (Q3: A)

package com.nekozefix.session

import com.nekozefix.types.SessionPhase

sealed interface CalibrationResult {
    data object Completed : CalibrationResult
    data class Failed(val reason: CalibrationFailure) : CalibrationResult
}

sealed class CalibrationFailure(val message: String) {
    object Timeout : CalibrationFailure("Calibration timed out after 5.0s")
    object Unstable : CalibrationFailure("Posture samples did not stabilize within median ±5°")
    object Dropout : CalibrationFailure("Dropout tolerance (1.0s) exceeded")
    object Cancelled : CalibrationFailure("Calibration cancelled by user")
}

interface CalibrationListener {
    fun onCalibrationResult(result: CalibrationResult)
}
```

**Error handling:** `CalibrationResult` sealed interface with `Completed` and `Failed` variants. Synchronous return — no callbacks, no timeouts at the boundary (Q1: A, Q3: A). `Timeout` covers the 5.0s calibration gate; `Unstable` covers median ±5° stability; `Dropout` covers 1.0s dropout tolerance; `Cancelled` covers user tap pause/resume (FR3.4).

**Ownership:** U2 (provider) owns this contract (Q2: A). U3 calls into U2's CalibrationListener without U2 importing U3, keeping the code-dependency direction U3→U2 consistent with the DAG and ADR-001's one-way dependency.

### C-05: Posture verdict → session state; alert fire/clear — U2 → U4

U2 (PostureSessionManager) receives posture verdicts from U2's PostureAnalyzer and commands U4's AlertPlayer to start/stop the alert loop based on slouch gate state.

```kotlin
// Contract C-05 — Provider: U2 (u1-launch-permission) — Consumer: U4 (u3-monitoring)
// Package: com.nekozefix.session
// Error behaviour: sealed result type returned synchronously (Q3: A)

package com.nekozefix.session

import com.nekozefix.types.PostureVerdict

sealed interface PostureEvent {
    data class VerdictReceived(val verdict: PostureVerdict, val timestamp: Long) : PostureEvent
    data object SlouchDetected : PostureEvent
    data object SlouchCleared : PostureEvent
}

sealed class SessionError(val message: String) {
    object CameraUnavailable : SessionError("Camera is not available")
    object SessionNotInitialized : SessionError("Session has not been initialized")
}

interface SessionController {
    fun onPostureEvent(event: PostureEvent): Result<Unit, SessionError>
    fun startAlertLoop(): Result<Unit, SessionError>
    fun stopAlertLoop(): Result<Unit, SessionError>
}
```

**Error handling:** `Result<Unit, SessionError>` returned synchronously. `SessionError` covers camera unavailability and session-not-initialized. No network timeouts (Q1: A, Q3: A).

**Ownership:** U2 (provider) owns this contract (Q2: A).

### C-06: Calibration baseline → monitoring start — U3 → U4

U3 applies the calibration baseline and U4's monitoring uses it via U2's PostureSessionManager. The baseline posture (median of accumulated samples) is passed from U3 to U4 through U2.

```kotlin
// Contract C-06 — Provider: U3 (u2-calibration) — Consumer: U4 (u3-monitoring)
// Package: com.nekozefix.calibration
// Error behaviour: sealed result type returned synchronously (Q3: A)

package com.nekozefix.calibration

import com.nekozefix.types.ReferenceVector

data class CalibrationBaseline(
    val referenceVector: ReferenceVector,
    val medianAngle: Float,
    val sampleCount: Int
)

sealed interface BaselineResult {
    data object Applied : BaselineResult
    data class Rejected(val reason: String) : BaselineResult
}

interface BaselineProvider {
    fun getBaseline(): Result<CalibrationBaseline, BaselineResult.Rejected>
}
```

**Error handling:** `Result<CalibrationBaseline, BaselineResult.Rejected>` returned synchronously. `Rejected` covers cases where calibration did not complete successfully (e.g., timeout, instability). Synchronous — no callbacks (Q1: A, Q3: A).

**Ownership:** U3 (provider) owns this contract (Q2: A).

## Contract Ownership Rules

| Rule | Policy |
|------|--------|
| Contract owner | The provider unit owns each contract (Q2: A). U1 owns C-01/C-02/C-03 (type definitions); U3 owns C-04/C-06; U2 owns C-05. |
| Breaking changes | Allowed with coordinated unit updates across all consuming units (Q4: A). Single app, single version — no per-unit semantic versioning. |
| Additive changes | Safe — consumers ignore unknown enum values or new fields in data classes. |
| Error handling | Kotlin sealed result types returned synchronously across all boundaries (Q3: A). No callbacks, no async error propagation. |
| Timeouts | None at the boundary — all calls are in-process synchronous (Q1: A). Domain-level timeouts (5.0s calibration, 5.0s slouch gate) are enforced within the owning unit's logic, not at the contract boundary. |
| Retry | No automatic retry at contract boundaries. Retry decisions (e.g., camera permission retry, calibration restart) are made by the consumer unit based on the sealed result variant. |

## Open Questions

| Contract | Question | Blocks |
|----------|----------|--------|
| C-04 | Should `CalibrationListener.onCalibrationResult` be invoked on the main thread via MainHopGate, or can it be called from any thread? | U2 session state machine, U3 calibration completion |
| C-05 | What is the exact frame rate at which `PostureEvent.VerdictReceived` is emitted during monitoring (15fps normal / 10fps dimmed per FrameThrottle)? | U4 monitoring screen update rate |
| C-06 | Should `CalibrationBaseline` include the raw sample list for debugging, or only the aggregated median/vector? | U4 monitoring display, U3 calibration data retention |

## Notes

- All six contracts are in-process synchronous Kotlin interfaces within a single monolithic Android app (Q1: A, Q4: A, Q5: A).
- No OpenAPI/AsyncAPI specs are required — there are no HTTP or event-driven boundaries.
- The type contract (C-01/C-02/C-03) is shared through U1's types library; all other units import types from U1.
- Error handling uses sealed result types (`CalibrationResult`, `SessionError`, `BaselineResult`) returned synchronously — no callbacks or async propagation (Q3: A).
- Domain-level timing gates (5.0s calibration, 5.0s slouch gate) are enforced within unit logic, not at contract boundaries — consistent with ADR-005.
