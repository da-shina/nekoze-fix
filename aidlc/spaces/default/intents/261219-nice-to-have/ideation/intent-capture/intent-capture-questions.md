# Intent Capture — Clarifying Questions

## Sources

- [desc] Initial description: "ウィンドウありでandroidアプリをビルド、起動して nice to haveを実装する"
- [scope] Workflow-selected scope: `feature`.
- [memory:M1] aidlc/spaces/default/memory/project.md#Forbidden: "NEVER 認証情報、API キー、シークレットをソースコードにハードコードする（セキュリティ制約） (affirmed 2026-12-14)"
- [memory:M2] aidlc/spaces/default/memory/project.md#Mandated: "ALWAYS すべての処理を端末内で実行する；ネットワーク、サーバー、データベースを持たない（ビジネス制約） (affirmed 2026-12-14)"
- [memory:M3] aidlc/spaces/default/memory/project.md#Mandated: "ALWAYS 従来型コミットのプレフィックス（`fix/`、`feat/`、`refactor/`、`docs/`、`test/`）と日本語の説明を使用する（チーム慣例） (affirmed 2026-12-14)"
- [memory:M4] aidlc/spaces/default/memory/project.md#Mandated: "ALWAYS ドメイン層を純粋に保ち、Services への参照を行わない（重力は値渡しとする） (affirmed 2026-12-14)

## Q1. What business problem are we solving?

Nice-to-have features (DimPowerPolicy dimming mode, SettingsStore settings persistence) were excluded from the MVP of the NekozeFix iOS → Android port. What business problem does adding them now solve? For example: users need the screen to dim during long absence to save battery, or users need their posture-detection thresholds persisted across app restarts.

- A. Power saving during long absence (DimPowerPolicy)
- B. Persisting user settings across restarts (SettingsStore)
- C. Both A and B
- X. Other (please specify)

[Answer]: C. Both A and B

## Q2. Who is the customer (internal/external)? What pain are they experiencing?

Who will use the dimming mode and/or settings persistence, and what problem do they face without it?

- A. End users of the NekozeFix Android app (posture monitoring)
- B. Internal testers / QA
- C. Not yet defined
- X. Other (please specify)

[Answer]: A. End users of the NekozeFix Android app

## Q3. What does success look like? What metrics matter?

What measurable outcome would make this feature complete? For example: screen dims after 60s of absence, or user threshold settings survive an app restart.

- A. Dim mode activates after 60s absence and restores on return
- B. Settings (angle/distance thresholds) persist across app restarts
- C. Both A and B
- X. Other (please specify)

[Answer]: B. Settings (angle/distance thresholds) persist across app restarts

## Q4. What is the trigger for this initiative (market pressure, tech debt, regulation, opportunity)?

Why add these nice-to-have features now rather than later?

- A. User request for power saving / settings persistence
- B. Parity with iOS version
- C. Not identified
- X. Other (please specify)

[Answer]: A. User request

## Q5. Who are the key stakeholders and what does each care about?

List the people or roles who care about this feature and what matters to each.

- A. Product owner: feature completeness vs MVP
- B. Developer: implementation effort, domain purity
- C. End user: battery life, convenience
- X. Other (please specify)

[Answer]: B. Developer: implementation effort, domain purity

## Q6. Who decides scope or priority, and who influences those decisions?

- A. Product owner decides; developers influence effort estimates
- B. Tech lead decides
- C. Not identified
- X. Other (please specify)

[Answer]: A. Product owner decides; developers influence effort estimates

## Q7. Are there communication requirements or a reporting cadence?

- A. None
- B. Status updates on implementation progress
- X. Other (please specify)

[Answer]: A. None

## Q8. What this first version leaves out.

The workflow-selected scope is `feature` (nice-to-have implementation of DimPowerPolicy and SettingsStore). What should this first version not do? Never ask whether the scope is the right one — name product boundaries only.

- A. Nothing — implement both DimPowerPolicy and SettingsStore
- B. Only DimPowerPolicy (skip SettingsStore)
- C. Only SettingsStore (skip DimPowerPolicy)
- X. Other (please specify)

[Answer]: A. Nothing — implement both DimPowerPolicy and SettingsStore

## Assumptions & Open Questions

None.
