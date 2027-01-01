# Intent Backlog — nekozefix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [Q1–Q5] Scope definition questions (all answered).

## Prioritization Framework

MoSCoW (preferred for MVP definition) + dependency-first sequencing.

## Proto-Units (Must-Have)

| ID | Capability | Priority | Dependencies | Source |
|----|-----------|----------|--------------|--------|
| PU-01 | App launch + phase navigation | Must | — | [Q1][Q3] |
| PU-02 | Camera permission request + denied flow | Must | PU-01 | [Q1][Q3] |
| PU-03 | Calibration (5.0s stable accumulation) | Must | PU-02 | [Q1][Q3] |
| PU-04 | Posture monitoring + indicator | Must | PU-03 | [Q1][Q3] |
| PU-05 | Slouch detection alert (5.0s continuous) | Must | PU-04 | [Q1][Q3] |
| PU-06 | Background/foreground resume | Must | PU-03, PU-04 | [Q1][Q3] |

## Proto-Units (Nice-to-Have / Out of MVP)

| ID | Capability | Priority | Dependencies | Source |
|----|-----------|----------|--------------|--------|
| PU-07 | Threshold-adjustment sliders | Could | PU-04 | [Q2] |
| PU-08 | Dim-power mode | Could | PU-04 | [Q2] |
| PU-09 | Front/back camera switching | Could | PU-02 | [Q2] |
| PU-10 | Settings persistence | Could | PU-01 | [Q2] |
| PU-11 | Metrics logging | Could | PU-04 | [Q2] |
| PU-12 | Landscape orientation | Could | PU-01 | [Q2] |

## Value Stream Map

User journey → Capability → Proto-Unit → Value

| Journey Step | Capability | Proto-Unit | Value |
|---|---|---|---|
| Open app | App launch | PU-01 | User can start the app |
| Grant camera access | Camera permission | PU-02 | App can capture posture |
| Hold posture 5.0s | Calibration | PU-03 | Reference posture established |
| View posture indicator | Posture monitoring | PU-04 | User sees current posture status |
| Receive slouch alert | Slouch detection | PU-05 | User is notified of sustained slouch |
| Return from background | Resume monitoring | PU-06 | Monitoring continues seamlessly |

## Assumptions & Open Questions

None.
