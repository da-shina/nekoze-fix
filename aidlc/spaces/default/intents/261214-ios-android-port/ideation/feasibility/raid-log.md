# RAID Log — nekozefix iOS → Android Port

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.

## Risks

| ID | Risk | Impact | Likelihood | Owner | Mitigation |
|----|------|--------|------------|-------|------------|
| R-01 | Team lacks Android/Kotlin/Jetpack Compose experience | Medium | High | Team lead | Acquire skills or hire Android specialist; use Compose (modern, well-documented) |
| R-02 | Vision pose-detection accuracy parity vs iOS Vision | Medium | Medium | Architect | Validate ML Kit accuracy against iOS Vision results on representative devices; adjust confidence thresholds per-device |
| R-03 | Device fragmentation (camera APIs, sensors, brightness control) | Medium | High | Architect | Target defined device set for MVP; test on multiple physical devices; degrade gracefully if brightness API restricted |
| R-04 | Screen brightness/dim-power control restricted by some OEMs | Low | Medium | Developer | Degrade gracefully (app usable without dimming); document as known limitation |

## Assumptions

| ID | Assumption | Source |
|----|-----------|--------|
| A-01 | Standalone Android app — no backend integration needed | [Q1] |
| A-02 | No regulatory/compliance requirements apply | [Q2] |
| A-03 | Android/Kotlin or Jetpack Compose skills will be acquired or hired | [Q3] |
| A-04 | No fixed budget/timeline — MVP first release, iterate after | [Q4] |
| A-05 | No organizational blockers | [Q5] |
| A-06 | No AWS services in use for this port | [Q6] |

## Issues

| ID | Issue | Status | Owner |
|----|-------|--------|-------|
| I-01 | None identified at feasibility stage | Open | — |

## Dependencies

| ID | Dependency | Type | Source |
|----|-----------|------|--------|
| D-01 | Android SDK / Jetpack Compose toolchain | Technical | [desc] |
| D-02 | Physical Android test devices | Technical | [desc] |
| D-03 | ML Kit Pose Detection or Android Vision API | Technical | [Q1] |

## Assumptions & Open Questions

None.
