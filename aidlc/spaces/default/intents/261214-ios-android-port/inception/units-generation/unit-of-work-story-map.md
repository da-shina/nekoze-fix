# Unit Story Map — NekozeFix iOS → Android Port (MVP)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [requirements] FR1–FR6 (22 sub-requirements FR1.1–FR6.2), NFR1–NFR9.

## Story Map (keyed by FR since stories.md is not produced)

| Upstream ID | Unit ID | Directory | Coverage |
|-------------|---------|-----------|----------|
| FR1 | U2 | u1-launch-permission | OK |
| FR1.1 | U2 | u1-launch-permission | OK |
| FR1.2 | U2 | u1-launch-permission | OK |
| FR2 | U2 | u1-launch-permission | OK |
| FR2.1 | U2 | u1-launch-permission | OK |
| FR2.2 | U2 | u1-launch-permission | OK |
| FR2.3 | U2 | u1-launch-permission | OK |
| FR2.4 | U2 | u1-launch-permission | OK |
| FR3 | U3 | u2-calibration | OK |
| FR3.1 | U3 | u2-calibration | OK |
| FR3.2 | U3 | u2-calibration | OK |
| FR3.3 | U3 | u2-calibration | OK |
| FR3.4 | U3 | u2-calibration | OK |
| FR4 | U4 | u3-monitoring | OK |
| FR4.1 | U4 | u3-monitoring | OK |
| FR4.2 | U4 | u3-monitoring | OK |
| FR5 | U4 | u3-monitoring | OK |
| FR5.1 | U4 | u3-monitoring | OK |
| FR5.2 | U4 | u3-monitoring | OK |
| FR5.3 | U4 | u3-monitoring | OK |
| FR6 | U2 | u1-launch-permission | OK |
| FR6.1 | U2 | u1-launch-permission | OK |
| FR6.2 | U2 | u1-launch-permission | OK |
| — | U1 | u-types | OK (types contract; no direct FR — shared infrastructure consumed by all Units) |

## Notes

- Every enumerated FR ID is assigned to exactly one Unit (no GAP rows).
- Every Unit has at least one row: U1 (u-types, types contract row), U2 (launch/permission), U3 (calibration), U4 (monitoring/alert).
- U1 (u-types) owns the shared type contract; its row is marked with an infrastructure marker because types are consumed by all Units rather than mapping to a single FR.
- Rows span single units only; no cross-cutting rows needed in MVP.
- Implementation order within each unit follows the layer order: Types → Domain → Services → Session → UI, per ADR-001 one-way dependency.
- NFR1–NFR9 are cross-cutting constraints applied across all Units (on-device processing, SDK versions, CameraX, ML Kit, JUnit 5, Kotlin idiom, conventional commits, main branch). No separate NFR row is needed because they are design constraints, not functional items.
