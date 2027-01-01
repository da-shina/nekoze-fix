# Constraint Register — nekozefix iOS → Android Port

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [Q1–Q6] Feasibility questions (all answered: standalone app, no regulation, iOS/Swift team acquiring Android skills, no fixed budget/timeline, no organizational blockers, no AWS).

## Technical Constraints

| ID | Constraint | Type | Source |
|----|-----------|------|--------|
| TC-01 | Standalone mobile app — no backend or external system integration | Technical | [Q1] |
| TC-02 | Team currently iOS/Swift; Android/Kotlin or Jetpack Compose skills to be acquired or hired | Organizational/Technical | [Q3] |
| TC-03 | MVP scope — exclusion list applies (threshold sliders, dim-power mode, camera switching, settings persistence, metrics logging, landscape orientation) | Scope | [Q8 in intent-capture] |
| TC-04 | Must run on physical Android devices; camera and motion sensors required | Technical | [desc] |
| TC-05 | No AWS dependency for this mobile app port | Infrastructure | [Q6] |

## Organizational Constraints

| ID | Constraint | Type | Source |
|----|-----------|------|--------|
| OC-01 | No fixed budget or timeline — MVP first release, iterate after | Schedule/Budget | [Q4] |
| OC-02 | No known organizational blockers (change freeze, competing priorities) | Organizational | [Q5] |

## Regulatory Constraints

| ID | Constraint | Type | Source |
|----|-----------|------|--------|
| RC-01 | None — consumer posture app, no regulated data | Regulatory | [Q2] |

## Assumptions & Open Questions

None.
