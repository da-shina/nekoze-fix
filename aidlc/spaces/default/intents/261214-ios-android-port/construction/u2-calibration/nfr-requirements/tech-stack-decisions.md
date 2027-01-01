# Tech Stack Decisions — u2-calibration (MVP)

## Sources

- NFR2 — Android SDK minSdk 26 / targetSdk 34 [requirements.md]
- NFR3 — CameraX for camera capture [requirements.md]
- NFR4 — ML Kit Pose Detection via CameraX MLKit integration [requirements.md]
- NFR6 — JUnit 5 for unit tests; no UI tests for MVP [requirements.md]
- NFR7 — Kotlin idiom, ktlint/detekt, camelCase, no hardcoded secrets [requirements.md]
- ADR-004 — Domain purity [contract-summary.md]

## Decisions

| Decision | Value | Rationale |
|----------|-------|-----------|
| Language | Kotlin | NFR7, team.md Code Style; Android idiom |
| Min SDK | 26 (Android 8.0 Oreo) | NFR2 |
| Target SDK | 34 (Android 14) | NFR2 |
| Camera library | CameraX | NFR3, lifecycle-aware camera management |
| Pose detection | ML Kit Pose Detection via CameraX MLKit integration | NFR4 |
| Test framework | JUnit 5 only; no UI tests for MVP | NFR6 |
| Formatter | ktlint / Google Java Format | NFR7 |
| Linter | detekt | NFR7 |
| Build system | None in spec repo (Markdown-only); Android build in application repo | requirements.md Constraints |
| Domain layer | Pure Kotlin, no Services references, value-passed gravity/reference-vector | project.md Mandated (ADR-004) |
