# NFR Requirements — Security Requirements (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API. Pure data contracts.
- [rules] BR1.1–BR1.12: validation/constraint/authorization rules for types.
- [requirements] NFR1–NFR9; NFR7 — Code style: Kotlin idiom, ktlint/detekt, camelCase, no hardcoded secrets.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.

## Q&A Summary

- Q2: A (None beyond NFR7 — no secrets, credentials, data protection)

## Security Requirements

u-types is a library unit that defines only pure data type definitions (enums, data classes). It has no runtime execution, no user data, no credentials, no network, and no external API surface. The only applicable security requirement is NFR7: no hardcoded secrets.

| ID | Statement | Category | Applies To | Trigger | Logic | Violation Behavior | Source |
|----|-----------|----------|------------|---------|-------|-------------------|--------|
| SEC1.1 | No hardcoded secrets, API keys, or credentials in type definitions | validation | All entity attributes, all rule logic | On type definition creation or update | IF any string literal matches secret/key/credential pattern THEN reject with hardcoded_secret error | Reject the type definition; log security error | NFR7 (project.md Forbidden) |
| SEC1.2 | No runtime secrets storage — u-types does not persist or transmit any data | constraint | All entities | On entity definition | IF any entity references secret storage, keychain, preferences, or network THEN reject with runtime_secret error | Reject the entity definition; log security error | NFR1 (on-device only), project.md Forbidden |

## Security Analysis

- **Authentication**: Not applicable — u-types has no users, no login, no auth boundaries.
- **Authorization**: Not applicable — u-types has no access control, no roles, no permissions beyond Kotlin type visibility.
- **Data protection**: Not applicable — u-types defines no persistent data, no user data, no sensitive data.
- **Compliance**: Not applicable — u-types is a pure type contract with no regulatory data handling.
- **Threat considerations**: None identified — u-types has no attack surface (no network, no I/O, no user input).

## Notes

- u-types has zero security requirements beyond NFR7 because it is a compile-time type contract with no runtime behavior.
- All type definitions are pure Kotlin stdlib types (enums, data classes, primitives) with no secrets.
- If secrets are needed at runtime (e.g., alert sound resource), they are handled by U4 (AlertPlayer), not u-types.
- The security requirements above are derived from the functional design functional-spec.md session phase state machine, calibration state machine, pose verdict emission, and camera authorization lifecycle; no additional security boundary is introduced by u-types beyond NFR7.
