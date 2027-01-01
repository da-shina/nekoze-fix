# Security Design — u3-monitoring (MVP)

## Sources

- NFR1.1–NFR1.2 [nfr-requirements/security-requirements.md]
- NFR7.1–NFR7.2 [nfr-requirements/security-requirements.md]
- project.md Mandated: on-device processing only; no network, server, database
- project.md Forbidden: no hardcoded credentials/API keys/secrets
- Contract C-03 [contract-summary.md]
- Contract C-05 [contract-summary.md]

## Design Decisions

| ID | Requirement | Design Solution | Rationale |
|----|-------------|-----------------|-----------|
| NFR1.1 | All posture detection on-device; zero network calls | MonitorView, PoseDetector integration, AlertPlayer have no network dependencies; CameraX + ML Kit run locally | NFR1 mandates on-device only |
| NFR1.2 | No server or database dependencies | No Room, no SQLite, no HTTP client in u3-monitoring; all state in memory | On-device, no persistence |
| NFR7.1 | Zero hardcoded secrets | No API keys, credentials, or tokens in MonitorView, AlertPlayer; alert sound raw resource is bundled, not a secret | project.md Forbidden |
| NFR7.2 | Monitoring data stays in memory; no disk persistence | PostureVerdict, SessionSnapshot held as Kotlin data objects in process memory only; no file writes | NFR1 on-device, no persistence |
| C-03.1 | U4 consumes types via U1's shared types library | PostureVerdict, MotionUpdateFrequency imported from com.nekozefix.types (U1); no type redefinition | Contract C-03 ownership |
| C-05.1 | U4 receives PostureEvent via U2's SessionController interface | onPostureEvent, startAlertLoop, stopAlertLoop imported from com.nekozefix.session (U2) | Contract C-05 ownership |

### C-05 Error-Path Handling Policy

Per contract C-05 (contract-summary.md), all SessionController calls return `Result<Unit, SessionError>` synchronously with no automatic retry at the boundary. U4's error-path policy:

- **startAlertLoop / stopAlertLoop failure**: On `SessionError` (CameraUnavailable, SessionNotInitialized), U4 logs the error and leaves the alert in its current state (inactive if start failed, active if stop failed). No retry; no alert sound is played on error. The error is not propagated to the UI as a crash; MonitorView may reflect alert state via AlertStateBanner showing the last known state.
- **onPostureEvent SessionError propagation**: If U2's PostureSessionManager returns `SessionError` for a `PostureEvent`, U4 does not retry and does not re-emit the event. The slouch gate state is unchanged; no alert fires on error. Errors are logged only.
- **No retry policy**: Consistent with contract-summary.md ("No automatic retry at contract boundaries"). Retry decisions, if any, are made by the owning unit (U2) based on the sealed result variant.

## Security Patterns Applied

- **Defense in depth (on-device)**: no network surface means no network attack surface; data never leaves the process
- **Zero secrets**: nothing to leak — no keys, tokens, or credentials in code
- **Memory-only monitoring state**: verdicts and snapshot vanish when process ends; no persisted PII or posture data

## Code Snippets (illustrative, ≤15 lines)

```kotlin
// Monitoring state held in memory only — no persistence path
data class MonitoringStateInMemory(
    val verdict: DisplayedPosture,
    val snapshot: SessionSnapshot?,
    val alertActive: Boolean = false
)
// No companion object writing to file/preferences
```
