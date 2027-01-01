# Code Summary — Unit u1-launch-permission (Code Generation)

## Files created (production code)

| # | Path | Kind | Traces to |
|---|------|------|-----------|
| 1 | `src/main/java/com/nekozefix/ui/RootView.kt` | Phase-based view switching + background/foreground lifecycle | FR1.1, FR1.2, FR6.1, FR6.2; BR2.1, BR2.2, BR2.9, BR2.10 |
| 2 | `src/main/java/com/nekozefix/ui/SplashView.kt` | Idle-phase screen with Start calibration button | FR1.1; BR2.1 |
| 3 | `src/main/java/com/nekozefix/ui/PermissionView.kt` | Camera permission request; denied → retry/settings; not-determined → wait/retry | FR2, FR2.1–FR2.4; BR2.3–BR2.6 |
| 4 | `src/main/java/com/nekozefix/session/PostureSessionManager.kt` | 4-phase session state machine; setPhase sole write path | FR1, FR1.1, FR1.2; BR2.7, BR2.8 |
| 5 | `src/main/java/com/nekozefix/camera/CameraPermissionManager.kt` | Camera permission request lifecycle (CameraX-oriented) | FR2.1; BR2.3 |
| 6 | `src/main/java/com/nekozefix/domain/PostureAnalyzer.kt` | Pure domain posture judgment (no Services references) | BR1.9; ADR-004 |

## Files created (unit tests, JUnit 5)

| # | Path | Count |
|---|------|-------|
| 7 | `src/test/java/com/nekozefix/ui/RootViewTest.kt` | 8 |
| 8 | `src/test/java/com/nekozefix/ui/SplashViewTest.kt` | 8 |
| 9 | `src/test/java/com/nekozefix/ui/PermissionViewTest.kt` | 8 |
| 10 | `src/test/java/com/nekozefix/domain/PostureAnalyzerTest.kt` | 8 |

## Consumed design artifacts

- `functional-spec.md` — session phase state machine, camera permission lifecycle, background/foreground resume, PostureAnalyzer domain logic.
- `rules.md` — BR2.1–BR2.10 business rules.
- `entities.md` — SessionPhase, CameraAuthorization, PostureVerdict, SessionSnapshot (U1, per C-01), PermissionFlow, ViewTransition (unit-local).
- `contract-summary.md` — C-01: U1 owns types; U2 consumes all types from `com.nekozefix.types`.
- `performance-design.md` — setPhase < 16ms; PostureAnalyzer verdict < 33ms; view switch < 100ms; launch < 500ms.
- `security-design.md` — SEC1.1/SEC1.2 (no hardcoded secrets, no runtime secrets storage).
- `unit-of-work.md` — U2 depends on U1 (u-types); walking-skeleton slice.
- `requirements.md` — FR1–FR6, NFR1–NFR9.

## Key decisions

1. **Types consumed from U1 (contract C-01)** — `SessionPhase`, `CameraAuthorization`, `PostureVerdict`, `SessionSnapshot`, `Keypoint`, `PoseFrame`, `ReferenceVector`, `DisplayedPosture`, `DetectionPresence` are all imported from `com.nekozefix.types` (U1-owned). `PermissionFlow` and `ViewTransition` are unit-local workflow entities (no Services references).
2. **Domain purity (ADR-004)** — `PostureAnalyzer` has no `Services` references; gravity/reference-vector data passed by value via `ReferenceVector`.
3. **setPhase sole write path (BR2.7)** — `PostureSessionManager._phase` is private; only `setPhase` writes it. Exactly one phase active at a time (BR2.8).
4. **CameraX-oriented permission lifecycle** — `CameraPermissionManager` models `CameraAuthorization` status transitions (`GRANTED` → calibration, `DENIED` → retry/settings, `NOT_DETERMINED` → wait/retry) per BR2.3–BR2.6; actual Android dialog delegated to CameraX/system.
5. **No hardcoded secrets (SEC1.1, SEC1.2)** — pure Kotlin stdlib only; no keys, credentials, or storage.
6. **data-testid attributes** — added to interactive UI elements (`ViewId`, `SplashView.startButtonDataTestId`, `PermissionView` request/retry/settings buttons) for test automation.
7. **Performance budgets** — O(1) phase switch, single in-memory `SessionPhase`, pure Kotlin math for posture judgment, no per-frame allocation.

## Test coverage summary

- Standard strategy: 8 tests per component (5–8 per Standard strategy), happy path + error/edge cases.
- RootView: launch transition, all four phase→view mappings, foreground-without-monitoring stays, dataTestId non-blank.
- SplashView: start button dataTestId, null default callback, callback invoked/replaced/multiple clicks, no-throw when unset, non-null instance, distinct dataTestId.
- PermissionView: granted/denied/notDetermined content, all three dataTestIds, all three callbacks, no-throw when unset.
- PostureAnalyzer: good posture (small angle), slouch (ear protrudes), not_detected (NOT_DETECTED presence), not_detected (DETECTED+empty keypoints), verdict id/timestamp, zero timestamp, missing ear falls back to GOOD.

## Tests written but not executed

No Kotlin/Gradle toolchain is installed in this environment (`kotlinc`, `gradle`, `./gradlew` unavailable), so JUnit 5 tests could not be run. The exact unit-scoped command from `unit-test-instructions.md` is:

```
./gradlew test --tests "com.nekozefix.ui.*" --tests "com.nekozefix.domain.*"
```

This should be run by Build and Test once the toolchain is available; 80% line coverage floor (NFR5, mvp scope) applies on the full suite.

## Deviations from plan

- None. All 10 source files plus `code-summary.md`, `source-manifest.json`, and `traceability.json` were produced per the plan. The `null` reference test originally drafted for `PostureAnalyzer` was replaced with a "missing ear falls back to GOOD" test because `ReferenceVector` is unused in `analyze` (no NPE path exists); this preserves 8 tests with happy-path + edge coverage.
