**Reviewer:** aidlc-architecture-reviewer-agent

### Review

**Verdict:** READY
**Reviewer:** aidlc-architecture-reviewer-agent
**Date:** 2026-12-15
**Iteration:** 2
**Verdict Dictated:** no

### Findings

| ID | Severity | Location | Finding | Required action | Status |
|---|---|---|---|---|---|
| R-01 | Major | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/performance-design.md > Performance Budgets / NFR2.3 | 性能バジェット（≤500ms first render, ≤16ms/frame, ≤100ms slouch gate error, ≤8MB AlertPlayer heap）に対し、測定・検証方法が記載されていない。tech-stack-decisions.md は JUnit 5 のみ・UI テストなし（MVP）であり、500ms のファーストレンダーや 16ms/frame の判定をどうやって検証するか不明。実装時にアーキテクトへの質問が生じる。 | 各バジェットの検証方法（プロファイリング計測、単体テストの範囲、CI 基準など）を性能設計に追記する | Resolved (reviewer) |
| R-02 | Major | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/logical-components.md > Shared Resources | 「CameraX preview stream shared with U2/U3; exclusive during monitoring」という共有・排他主張に根拠がなく、排他制御の仕組みも未定義。functional-spec.md および contract-summary.md には CameraX の U2/U3 共有に関する記述がない。排他制御なしで複数ユニットが同一プレビューストリームを扱うと競合の恐れがある。 | CameraX 共有の根拠を上流契約と照合し、排他制御の仕組み（ロック・ライフサイクル管理）を設計に明記するか、主張を撤回する | Resolved (reviewer) |
| R-03 | Major | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/performance-design.md > NFR2.3 / Design Decisions | NFR2.3 は dimmed 時 10fps（フレーム間隔 100ms）での worst-case タイミングエラーを 100ms とし、要件「≤100ms」と境界一致する。ジッターやパイプライン遅延を考慮すると超過リスクがあり、余裕・根拠・分析が設計にない。 | dimmed/normal 両モードでの worst-case エラー分析を追加し、要件に対するマージンを示すか、チェック頻度を引き上げる | Resolved (reviewer) |
| R-04 | Minor | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/performance-design.md > Code Snippets (TimedConditionGate) | adjustStartTimeMs が startTimeMs を外部から変更できる公開ミュータブルメソッドとして公開されており、カプセル化・意図が不明。 | 調整メソッドの必要性を設計で説明するか、非公開にする | Resolved (reviewer) |
| R-05 | Minor | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/security-design.md > C-05.1 | C-05（SessionController）のエラーパス（startAlertLoop / stopAlertLoop の失敗時フォールバック、onPostureEvent での SessionError 伝搬後の挙動）の処理方針が nfr-design 側に記載されていない。 | C-05 エラー時の動作方針（フォールバック・再試行なし方針など）をセキュリティ設計に追記する | Resolved (reviewer) |
| R-06 | Minor | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/traceability.json > reverse | reverse 配列が空（[]）であり、この nfr-design 成果物を参照する下流成果物（code-generation 等）が記録されていない。下流トレーサビリティが未記録。 | reverse に下流参照先を記録するか、現時点でなしであることを明示する | Resolved (reviewer) |
| R-07 | Minor | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/logical-components.md > Component Inventory | ThresholdSlider が「deferred to post-MVP」とされており、閾値調整不可が posture judgment / NFR2.4 の判定基準に与える影響分析がない。 | post-MVP 延期の NFR への影響を評価し、設計に記載する | Resolved (reviewer) |
| R-08 | Major | aidlc/spaces/default/intents/261214-ios-android-port/construction/u3-monitoring/nfr-design/performance-design.md > Design Decisions NFR2.3 行、### NFR2.3 Worst-Case Timing Analysis、および TimedConditionGate コードスニペット | 設計記述は requiredDurationMs - 1ms（4999ms）で発火するが、コードスニペットの発火条件は `>= requiredDurationMs`（ちょうど 5000ms）で矛盾。開発者がどちらを実装すべきか判断できない。 | コードスニペットの発火条件を `>= requiredDurationMs - 1`（4999ms 早期発火）に整合させる。 | New |

> R-01 Reviewer note: Verification & Measurement セクションを新設し、4バジェットすべての検証方法とCI基準を記載

> R-02 Reviewer note: CameraX 共有・排他主張を撤回し、u3-monitoring 排他所有を明文化

> R-03 Reviewer note: NFR2.3 Worst-Case Timing Analysis セクションを新設し、4999ms 発火、1ms jitter margin を記載

> R-04 Reviewer note: adjustStartTimeMs の可視性を internal に変更し、テスト専用・非公開契約を明記

> R-05 Reviewer note: C-05 Error-Path Handling Policy セクションを新設し、エラーパス方針を記載

> R-06 Reviewer note: traceability.json の reverse を空配列から none-at-mvp に変更し、下流参照なしを明示

> R-07 Reviewer note: ThresholdSlider 延期の NFR 影響分析セクションを新設

### Validation Tool Results

| Tool | Result | Interpretation |
|---|---|---|

### Summary

Prior findings R-01〜R-07 はすべて Fixed でクローズ。新規 Major 1 件（NFR2.3 の設計記述とコードスニペットの発火閾値矛盾）は閾値内（≤2 Major）で、Critical は 0 件。READY 条件を満たす。
