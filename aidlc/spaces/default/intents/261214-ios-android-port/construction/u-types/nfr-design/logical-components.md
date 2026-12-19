# NFR Design — Logical Components (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer. Walking-skeleton foundation.
- [nfr-requirements] NFR7 applied: SEC1.1 (no hardcoded secrets), SEC1.2 (no runtime secrets storage). Tech stack: Kotlin, Android Gradle Plugin, no external dependencies. Package com.nekozefix.types.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API. 12 entities: SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.

## Q&A Summary

- Q2: A (Single logical component: PostureTypes — universal type contract, leaf layer, no failure domain)

## Logical Component Design

u-types is a single library component with no failure domains and no blast radius. The logical component inventory is:

| Logical Component | Kind | Failure Domain | Blast Radius | Shared Resources | Isolation Strategy |
|-------------------|------|----------------|--------------|------------------|---------------------|
| PostureTypes | library | None (compile-time only) | None — types are consumed by all units but do not execute | None (pure data contract) | None required — leaf layer, zero dependencies |

## Logical Component Inventory

| Component | Package | Entities | Dependents | Isolation |
|-----------|---------|----------|------------|-----------|
| PostureTypes | com.nekozefix.types | SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency | U2 (u1-launch-permission), U3 (u2-calibration), U4 (u3-monitoring) | Compile-time only; no runtime isolation needed |

## Notes

- u-types has a single logical component (PostureTypes) with no failure domain and no blast radius — it is a pure data contract consumed at compile time by all other Units.
- No service isolation, failover, or backup strategy is needed for u-types.
- Logical component boundaries align with the Types layer in the 5-layer one-way dependency (ADR-001): UI → Session → Services → Domain → Types.
- Since u-types owns no runtime state, there are no health checks, graceful degradation, or data durability concerns.
