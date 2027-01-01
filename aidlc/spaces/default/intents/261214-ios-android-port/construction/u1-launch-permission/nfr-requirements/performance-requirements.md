# NFR Requirements — Performance Requirements (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment (PostureAnalyzer).
- [requirements] NFR1–NFR9 from requirements-analysis/requirements.md.
- [functional-spec] Session phase state machine, PostureAnalyzer domain logic, and view transitions defined in functional-spec.md (BR2.1–BR2.10).
- [rules] Business rules BR2.1–BR2.10 defined in rules.md govern performance-relevant transitions (camera permission, session phase, background/foreground).

## Performance Requirements

| ID | Statement | Category | Applies To | Trigger | Logic | Violation Behavior | Source |
|----|-----------|----------|------------|---------|-------|-------------------|--------|
| NFR5.1 | Unit test execution completes within reasonable time for 12+ test files per unit | performance | Test suite | On test run | IF total test time > 60s THEN warn | Warn developer; optimize slow tests | NFR5 (team.md Testing Posture) |

## Performance Targets

- **App launch to splash display**: < 500ms on minSdk 26 device (NFR2)
- **Camera permission request → result callback**: < 2s (Android permission system)
- **Session phase transition (setPhase)**: < 16ms (single frame at 60fps)
- **PostureAnalyzer verdict computation**: < 33ms per frame (30fps budget per MotionUpdateFrequency.HZ_30)
- **View switch on phase change**: < 100ms (imperceptible to user)

## Resource Constraints

- **Memory**: PostureAnalyzer and ViewTransition objects are short-lived; no persistent data structures beyond SessionSnapshot (NFR1 on-device only)
- **CPU**: Pure domain logic in PostureAnalyzer (shoulder-ear angle, forward-protrusion distance) runs on main thread via MainHopGate serialization; must not block UI
- **Battery**: CameraX lifecycle managed by CameraSessionManager — camera released when not in active phase (BR2.9 background pause)

## Notes

- All processing is on-device (NFR1); no network, server, or database latency involved.
- Performance targets are quantitative and measurable for CI verification (NFR5 80% line coverage floor + CI execution before merge).
