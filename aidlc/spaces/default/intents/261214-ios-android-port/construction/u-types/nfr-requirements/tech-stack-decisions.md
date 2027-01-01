# NFR Requirements — Tech Stack Decisions (Unit: u-types)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U1 — u-types (library): Types layer — universal type contract (12 entities owned solely by PostureTypes). Zero dependencies; leaf layer.
- [functional-design] u-types defines shared type contract; no UI, no user-facing workflows, no external API. Pure data contracts.
- [contract-summary] C-01/C-02/C-03 — U1 owns type definitions contract; all types in package com.nekozefix.types; in-process synchronous; no external boundaries.

## Q&A Summary

- Q6: A (Kotlin, Android Gradle Plugin, no external dependencies)

## Tech Stack Decisions

| Decision | Selection | Rationale |
|----------|-----------|-----------|
| Language | Kotlin | Team code style (team.md Code Style: Kotlin idiom, camelCase); project mandate (project.md Mandated: conventional commits with Japanese); Android standard |
| Build system | Android Gradle Plugin | Standard Android build system; integrates with single monolithic app (Q4: single monolithic deploy) |
| External dependencies | None beyond Android SDK | u-types is pure Kotlin stdlib (enums, data classes); no serialization, no networking, no database needed (NFR1: on-device only) |
| Package | com.nekozefix.types | Aligns with contract C-01/C-02/C-03 ownership by U1 |

## Tech Stack Rationale

- **Kotlin**: The team affirms Kotlin idiom with ktlint/detekt (team.md Code Style). Kotlin's null safety and type system provide compile-time safety for pure data contracts without runtime overhead.
- **Android Gradle Plugin**: The spec repo is Markdown-only (no build system), but the Android port will use standard Android tooling. u-types is a library module within the single monolithic app.
- **No external dependencies**: u-types defines only value objects and enums. No serialization (Moshi/Gson), no networking, no database is needed because all processing is on-device (NFR1) and u-types has no runtime execution.

## Dependencies

| Dependency | Purpose | Version | Source |
|------------|---------|---------|--------|
| Kotlin stdlib | Language standard library | Bundled with Android Gradle Plugin | Android SDK |
| Android SDK | minSdk 26 / targetSdk 34 | minSdk 26, targetSdk 34 | NFR2 |

## Notes

- u-types has no external dependencies beyond the Android SDK and Kotlin stdlib.
- The single monolithic deploy model (Q4: A) means u-types ships as part of the app module, not as a separate library artifact.
- Tech stack decisions for UI units (U2, U3, U4) — CameraX, ML Kit, MediaPlayer, etc. — are covered in their respective NFR Requirements stages.
