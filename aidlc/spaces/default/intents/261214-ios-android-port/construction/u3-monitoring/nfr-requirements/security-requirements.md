# Security Requirements — u3-monitoring (MVP)

## Sources

- NFR1 — On-device processing only; no network, server, database [requirements.md, project.md Mandated]
- project.md Forbidden — no hardcoded credentials/API keys/secrets
- Contract C-03 — U1 → U4 shared types library [contract-summary.md]
- Contract C-05 — U2 → U4 PostureEvent / SessionController [contract-summary.md]

## Requirements

| ID | Requirement | Target | Source |
|----|-------------|--------|--------|
| NFR1.1 | All posture detection and analysis runs on-device; no network access | Zero network calls | NFR1 |
| NFR1.2 | No server or database dependencies in u3-monitoring | Zero server/DB components | NFR1 |
| NFR7.1 | No hardcoded credentials, API keys, or secrets in MonitorView, AlertPlayer, ProlongedAbsenceTracker | Zero hardcoded secrets | project.md Forbidden |
| NFR7.2 | Monitoring verdict data (PostureVerdict, SessionSnapshot) stays within process memory; no persistent storage | No disk persistence of monitoring data | NFR1 |
| C-03.1 | U4 consumes PostureVerdict, MotionUpdateFrequency etc. via U1's shared types library | Types imported from U1 only | contract-summary C-03 |
| C-05.1 | U4 receives PostureEvent via U2's SessionController interface | Interface imported from U2 only | contract-summary C-05 |
