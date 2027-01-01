# NFR Design — Security Design (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer.
- [nfr-requirements] NFR7 applied: SEC1.1 (no hardcoded secrets). SEC1.2 (no runtime secrets storage) attributed to NFR1 (on-device only) and project.md Forbidden. Tech stack: Kotlin, Android Gradle Plugin, no external dependencies. Package com.nekozefix.types.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.

## Q&A Summary

- Q1: A (None — u-types is a compile-time type contract with no security boundary)

## Security Design

u-types has no runtime execution, no authentication, no authorization boundaries, no data protection needs beyond NFR7. No security design beyond SEC1.1/SEC1.2 applies.

| ID | Statement | Design Decision | Rationale | Source |
|----|-----------|-----------------|-----------|--------|
| SD-SEC1.1 | No hardcoded secrets, API keys, or credentials in type definitions | Compile-time type validation via Kotlin type system and detekt rules | u-types defines only pure Kotlin stdlib types (enums, data classes); no runtime secrets | SEC1.1 (NFR7) |
| SD-SEC1.2 | No runtime secrets storage — u-types does not persist or transmit any data | No persistence or transmission logic in type definitions | u-types is a compile-time type contract with no runtime behavior | SEC1.2 (NFR1) |

## Security Design Notes

- **Authentication**: Not applicable — u-types has no users, no login, no auth boundaries.
- **Authorization**: Not applicable — u-types has no access control, no roles, no permissions beyond Kotlin type visibility.
- **Data protection**: Not applicable — u-types defines no persistent data, no user data, no sensitive data.
- **Encryption**: Not applicable — u-types handles no data at rest or in transit.
- **Secrets management**: Not applicable — u-types has no secrets to manage.
- **Compliance**: Not applicable — u-types is a pure type contract with no regulatory data handling.
- **Threat considerations**: None identified — u-types has no attack surface (no network, no I/O, no user input).

If secrets are needed at runtime (e.g., alert sound resource), they are handled by U4 (AlertPlayer), not u-types.
- The security design above derives from security-requirements.md (SEC1.1, SEC1.2 under NFR7), tech-stack-decisions.md (Kotlin, Android Gradle Plugin, no external dependencies), and functional-spec.md (session phase state machine, calibration state machine, pose verdict emission, camera authorization lifecycle); no additional security boundary is introduced by u-types beyond NFR7.
