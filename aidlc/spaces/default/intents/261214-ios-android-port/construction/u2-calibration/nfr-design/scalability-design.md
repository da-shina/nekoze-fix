# Scalability Design — u2-calibration (MVP)

## Sources

- NFR1.3–NFR1.5 [nfr-requirements/scalability-requirements.md]
- NFR3 — CameraX [nfr-requirements/tech-stack-decisions.md]

## Design Decisions

| ID | Requirement | Design Solution | Rationale |
|----|-------------|-----------------|-----------|
| NFR1.3 | One concurrent calibration session (single user, single device) | Single CalibrationLogic instance owned by CalibrationView; no multi-session support | MVP is single-user mobile app |
| NFR1.4 | Posture sample ingestion at 30fps without backpressure | Frame-drop policy: if a frame is still being processed when the next arrives, skip the new frame | Keeps pipeline bounded; no unbounded queue |
| NFR1.5 | No multi-tenancy, no distributed state, no horizontal scaling | Single APK, single user, all state in process memory | Mobile MVP scope |

## Applicability Note

This unit is `ui` kind; `scalability-design` is declared for `service` kind only in `produces_kinds`. The single-device, single-user design above is the complete scalability position for u2-calibration — no service-tier scaling constructs apply.
