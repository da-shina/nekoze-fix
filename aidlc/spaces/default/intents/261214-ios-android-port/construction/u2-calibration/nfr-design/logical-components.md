# Logical Components — u2-calibration (MVP)

## Sources

- Functional design: CalibrationView, CalibrationLogic, TimedConditionGate [functional-spec.md]
- Contract C-02 [contract-summary.md]
- ADR-001 (5-layer one-way dependency), ADR-004 (domain purity) [contract-summary.md]

## Component Inventory

| Component | Kind | Responsibility | Dependencies | Failure Domain |
|-----------|------|----------------|--------------|----------------|
| CalibrationView | UI | Calibration screen; renders posture indicator; starts/pauses/resumes calibration | CameraX preview, CalibrationLogic, TimedConditionGate | UI thread; frame drops degrade UX only |
| CalibrationLogic | Domain | Pure posture accumulation; median ±5° stability; 5.0s stable accumulation detection | Value types from U1 (ReferenceVector, gravity) via C-02 | Pure domain; no I/O, no network |
| TimedConditionGate | Domain | Generic timed condition gate; fires once at required duration | Monotonic clock only | Pure domain; deterministic |

## Boundaries and Blast Radius

- **CalibrationView → CalibrationLogic**: one-way, value-passed posture samples (ADR-004 domain purity). View owns UI state; Logic owns domain state.
- **CalibrationLogic → U2 (PostureSessionManager)**: via C-04 CalibrationListener.onCalibrationResult(Completed). U3 calls into U2; U2 does not import U3. DAG edge U3→U2 preserved.
- **Blast radius**: A defect in CalibrationLogic/TimedConditionGate affects calibration accuracy and phase transition only; Permission and Monitoring phases are isolated.

## Shared Resources

- CameraX preview stream shared with CalibrationView; exclusive during calibration.
- No shared database, no shared preferences, no network (NFR1).

## Bridges to Infrastructure Design

Logical component boundaries above indicate where NFR patterns apply:
- Performance: CalibrationView lazy inflation, circular buffer in CalibrationLogic
- Security: memory-only state, no persistence
- Reliability: exactly-once gate, sealed CalibrationResult
- Observability: JUnit 5 tests (NFR5/NFR6), no production instrumentation (MVP)
