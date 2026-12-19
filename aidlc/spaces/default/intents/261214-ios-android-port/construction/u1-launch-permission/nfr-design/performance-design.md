# NFR Design — Performance Design (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment (PostureAnalyzer).
- [performance-requirements] NFR5.1 test execution time; launch < 500ms; permission callback < 2s; setPhase < 16ms; PostureAnalyzer verdict < 33ms; view switch < 100ms.
- [security-requirements] SEC1.1 no hardcoded secrets; SEC1.2 no runtime secrets storage.
- [tech-stack-decisions] Kotlin, Gradle, CameraX, ML Kit, JUnit 5, minSdk 26/targetSdk 34, MediaPlayer.
- [functional-spec] Session phase state machine, PostureAnalyzer domain logic, view transitions.

## Performance Design

### Caching Architecture

- **SessionPhase cache**: Single in-memory reference held by PostureSessionManager; no persistence (NFR1 on-device only). Invalidated only on phase transition via setPhase.
- **CameraAuthorization cache**: Single enum value in memory; refreshed only on Android permission callback. No disk persistence (SEC1.2).
- **PostureVerdict cache**: Last verdict held by PostureSessionManager for UI overlay; overwritten on each new PoseFrame. No history retained.

### Optimization Strategies

- **setPhase performance**: O(1) phase switch; single SessionPhase object swapped atomically; target < 16ms (one 60fps frame).
- **PostureAnalyzer performance**: Pure Kotlin math (shoulder-ear angle, forward-protrusion distance); no allocations per frame beyond the verdict data class; target < 33ms per frame at 30fps.
- **View switch performance**: RootView recomputes currentView from SessionPhase; target < 100ms; no layout recursion.

### Resource Pooling

- **CameraSessionManager**: Single CameraX camera instance shared across phases; released on background (BR2.9) to save battery; reacquired on foreground.
- **PostureSessionManager**: Single instance owned by NekozeFixApp, injected into RootView; no per-frame allocation.

### Performance Budgets

| Metric | Target | Source |
|--------|--------|--------|
| App launch to splash display | < 500ms | NFR2 |
| Camera permission request → callback | < 2s | Android permission system |
| Session phase transition (setPhase) | < 16ms | 60fps frame budget |
| PostureAnalyzer verdict computation | < 33ms | 30fps (MotionUpdateFrequency.HZ_30) |
| View switch on phase change | < 100ms | Imperceptible to user |
| Test suite execution (NFR5.1) | < 60s | NFR5 (team.md Testing Posture) |

## Notes

- All processing is on-device (NFR1); no network, server, or database latency involved.
- No persistent data structures beyond SessionSnapshot (NFR1 on-device only).
- Performance targets are quantitative and measurable for CI verification (NFR5 80% line coverage floor + CI execution before merge).
