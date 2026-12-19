# Scope Document — nekozefix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md" — grounded through intent-statement.md (ideation/intent-capture)
- [scope] Workflow-selected scope: `mvp`.
- [Q1–Q5] Scope definition questions (all answered: MVP core flows, dependency-first sequencing, no hard deadlines).

**Upstream artifact**: `ideation/intent-capture/intent-statement.md` — intent statement (Problem Statement, Target Customer, Success Metrics, Initiative Trigger, Initial Scope Signal) consumed as input to this scope definition.

## In Scope (MVP Version 1.0)

| Capability | Description | Source |
|---|---|---|
| App launch | Splash screen → root view → phase-based navigation | [Q1][Q3] |
| Camera permission | Request camera access; granted/denied/not-determined flows; denied shows retry/settings path | [Q1][Q3] |
| Calibration | 5.0s stable posture accumulation (median ±5°, dropout tolerance 1.0s); pause/resume; transition to monitoring on completion | [Q1][Q3] |
| Posture monitoring | Display posture indicator (good/slouch/person not detected) | [Q1][Q3] |
| Slouch detection alert | Continuous slouch for 5.0s fires repeating alert; alert stops immediately on improvement | [Q1][Q3] |
| Background/foreground resume | Camera/audio pause on background; resume monitoring on foreground when calibration complete and monitoring flag true | [Q1][Q3] |

## Out of Scope (MVP Version 1.0)

| Capability | Reason | Source |
|---|---|---|
| Threshold-adjustment sliders | Deferred to post-MVP | [Q1][Q2] |
| Dim-power mode | Deferred to post-MVP | [Q1][Q2] |
| Front/back camera switching | Deferred to post-MVP | [Q1][Q2] |
| Settings persistence | Deferred to post-MVP | [Q1][Q2] |
| Metrics logging | Deferred to post-MVP | [Q1][Q2] |
| Landscape orientation | Deferred to post-MVP (portrait-only for MVP) | [Q1][Q2] |

## Dependency Chain (dependency-first sequencing)

1. App launch
2. Camera permission (gate for calibration + monitoring)
3. Calibration (5.0s stable accumulation → monitoring phase)
4. Posture monitoring (requires calibration complete)
5. Slouch detection alert (requires monitoring active)
6. Background/foreground resume (requires monitoring + calibration complete)

Source: [Q3][Q4]

## Timeline

No hard deadlines tied to specific capabilities. MVP first release, iterate after.

Source: [Q5]

## Assumptions & Open Questions

None.
