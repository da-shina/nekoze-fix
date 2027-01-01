# NFR Requirements — Security Requirements (Unit: u1-launch-permission)

## Sources

- [desc] Initial description: "ios app nekozefix を android app向けに設計、実装する @NekozeFix-spec/specs/index.md"
- [scope] Workflow-selected scope: `mvp`.
- [unit-of-work] U2 — u1-launch-permission (ui): Launch & permission flow — app entry, root view switching, splash screen, camera permission, camera lifecycle, session coordination, plus Domain posture judgment.
- [requirements] NFR1–NFR9 from requirements-analysis/requirements.md.
- [contract-summary] C-01 — U1 owns type definitions contract; U2 consumes all types from U1.

## Security Requirements

| ID | Statement | Category | Applies To | Trigger | Logic | Violation Behavior | Source |
|----|-----------|----------|------------|---------|-------|-------------------|--------|
| SEC1.1 | No hardcoded secrets, API keys, or credentials in type definitions or UI code | validation | All entity attributes, all rule logic, all component code | On type definition/component creation | IF any string literal matches secret/key/credential pattern THEN reject with hardcoded_secret error | Reject the definition; log security error | NFR7 (project.md Forbidden) |
| SEC1.2 | No runtime secrets storage — u1-launch-permission does not persist or transmit any data | constraint | All entities and components | On entity/component definition | IF any entity references secret storage, keychain, preferences, or network THEN reject with runtime_secret error | Reject the entity/component definition; log security error | NFR1 (on-device only), project.md Forbidden |

## Security Analysis

- **Authentication**: Not applicable — u1-launch-permission has no users, no login, no auth boundaries beyond camera permission (Android system-managed).
- **Authorization**: Camera permission is Android system-managed via CameraAuthorization type (GRANTED/DENIED/NOT_DETERMINED). App enforces BR2.3–BR2.6 for permission lifecycle transitions.
- **Data protection**: Not applicable — u1-launch-permission defines no persistent data, no user data, no sensitive data. All processing is on-device (NFR1).
- **Compliance**: Not applicable — u1-launch-permission is a UI/Session unit with no regulatory data handling.
- **Threat considerations**: None identified — u1-launch-permission has no network attack surface, no I/O beyond camera permission (Android system-mediated), and no user input beyond camera permission grant/deny.

## Notes

- u1-launch-permission has zero security requirements beyond NFR7 and SEC1.1/SEC1.2 because it is a UI/Session unit with on-device-only processing.
- All type definitions are pure Kotlin stdlib types (enums, data classes, primitives) with no secrets.
- Camera permission state is managed by Android system; app only reads CameraAuthorization.status and reacts per BR2.4/BR2.5/BR2.6.
