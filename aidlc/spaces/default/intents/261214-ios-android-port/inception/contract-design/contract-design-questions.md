# Contract Design — Clarifying Questions

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [architecture] NekozeFix iOS app: 5-layer one-way dependency UI → Session → Services → Domain → Types; PostureSessionManager central coordinator; PostureTypes (39 types) universal contract.
- [component-inventory] 21 Android components across 5 layers (DimPowerPolicy and SettingsStore excluded from MVP per ADR-008).
- [decisions] ADR-001 (5-layer one-way dependency), ADR-002 (single Session component), ADR-003 (single Types component), ADR-004 (domain purity), ADR-008/009 (MVP exclusions, intra-Session coordination via shared state).
- [requirements] FR1–FR6, NFR1–NFR9; calibration 5.0s / slouch gate 5.0s; CameraX + ML Kit; MediaPlayer alert; JUnit 5 only.
- [team-practices] Construction Checkpoints enabled, Construction Execution serial unit-major. On-device only processing.
- [unit-of-work] 4 Units: U1 (u-types, library), U2 (u1-launch-permission, ui), U3 (u2-calibration, ui), U4 (u3-monitoring, ui). Single monolithic deploy.
- [unit-of-work-dependency] DAG: u-types → u1-launch-permission → u2-calibration → u3-monitoring. Integration points: type sharing, calibration completion, posture verdict, alert commands, calibration baseline.

## Q1. Integration mechanism per boundary

The system is a single monolithic Android app with no network, no server, no external API (NFR1). All inter-unit boundaries are in-process within one app. What integration mechanism should each boundary use?

A. All in-process synchronous Kotlin interfaces / shared types (no REST, no events, no network)
B. Mix of synchronous interfaces and async event bus between units
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q2. Contract ownership

Each inter-unit boundary needs an owning unit that maintains the contract spec. Which unit should own each boundary contract?

A. The provider unit owns each contract (unit that provides the data/service)
B. The consumer unit owns each contract
C. U1 (u-types) owns all contracts since it's the shared types library

X. Other (please specify)

[Answer]: A

## Q3. Error, timeout, and retry behaviour

Since all boundaries are in-process synchronous, there are no network timeouts. How should domain-level errors (e.g., camera permission denied, pose not detected, calibration timeout) be surfaced across unit boundaries?

A. Kotlin exceptions / sealed result types returned synchronously across boundaries
B. Callback-based async error propagation
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q4. Versioning and breaking-change policy

Within a single monolithic app, unit contracts evolve together. How should breaking changes to inter-unit contracts be handled?

A. Breaking changes allowed with coordinated unit updates (single app, single version)
B. Semantic versioning per unit with backward compatibility required
C. Not yet defined

X. Other (please specify)

[Answer]: A

## Q5. Public/external API surface

Are there any units that expose a public/external API consumed outside the system (e.g., partner SDK, public web API)?

A. No — fully on-device, no external consumers (NFR1)
B. Yes — specify below

X. Other (please specify)

[Answer]: A

## Assumptions & Open Questions

None.

## Consolidated Summary Confirmation

- Q1: A — All in-process synchronous Kotlin interfaces / shared types (no REST, no events, no network)
- Q2: A — The provider unit owns each contract
- Q3: A — Kotlin exceptions / sealed result types returned synchronously across boundaries
- Q4: A — Breaking changes allowed with coordinated unit updates (single app, single version)
- Q5: A — No external API surface; fully on-device (NFR1)

- Looks correct
- Request changes

[Answer]: Looks correct
