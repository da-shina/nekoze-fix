# Security Design — u2-calibration (MVP)

## Sources

- NFR1.1–NFR1.2 [nfr-requirements/security-requirements.md]
- NFR7.1–NFR7.2 [nfr-requirements/security-requirements.md]
- project.md Mandated: on-device processing only; no network, server, database
- project.md Forbidden: no hardcoded credentials/API keys/secrets
- Contract C-02 [contract-summary.md]

## Design Decisions

| ID | Requirement | Design Solution | Rationale |
|----|-------------|-----------------|-----------|
| NFR1.1 | All posture detection on-device; zero network calls | CalibrationLogic, TimedConditionGate, CalibrationView have no network dependencies; CameraX + ML Kit run locally | NFR1 mandates on-device only |
| NFR1.2 | No server or database dependencies | No Room, no SQLite, no retrofit/HTTP client in u2-calibration; all state in memory | On-device, no persistence |
| NFR7.1 | Zero hardcoded secrets | No API keys, credentials, or tokens in CalibrationView, CalibrationLogic, TimedConditionGate; alert sound raw resource is bundled, not a secret | project.md Forbidden |
| NFR7.2 | Calibration data stays in memory; no disk persistence | CalibrationProgress and SessionSnapshot held as Kotlin data objects in process memory only; no file writes, no SharedPreferences for calibration results | NFR1 on-device, no persistence |
| C-02.1 | U3 consumes types via U1's shared types library | CalibrationProgress, SessionSnapshot imported from com.nekozefix.types (U1); no type redefinition in u2-calibration | Contract C-02 ownership |

## Security Patterns Applied

- **Defense in depth (on-device)**: no network surface means no network attack surface; data never leaves the process
- **Zero secrets**: nothing to leak — no keys, tokens, or credentials in code
- **Memory-only calibration state**: calibration results vanish when the process ends; no persisted PII or posture data

## Code Snippets (illustrative, ≤15 lines)

```kotlin
// Calibration data held in memory only — no persistence path
data class CalibrationStateInMemory(
    val progress: CalibrationProgress,
    val snapshot: SessionSnapshot?,
    val baselineApplied: Boolean = false
)
// No companion object writing to file/preferences
```
