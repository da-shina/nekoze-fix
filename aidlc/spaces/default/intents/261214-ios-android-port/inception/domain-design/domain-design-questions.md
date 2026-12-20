# Domain Design — Clarifying Questions

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app uses a 5-layer one-way dependency: UI → Session → Services → Domain → Types, with PostureSessionManager as central coordinator.
- [component-inventory] 23 Swift components across 5 layers; PostureTypes (39 types) is the universal contract owned by the Types layer; PostureSessionManager is the orchestrator.
- [team-practices] Trunk-based GitHub Flow, test-after, 80% line coverage floor, Kotlin idiom, detekt/ktlint, on-device-only processing.

## Q1. Component layer structure for Android

The iOS app uses 5 layers with one-way dependency: UI → Session → Services → Domain → Types. Should the Android port keep the same 5-layer structure (mapped to Kotlin classes/packages)?

A. Yes — keep 5 layers (Types, Domain, Services, Session, UI) with one-way dependency
B. No — flatten to fewer layers (e.g., Types + Domain + UI only)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q2. Session manager ownership

iOS has PostureSessionManager as the central `@MainActor` coordinator owning the 5-phase session state machine. For Android, should this remain one component owning session orchestration?

A. Yes — one Session component (PostureSessionManager equivalent) owns phase state and coordinates all layers
B. No — split session responsibilities across multiple components (e.g., separate phase manager, camera coordinator, alert coordinator)
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q3. Entity ownership for the 39 types

iOS PostureTypes (39 types: SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, etc.) is the universal contract owned solely by the Types layer, depended on by every other layer. For Android, should all types remain in one Types component?

A. Yes — one Types component owns all value objects/enums/protocols; no other layer owns types
B. No — distribute type ownership to the component that primarily uses each type
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: A — keep 5-layer Types → Domain → Services → Session → UI one-way dependency (mapped to Kotlin packages)
- Q2: A — one Session component (PostureSessionManager equivalent) owns phase state and coordinates all layers
- Q3: A — one Types component owns all value objects/enums/protocols; no other layer owns types

- Looks correct
- Request changes

[Answer]: Looks correct
