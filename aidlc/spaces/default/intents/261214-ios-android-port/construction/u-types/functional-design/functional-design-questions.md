# Functional Design — Clarifying Questions (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [component-inventory] 21 Android components across 5 layers (DimPowerPolicy and SettingsStore excluded from MVP per ADR-008).
- [decisions] ADR-001 (5-layer one-way dependency), ADR-003 (single Types component), ADR-004 (domain purity).
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer. Every other Unit imports types from U1. Walking-skeleton foundation.
- [unit-of-work-story-map] U1 row: infrastructure marker — types contract; no direct FR — shared infrastructure consumed by all Units.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types.

## Q1. Entity completeness

u-types owns all 12 type definitions from Domain Design's PostureTypes. Should all 12 entities be captured in entities.md with their full attributes and constraints?

A. Yes — capture all 12 entities (SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency) with attributes, references, and constraints
B. No — capture only the core entities used directly by domain logic (PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q2. Business rules for u-types

u-types is a library with zero dependencies and no business logic of its own — it only defines data types. Should rules.md contain any business rules (BRx.y) for u-types?

A. Yes — add validation rules (e.g., coordinate ranges 0–100%, confidence 0.0–1.0, timestamp non-null) as BRx.y rules owned by u-types
B. No — u-types has no business rules; rules.md states "no business rules — pure type contract" with no BRx.y entries
C. Not yet defined

X. Other (please specify)

[Answer]: A (Yes)

## Q3. Frontend components

u-types is a library unit (kind: library), not a UI unit. frontend-components.md is conditional — only produced for ui kind units. Should frontend-components.md be produced for u-types?

A. No — skip frontend-components.md (library kind, no UI)
B. Yes — produce it anyway for completeness
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: A (All 12 entities with full attributes and constraints)
- Q2: A (Yes — add validation rules BRx.y for u-types: coordinate ranges 0–100%, confidence 0.0–1.0, timestamp non-null)
- Q3: A (No — skip frontend-components.md; library kind, no UI)

- Looks correct
- Request changes

[Answer]: Looks correct