# Build Instructions — Build and Test (MVP)

## Prerequisites

This spec repository is Markdown-only (see `requirements.md` Constraints: "The spec repo is Markdown-only; no build system, linter, tests, or CI within it"). The Kotlin application code produced by Code Generation lives in the Android application repository (workspace root), not in this spec repo.

The Build and Test stage cannot execute any build or test command in this environment because:

- No Gradle wrapper (`gradlew` / `settings.gradle` / `build.gradle`) is present in the spec repo.
- No Kotlin compiler (`kotlinc`) is installed.
- No Android Gradle Plugin is available.

These are environment preconditions recorded in each unit's `code-generation-plan.md` Assumptions. They are not plan deviations.

## Dependency Installation Steps (Not Applicable — Environment Limitation)

No dependency installation can be performed here. The Android application repository must provide:

- Android Gradle Plugin (AGP)
- Kotlin Gradle Plugin
- JUnit 5 (Jupiter) test framework
- ktlint / detekt (lint, per NFR7)

## Environment Setup (Not Applicable — Environment Limitation)

No local services, env vars, or config files are required by the produced Kotlin code (all processing is on-device, no network, no server, no database — NFR1). Environment setup cannot be performed in this spec repo because there is no build system.

## Build Commands (Not Executable — Environment Limitation)

The following commands are documented per unit in `unit-test-instructions.md` but **cannot be executed** in this stage environment:

| Unit | Test command (unit-scoped) |
|------|---------------------------|
| u-types | `./gradlew test --tests "com.nekozefix.types.*"` |
| u1-launch-permission | `./gradlew test --tests "com.nekozefix.ui.*" --tests "com.nekozefix.domain.*"` |
| u2-calibration | `./gradlew :app:testDebugUnitTest --tests "com.nekozefix.calibration.*"` |
| u3-monitoring | `./gradlew :app:testDebugUnitTest --tests "com.nekozefix.monitoring.*"` |

None of these commands can run because `./gradlew` does not exist in this repository.

## Build Verification Steps (Not Applicable — Environment Limitation)

Build verification cannot be performed. All units' source files are pure Kotlin stdlib (data classes, enums, sealed interfaces) with zero external dependencies except CameraX / ML Kit / MediaPlayer / Android Framework types imported from U1/U2/U3 contracts (C-01–C-06), which are type definitions only.

## Troubleshooting Common Build Issues

| Issue | Cause | Workaround |
|-------|-------|------------|
| `./gradlew: command not found` | No Gradle wrapper in spec repo | Add Android Gradle Plugin + Kotlin Gradle Plugin to the application repo's `build.gradle` / `settings.gradle`, then run from the application repo root |
| `kotlinc: command not found` | No Kotlin compiler installed | Install Kotlin compiler via SDKMAN or add Kotlin Gradle Plugin |
| Test command exits non-zero on coverage threshold only | Full-suite coverage below 80% floor | Build and Test checks the floor on the assembled project suite; not a per-unit failure |

## Notes

- This stage produces instruction artefacts only (`build-instructions.md`, `build-and-test-summary.md`, `test-results.md`, `cross-unit-traceability.md`, `integration-test-instructions.md`). No code is built or deployed from this stage.
- CI Pipeline obligation: The approved plan does not run CI Pipeline (`ci-pipeline` is not an EXECUTE stage in `aidlc-state.md`), so the "Run the selected tests in CI before merge" Testing Contract line is **N/A** — not applicable, never a failure.
- Coverage floor: 80% line coverage (NFR5, mvp scope) is measured by Build and Test on the full assembled test suite. Cannot be measured here because no test runner exists in this environment.
