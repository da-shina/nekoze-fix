# NFR Requirements — Clarifying Questions (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer. Every other Unit imports types from U1. Walking-skeleton foundation.
- [unit-of-work-story-map] U1 row: infrastructure marker — types contract; no direct FR — shared infrastructure consumed by all Units.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API. 4-phase session state machine, calibration state machine, pose verdict emission, camera authorization lifecycle.
- [rules] BR1.1–BR1.12: validation/constraint/authorization rules for types (coordinate ranges, confidence ranges, timestamp monotonicity, calibration duration, phase transitions, camera authorization lifecycle, etc.)
- [requirements] NFR1–NFR9: on-device only (NFR1), minSdk 26/targetSdk 34 (NFR2), CameraX (NFR3), ML Kit (NFR4), test-after + 80% coverage (NFR5), JUnit 5 only (NFR6), Kotlin idiom (NFR7), conventional commits (NFR8), main branch (NFR9).
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.

## Q&A Summary

None yet — this is the first question set for u-types NFR Requirements.

## Q1. Performance requirements for u-types

u-types is a library unit with no runtime execution of its own — it only defines data types consumed by other Units. What performance requirements apply to u-types?

A. None — u-types has no runtime performance requirements (pure type contract, no execution)
B. Type loading must complete within 100ms at app startup
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q2. Security requirements for u-types

u-types handles no user data, no credentials, no network. It defines type definitions only (enums, data classes). What security requirements apply?

A. None beyond NFR7 (no hardcoded secrets) — u-types has no secrets, no credentials, no data protection needs
B. Type definitions must be obfuscated via ProGuard/R8
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q3. Scalability requirements for u-types

u-types is a static type contract with fixed 12 entities. What scalability requirements apply?

A. None — u-types has fixed entity count, no growth, no scaling concerns
B. Type definitions must support future entity additions without breaking changes
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q4. Reliability requirements for u-types

u-types has no runtime behavior — no failure modes of its own. What reliability requirements apply?

A. None — u-types has no runtime reliability concerns (compile-time type contract only)
B. Type definitions must never cause runtime crashes (null safety, exhaustive when)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q5. Observability requirements for u-types

u-types has no runtime execution — no logs, no metrics, no traces of its own. What observability requirements apply?

A. None — u-types has no runtime observability needs (no execution, no logging)
B. Type definitions must include debug toString() for all entities
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q6. Tech stack decisions for u-types

u-types is a Kotlin library module within a single monolithic Android app. What tech stack applies?

A. Kotlin (language), Android Gradle Plugin (build), no external dependencies beyond Android SDK — types are pure Kotlin stdlib
B. Add serialization library (Moshi/Gson) for type persistence
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: A (None — u-types has no runtime performance requirements)
- Q2: A (None beyond NFR7 — no secrets, credentials, data protection)
- Q3: A (None — fixed entity count, no growth)
- Q4: A (None — compile-time type contract only)
- Q5: A (None — no runtime execution, no logging)
- Q6: A (Kotlin, Android Gradle Plugin, no external dependencies)

- Looks correct
- Request changes

[Answer]: Looks correct
