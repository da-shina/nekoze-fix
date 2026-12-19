# Unit Dependency DAG — NekozeFix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [component-inventory] 21 Android components across 5 layers (DimPowerPolicy and SettingsStore excluded from MVP per ADR-008).
- [decisions] ADR-001 (5-layer one-way dependency), ADR-008/009 (MVP exclusions, intra-Session coordination via shared state).
- [requirements] FR1–FR6, NFR1–NFR9.

## Q&A Summary

- Q3: A — Yes — Units with no dependency edge may be built in parallel in separate project copies.
- Q4: A — Single monolithic deploy — all Units ship together as one Android app.

## Dependency DAG (prose)

The dependency DAG between Units is cycle-free. A Unit depends on every Unit whose code its own code or tests need to build or pass.

- **U1 (u-types)** — leaf layer, no dependencies. Every other Unit depends on U1.
- **U2 (u1-launch-permission)** — depends on U1 for all type definitions. Session state machine and camera permission flow import types from U1.
- **U3 (u2-calibration)** — depends on U1 (types) and U2 (session state coordination; CalibrationLogic and TimedConditionGate hand calibration completion to PostureSessionManager in U2).
- **U4 (u3-monitoring)** — depends on U1 (types), U2 (session coordination; PostureSessionManager receives verdicts), and U3 (calibration baseline; monitoring starts after calibration completes).

Units with no dependency edge between them may be built at the same time, each in its own copy of the project with none of the others' work in it. In this DAG, only U1 has no incoming dependencies, so U1 is the natural first build; U2, U3, U4 follow in topological order.

## Parallel Development Opportunities

- **U1 alone** has no dependencies and can be built first, independently.
- After U1, **U2** builds next (depends only on U1).
- After U2, **U3** builds next (depends on U1 and U2).
- After U3, **U4** builds next (depends on U1, U2, U3).
- No two non-trivial Units are fully independent (all depend on U1 at minimum), so parallel build opportunities beyond U1-first are limited in MVP. Delivery Planning (stage 2.9) may revisit economic sequencing.

## Integration Points Between Units

| From Unit | To Unit | Integration Point | Mechanism |
|-----------|---------|-------------------|-----------|
| U1 | U2 | All type definitions (SessionPhase, CameraAuthorization, etc.) | Shared Kotlin types library |
| U1 | U3 | All type definitions (CalibrationProgress, etc.) | Shared Kotlin types library |
| U1 | U4 | All type definitions (PostureVerdict, MotionUpdateFrequency, etc.) | Shared Kotlin types library |
| U2 | U3 | Calibration completion → session phase transition | PostureSessionManager (U2) receives CalibrationLogic (U3) completion event |
| U2 | U4 | Posture verdict → session state; alert fire/clear | PostureSessionManager (U2) receives verdicts from PostureAnalyzer (U2), commands AlertPlayer (U4) |
| U3 | U4 | Calibration baseline → monitoring start | Calibration baseline applied in U3; U4 monitoring uses it via PostureSessionManager (U2) |

## Fenced YAML Edge Block (machine-readable)

```yaml
units:
  - name: u-types
    kind: library
    depends_on: []
  - name: u1-launch-permission
    kind: ui
    depends_on: [u-types]
  - name: u2-calibration
    kind: ui
    depends_on: [u-types, u1-launch-permission]
  - name: u3-monitoring
    kind: ui
    depends_on: [u-types, u1-launch-permission, u2-calibration]
```

**Well-formedness:** every unit name is unique; every name in a `depends_on` list is a declared unit; no unit depends on itself; the dependency graph is acyclic (u-types → u1-launch-permission → u2-calibration → u3-monitoring); each `kind` is one of `service | spec | ui | packaging | library`.

**NOTE:** This artifact describes topology only. It does NOT pick a single "recommended build order" or identify a critical path — those are economic decisions made in Delivery Planning (stage 2.9) using this DAG as input.
