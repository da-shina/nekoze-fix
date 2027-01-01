# NFR Requirements — Clarifying Questions (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment.
- [contract-summary] C-01 — U1 owns type definitions contract; U2 consumes all types from U1.
- [requirements] NFR1–NFR9 all defined in inception/requirements-analysis/requirements.md.

## Q1. NFR targets for u1-launch-permission

All NFR1–NFR9 are already defined in requirements-analysis/requirements.md:
- NFR1: On-device processing only (no network, server, database)
- NFR2: Android SDK minSdk 26 / targetSdk 34
- NFR3: CameraX for camera capture
- NFR4: ML Kit Pose Detection via CameraX
- NFR5: Test-after, 80% line coverage floor
- NFR6: JUnit 5 unit tests only, no UI tests
- NFR7: Kotlin idiom, ktlint/detekt, camelCase, no hardcoded secrets
- NFR8: Conventional commit prefixes with Japanese description
- NFR9: Integration branch main, trunk-based GitHub Flow

Are there any NFR targets that need unit-specific clarification for u1-launch-permission beyond requirements.md?

A. No — all NFR targets are defined in requirements.md; proceed with derivation
B. Yes — unit-specific clarification needed
C. Not yet defined

[Answer]: A — All NFR targets defined in requirements.md; proceed with derivation for u1-launch-permission.
