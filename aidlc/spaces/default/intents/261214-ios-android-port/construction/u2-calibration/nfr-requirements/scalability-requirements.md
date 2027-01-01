# Scalability Requirements — u2-calibration (MVP)

## Sources

- NFR1 — On-device processing only [requirements.md, project.md Mandated]
- Scope: MVP single-user mobile app [requirements.md]

## Requirements

| ID | Requirement | Target | Source |
|----|-------------|--------|--------|
| NFR1.3 | CalibrationLogic handles one concurrent calibration session (single user, single device) | 1 concurrent session | NFR1 |
| NFR1.4 | Posture sample ingestion scales to CameraX 30fps input without backpressure buildup | 30fps sustained | NFR3, NFR4 |
| NFR1.5 | No multi-tenancy, no distributed state, no horizontal scaling concerns — single APK, single user | N/A (single device) | NFR1, MVP scope |
