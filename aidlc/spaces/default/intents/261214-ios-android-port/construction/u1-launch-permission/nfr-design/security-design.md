# NFR Design — Security Design (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment (PostureAnalyzer).
- [security-requirements] SEC1.1 no hardcoded secrets; SEC1.2 no runtime secrets storage.
- [tech-stack-decisions] Kotlin, Gradle, CameraX, ML Kit, JUnit 5, minSdk 26/targetSdk 34, MediaPlayer.
- [functional-spec] Session phase state machine, camera permission lifecycle.

## Security Design

### Authentication Approach

- **Not applicable** — u1-launch-permission has no users, no login, no auth boundaries beyond camera permission (Android system-managed).
- Camera permission is granted by the Android OS; the app reads `CameraAuthorization.status` (GRANTED/DENIED/NOT_DETERMINED) and reacts per BR2.3–BR2.6.

### Authorization Model

- **Camera authorization**: Android system-managed via CameraX; app enforces lifecycle transitions (BR2.4 granted → calibration, BR2.5 denied → retry/settings, BR2.6 not_determined → wait/retry).
- **Session phase**: setPhase is the sole write path (BR2.7); exactly one phase active at a time (BR2.8).

### Encryption Design

- **Not applicable** — u1-launch-permission defines no persistent data, no user data, no sensitive data. All processing is on-device (NFR1). No encryption at rest or in transit needed.

### Input Validation Strategy

- **Camera permission input**: Validated against CameraAuthorization enum values (GRANTED/DENIED/NOT_DETERMINED); any other value rejected.
- **Session phase input**: Validated against SessionPhase enum values (splash/permission/calibration/monitoring); transitions only via setPhase.

### Secrets Management

- **SEC1.1**: No hardcoded secrets, API keys, or credentials in type definitions or UI code. All type definitions are pure Kotlin stdlib (enums, data classes, primitives).
- **SEC1.2**: No runtime secrets storage — u1-launch-permission does not persist or transmit any data. No keychain, SharedPreferences, or network references.

### Compliance Controls

- **Not applicable** — u1-launch-permission is a UI/Session unit with no regulatory data handling (on-device posture detection only).

## Threat Considerations

- **Network attack surface**: None — no network access (NFR1 on-device only).
- **I/O attack surface**: Limited to camera permission (Android system-mediated); no file I/O in this unit.
- **User input**: Limited to camera permission grant/deny and retry/settings buttons; no arbitrary user input.

## Notes

- u1-launch-permission has zero security requirements beyond NFR7 and SEC1.1/SEC1.2 because it is a UI/Session unit with on-device-only processing.
- Camera permission state is managed by Android system; app only reads `CameraAuthorization.status` and reacts per BR2.4/BR2.5/BR2.6.
