# Security Requirements — u2-calibration (MVP)

## Sources

- NFR1 — On-device processing only; no network, server, database [requirements.md, project.md Mandated]
- project.md Forbidden — no hardcoded credentials/API keys/secrets
- Contract C-02 — U1 → U3 shared types library [contract-summary.md]

## Requirements

| ID | Requirement | Target | Source |
|----|-------------|--------|--------|
| NFR1.1 | All posture detection and analysis runs on-device; no network access | Zero network calls | NFR1 |
| NFR1.2 | No server or database dependencies in u2-calibration | Zero server/DB components | NFR1 |
| NFR7.1 | No hardcoded credentials, API keys, or secrets in CalibrationView, CalibrationLogic, TimedConditionGate | Zero hardcoded secrets | project.md Forbidden |
| NFR7.2 | Calibration result data (CalibrationProgress, SessionSnapshot) stays within process memory; no persistent storage | No disk persistence of calibration data | NFR1 |
| C-02.1 | U3 consumes CalibrationProgress and SessionSnapshot only via U1's shared types library | Types imported from U1 only | contract-summary C-02 |
