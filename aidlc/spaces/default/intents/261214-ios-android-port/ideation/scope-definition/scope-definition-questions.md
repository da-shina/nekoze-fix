# Scope Definition — Clarifying Questions

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.

## Q1. What is the minimum viable scope that delivers value?

A. App launch, camera permission, 5.0s calibration, posture monitoring, slouch detection alert, background/foreground resume (core flows only).
B. Full iOS feature parity including threshold sliders, dim-power mode, camera switching, settings persistence, metrics logging, landscape orientation.
C. Not yet defined.
D. Other.

X. Other (please specify)

[Answer]: A

## Q2. What capabilities are must-have vs. nice-to-have?

A. Must-have: app launch, camera permission, calibration, monitoring, slouch alert, background/foreground resume. Nice-to-have: sliders, dim-power mode, camera switching, settings persistence, metrics logging, landscape.
B. All capabilities are must-have.
C. Not yet defined.
D. Other.

X. Other (please specify)

[Answer]: A

## Q3. What are the dependencies between capabilities?

A. Sequential: launch → permission → calibration → monitoring → slouch alert. Background/foreground resume depends on monitoring + calibration complete.
B. No dependencies — all capabilities independent.
C. Not yet defined.
D. Other.

X. Other (please specify)

[Answer]: A

## Q4. What is the sequencing preference (risk-first, value-first, dependency-first)?

A. Dependency-first — follow the sequential flow (launch → permission → calibration → monitoring → slouch alert → resume).
B. Risk-first — tackle camera and pose detection accuracy first.
C. Value-first — deliver slouch alert (core user value) as early as possible.
D. Other.

X. Other (please specify)

[Answer]: 

## Q5. Are there hard deadlines tied to specific capabilities?

A. No hard deadlines — MVP first release, iterate after.
B. Yes (name deadlines and capabilities below).
C. Not yet defined.
D. Other.

X. Other (please specify)

[Answer]: 

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: A
- Q2: A
- Q3: A
- Q4: A
- Q5: A

[Answer]: Looks correct
