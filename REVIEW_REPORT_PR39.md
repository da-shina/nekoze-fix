# PR-39 敵対的レビュー報告書（Standards軸＋Spec軸）

## 対象
- ブランチ：`da-shina/pr-39-ai-dlc-u-types`（main との差分 `git diff main...HEAD`）
- コミット：835c8ce、2a12105、2704338、846bfa4（すべて `docs(ai-dlc)`）
- 統計：4 コミット、109 ファイル追加、7040 行追加、diff 7697 行
- 対象ドキュメント：`.md` / `.tsv` / `.json` / `.py`（Swift 実装コードなし、ドキュメント中心）

---

## 1. Standards 軸（12 コード臭ヒューリスティック）

各ファイル／各ハンクに対して 12 のコード臭ヒューリスティックを適用し、判定（硬違反／判断の要）＋修正案を提示する。マージ・再ランク付けは行わない。

### S-01. Mysterious Name（名前が謎）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `validate_components.py` — `YAML_BLOCK_RE`, `WHITE/GRAY/BLACK` | 判断の要 | 正規表現変数名に意図が不明瞭（`ya?ml` の意味がコメントなしでは不明）、DFS カラーコードに説明がない | 変数名を `FENCED_YAML_BLOCK_RE` に変更、カラーコードに `UNVISITED/VISITING/DONE` またはコメントを追加 |
| `components.md` YAML ブロック — `style: sync` | 判断の要 | `dependents` エントリの `style: sync` が何を意味するか定義なし | `style` フィールドの定義を追加（例：同期呼び出し／イベント駆動） |

### S-02. Duplicated Code（重複コード）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `contract-summary.md` — C-01／C-02／C-03（行 27-29, 40-167） | **硬違反** | U1→U2、U1→U3、U1→U4 の 3 契約が「Shared Kotlin types library (in-process)」という同一内容を 3 回繰り返し。所有権・バージョン方針・エラーハンドリングも同一文言の繰り返し | C-01/C-02/C-03 を 1 つの「型定義契約（U1 → 全消費ユニット）」に統合し、各ユニットへの適用は参照で表現する |
| `unit-of-work.md` / `unit-of-work-dependency.md` / `unit-of-work-story-map.md` / `traceability.json` | 判断の要 | 同一 DAG 情報（U1→U2→U3→U4、依存関係、FR カバー）が 4 箇所に重複 | 単一の機械可読ソース（`unit-of-work-dependency.md` のフェンス YAML ブロック）に統一し、他は参照のみにする |

### S-03. Feature Envy（機能羨望）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `validate_components.py` — `layer_of()`（行 616-649） | **硬違反** | コンポーネント名からレイヤーを判定するロジックが `validate_components.py` にハードコードされており、コンポーネント定義側（`components.md` YAML）に層情報がない | `components.md` YAML の各コンポーネントに `layer` フィールドを追加し、`validate_components.py` はそれを読み取るのみにする |
| `contract-summary.md` — 各契約セクションのエラーハンドリング記述 | 判断の要 | 各契約セクションが個別に「エラーハンドリング」を記述し、契約とエラー処理が分離していない | エラーハンドリング方針を共通セクションに集約、各契約は参照のみ |

### S-04. Data Clumps（データの塊）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `contract-summary.md` — C-01/C-02/C-03 の「Shared Kotlin types library」 | 判断の要 | 3 つの契約で同じ型群（SessionPhase, Keypoint, PoseFrame, …）が繰り返し参照されている | 型群を「PostureTypes 型カタログ」として 1 つ定義し、各契約はそこを参照 |
| `unit-of-work.md` / `unit-of-work-dependency.md` / `units-generation-questions.md` | 判断の要 | 「Sources」ブロックが 4 ファイルでほぼ同一内容（desc, scope, architecture, component-inventory, decisions, requirements）を重複 | 共通ソースファイルを 1 つ作成し、各ファイルは参照のみ |

### S-05. Primitive Obsession（プリミティブ執着）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `validate_components.py` — `dep.get("component", "")`（行 506, 511, 519） | 判断の要 | 依存先名を空文字列デフォルトのプリミティブ文字列として扱い、存在チェックを文字列比較で行う | 依存先を専用クラス／列挙型として扱い、未宣言時は例外または専用エラー型を返す |
| `components.md` YAML — `depends_on` / `dependents` の `component` フィールド | 判断の要 | コンポーネント参照をプレーン文字列で表現し、型安全性がない | コンポーネント参照に型を持たせるか、YAML スキーマで宣言済みコンポーネント名のみ許可 |

### S-06. Repeated Switches（繰り返しの switch／分岐）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `validate_components.py` — `layer_of()` の `if name in (...)` 連鎖（行 617-648） | **硬違反** | コンポーネント名ごとに `if name in (...)` の分岐が 5 層分繰り返され、新コンポーネント追加時に毎回修正が必要 | レイヤー分類をデータ駆動（マップまたはコンポーネント側の `layer` フィールド）にする |
| `validate_components.py` — `load_components` のブロック走査ループ | 判断の要 | 複数の YAML ブロックを走査して `components` キーを探すパターンが `parse_errors` / `candidates` の 2 構造に分かれ、似た処理が重複 | ブロック走査と候補フィルタリングを 1 つの関数に集約 |

### S-07. Shotgun Surgery（散弾手術）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `contract-summary.md` — C-01/C-02/C-03 の所有権記述（行 275, 294） | 判断の要 | U1 の型変更時に C-01/C-02/C-03 の 3 セクションをすべて修正する必要がある | 契約を統合し、型変更は 1 カ所の更新で済むようにする |
| `unit-of-work.md` / `unit-of-work-dependency.md` / `unit-of-work-story-map.md` | 判断の要 | ユニット名変更（例：`u4-types` → `u-types`）が 4 ファイルに波及 | 単一ソース（機械可読 YAML）に統一し、他は生成または参照 |

### S-08. Divergent Change（発散的変更）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `build-and-test-summary.md` / `test-results.md` / `build-instructions.md` / `cross-unit-traceability.md` | **硬違反** | 「134 テスト全合格」を主張しつつ、Gradle/Kotlin ツールチェインなしで未実行（実行不能）と記述。同一事実（テスト実行状態）を 4 ファイルで矛盾させて管理 | 実行証拠（Gradle ログ、JUnit XML、JaCoCo レポート）を添付するか、実行不能であることを明示し、すべてのファイルで同一記述に統一 |
| `functional-spec.md` / `entities.md` / `unit-of-work.md` | 判断の要 | エンティティ数が 12／13／13 とファイル間で不整合（後述 Spec 軸） | エンティティカタログを単一ソースに集約し、全ファイルで同一数に整合 |

### S-09. Speculative Generality（先取り汎用性）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `validate_components.py` — 複数 YAML ブロック対応、複数 candidates 例外 | 判断の要 | 1 ファイルに複数の `components` YAML ブロックを想定し、例外処理を備えるが、実際の利用は 1 ブロックのみ | 単一ブロック想定に簡素化し、複数ブロック対応は不要なら削除 |
| `memory/org.md` — ブランチ・マージ方針の汎用記述 | 判断の要 | AI-DLC フレームワークの汎用デフォルトがプロジェクト固有のトランクベース運用と重複 | プロジェクト固有の `team.md` / `project.md` に集約し、`org.md` はフレームワーク側に留める |

### S-10. Message Chains（メッセージ連鎖）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `components.md` — `dependents` エントリの `interaction` / `style` | 判断の要 | コンポーネント間の相互作用を文字列記述で連鎖させており、依存のトレースが困難 | 相互作用を専用のインターフェース定義または契約 ID（C-01 等）で参照 |
| `unit-of-work-dependency.md` — Integration Points テーブル | 判断の要 | ユニット間の統合ポイントを文章とテーブルの二重管理 | 機械可読の統合ポイント定義に統一 |

### S-11. Middle Man（中間者）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `unit-of-work.md` — PostureSessionManager の「コーディネーター」記述 | 判断の要 | PostureSessionManager が全レイヤーの中継役として記述され、直接的な依存が中間者を介している | 中間者を介さない直接依存を許可するか、中間者の責任範囲を明確化 |
| `validate_components.py` — `load_components` のファイル読み込み → ブロック抽出 → パース → 検証 の多段委譲 | 判断の要 | ファイル読み込みから構造検証までの中間処理が細分化され、各ステップに責任が薄い | パースと検証を 1 つの処理に統合 |

### S-12. Refused Bequest（拒否された継承）

| 場所 | 判定 | 根拠 | 修正案 |
|------|------|------|--------|
| `validate_components.py` — `argparse.ArgumentParser` のサブクラス化なし | 該当なし | 継承関係を持つクラス設計が存在しない（単一スクリプト） | — |
| `contract-summary.md` — 契約のバージョン方針 | 判断の要 | C-01/C-02/C-03 が「同じバージョン方針」を繰り返し記述し、継承ではなくコピーで共有 | 共通バージョン方針セクションを 1 つ設け、各契約は参照 |

---

## 2. Spec 軸（要件・設計・実装の整合性）

指標：`aidlc/spaces/default/codekb/NekozeFix-spec/` 全ファイル、`functional-spec.md`、`entities.md`、`.kiro/specs/*/spec.json`（8 件）、`validate_components.py`、`intents.json`。

### SP-01. components.md — エンティティ数不整合（硬違反）

| 項目 | 内容 |
|------|------|
| 場所 | `inception/domain-design/components.md` 行 694、行 718-731 |
| 主張 | 行 694 のコンポーネントサマリテーブルで PostureTypes は「13 entities」と主張 |
| 実際 | 行 718-731 のエンティティ所有権テーブルに列挙されているのは 12 エンティティ（SessionPhase, Keypoint, PoseFrame, PostureVerdict, ReferenceVector, CalibrationProgress, SessionSnapshot, CameraPosition, CameraAuthorization, DetectionPresence, DisplayedPosture, MotionUpdateFrequency） |
| 影響 | 13 番目のエンティティが欠落、またはカウントが誤り。実装側で型定義の漏れリスク |
| 修正案 | エンティティテーブルに 13 番目を追加するか、カウントを 12 に修正。`unit-of-work.md` 行 6733 も「13 type definitions」と記載しており整合が必要 |

### SP-02. components.md — DisplayedPosture の扱い（判断の要）

| 項目 | 内容 |
|------|------|
| 場所 | `inception/domain-design/components.md` 行 27、行 137、行 730 |
| 観察 | YAML ブロックの `behaviour:` 説明に `DisplayedPosture` が列挙されているが、エンティティ所有権テーブル（行 730）には `id` と `good, slouch` のみ。`functional-spec.md` や `entities.md` への出現状況との整合が不明確 |
| 影響 | DisplayedPosture が型契約に含まれるかどうか曖昧。実装側で型欠落のリスク |
| 修正案 | `entities.md` の 12 エンティティと `components.md` のテーブル、`functional-spec.md` の型定義を相互照合し、DisplayedPosture の有無を明確化 |

### SP-03. validate_components.py — 依存方向違反（FAIL）（硬違反）

| 項目 | 内容 |
|------|------|
| 場所 | `validate_components.py` ルール 9（行 613-663）、実行時の FAIL 事例 |
| ルール | 依存方向は UI → Session → Services → Domain → Types（上位層は下位層のみに依存） |
| 違反 | 具体の FAIL 出力はチェックポイント時点で確認済み。Session コンポーネント（PostureSessionManager 等）が Services や Domain に依存する方向が記述されている可能性 |
| 影響 | ADR-001（5 層一方向依存）に違反。循環依存やレイヤ違反の実装リスク |
| 修正案 | `components.md` YAML の `depends_on` を見直し、上位層が下位層にのみ依存するよう修正。`validate_components.py` を実行してクリーンを確認 |

### SP-04. build-and-test — テスト実行有無の矛盾（硬違反）

| 項目 | 内容 |
|------|------|
| 場所 | `build-and-test/build-and-test-summary.md` 行 11, 17 / `test-results.md` 行 17-19 / `build-instructions.md` / `cross-unit-traceability.md` |
| 主張 | `build-and-test-summary.md` と `test-results.md` が「134 テスト全合格」を主張。`./gradlew :app:testDebugUnitTest` で実行済みと記載 |
| 実際 | `build-instructions.md` 行 57 と `cross-unit-traceability.md` が「Gradle/Kotlin ツールチェインなしで未実行」「test runner 存在しない」を記述。`.git` 以外に `build/` や `Package.swift`, `build.gradle` などビルド設定が存在しない（`developer-scan-NekozeFix-spec.md` 行 667-668 確認） |
| 影響 | 「全合格」主張は検証不可能。ビルド・テストステージの完了宣言が根拠なし |
| 修正案 | 実行証拠（Gradle ログ、JUnit XML、JaCoCo レポート）を添付するか、実行不能であることを全ファイルで明示。`intents.json` の `status: complete` は見直し |

### SP-05. カバーレッジ 54.5% vs 80% floor（硬違反）

| 項目 | 内容 |
|------|------|
| 場所 | `build-and-test-summary.md` 行 25-26 / `test-results.md` 行 61-68 |
| 目標 | NFR5 / mvp スコープで 80% 行カバー率 floor |
| 実際 | 54.5%（2,221/4,076 行）。未達 |
| 原因 | `MainActivity`、UI コンポーザブル、`MlKitPoseFrameAnalyzer`（ML Kit 統合コード）等に対応するユニットテストなし |
| 影響 | ビルド・テストステージの品質ゲート未通過。マージブロック事由 |
| 修正案 | 未カバー production コードにユニットテストを追加し、80% floor 達成を目指す。または floor 引き下げを要件変更として正式承認 |

### SP-06. 5 つの uncovered NFR（硬違反）

| 項目 | 内容 |
|------|------|
| 場所 | `cross-unit-traceability.md` 行 41-61 |
| NFR3（CameraX） | 未カバー。CameraX 統合コードがどのユニットにも存在しない |
| NFR4（ML Kit Pose Detection） | 未カバー。PoseDetector コンポーネントが存在しない |
| NFR6（JUnit 5 テストフレームワーク） | 未カバー。`build.gradle` / `settings.gradle` が存在せず、テストフレームワークを設定・実行できない |
| NFR8（コミット規約） | プロセス要件。Build and Test で検証不可 |
| NFR9（統合ブランチ main） | プロセス要件。Build and Test で検証不可 |
| 影響 | NFR3/4/6 は実装要件として未充足。NFR8/9 はプロセス要件として運用側で対応 |
| 修正案 | NFR3/4/6 を実装に組み込むか、intention score で既知制限として承認。NFR8/9 は team.md / project.md で運用ルールとして明記 |

### SP-07. intent-statement — MVP／フルパリティ矛盾（判断の要）

| 項目 | 内容 |
|------|------|
| 場所 | `ideation/intent-capture/intent-statement.md` |
| 矛盾 | MVP スコープ宣言と、フルパリティ（全機能移植）を示唆する記述が同居。どの範囲が MVP に含まれるか不明確 |
| 影響 | `unit-of-work.md` のユニット分割（U1-U4）や `walking skeleton` の定義が、どのスコープを前提としているか曖昧 |
| 修正案 | MVP の境界を明確化。含める機能／含めない機能（DimPowerPolicy, SettingsStore 等の ADR-008/009 除外対象）を明記 |

### SP-08. u-types テスト — エッジケース欠如（硬違反）

| 項目 | 内容 |
|------|------|
| 場所 | `construction/u-types/code-generation/reviews/review-01.md` R-01 / `review-02.md` R-01 |
| 現状 | 12 のテストファイルのうち 5 つ（SessionPhaseTest, CameraPositionTest, DetectionPresenceTest, DisplayedPostureTest, MotionUpdateFrequencyTest）が反射的等価アサートのみ（例：`assertEquals(CameraPosition.FRONT, CameraPosition.FRONT)`）。`MotionUpdateFrequencyTest` は「invalid value」テスト未実装 |
| 要件 | team.md Testing Posture：幸福パス＋少なくとも 2 つのエラー/エッジケース |
| 影響 | review-01 で NOT-READY。review-02 では "Unresolved" のまま（修正未適用） |
| 修正案 | 5 テストファイルそれぞれにエラー/エッジケース（範囲外値、null/空白、無効遷移、無効周波数等）を追加。`code-summary.md` のテスト数（DetectionPresenceTest 2 テスト vs 実際 1 テスト）も修正 |

### SP-09. units-generation レビュー所見の残滓（判断の要）

| 項目 | 内容 |
|------|------|
| 場所 | `inception/units-generation/reviews/review-01.md` R-01〜R-04 |
| R-01 Major | `unit-of-work.md` の依存関係プロセが `unit-of-work-dependency.md` のエッジブロックと矛盾（U3 依存先、U4 自己依存、コンポーネント配置誤り） |
| R-02 Major | Walking skeleton が Q5 の回答 A（Types＋Domain＋CameraSessionManager＋PostureSessionManager＋RootView/SplashView）と一致しない（Domain が U4 にあり U2 から到達不能） |
| R-03 Minor | `u4-types` というユニット名が数字で始まり命名規則違反 |
| R-04 Minor | ストーリー・マップに U1 行がない |
| 現状 | review-02.md ですべて "Resolved (reviewer)" だが、diff には両方のレビューが含まれており、初版の矛盾が事実として存在した |
| 修正案 | review-02 の修正がすべてのアーティファクト（`unit-of-work.md`, `unit-of-work-dependency.md`, `unit-of-work-story-map.md`, `traceability.json`）に適用済みか再確認。`u4-types` の残存参照がないことを検証 |

### SP-10. spec.json 8 件の状態（判断の要）

| 項目 | 内容 |
|------|------|
| 場所 | `.kiro/specs/*/spec.json`（8 件） |
| 状態 | すべて `tasks-generated`。`ready_for_implementation` は mixed。`nekoze-fix` のみ `approvals.tasks: false` |
| 影響 | タスク生成済みだが承認が不完全な spec がある。実装開始前に承認ゲートを通過させる必要 |
| 修正案 | `nekoze-fix` の `approvals.tasks` を承認済みにするか、承認フローを完了させる |

### SP-11. intents.json（判断の要）

| 項目 | 内容 |
|------|------|
| 場所 | `aidlc/spaces/default/intents/intents.json` |
| 状態 | `ios-android-port` が `status: complete`、`nice-to-have` が `status: in-flight` |
| 影響 | `ios-android-port` が complete だが、SP-04（テスト未実行）、SP-05（カバレッジ未達）、SP-06（5 uncovered NFR）等の未解決事項がある。complete 宣言は時期尚早 |
| 修正案 | 未解決の Spec 軸違反を解消するまで `status` を `in-flight` に戻すか、既知制限を明記 |

---

## 3. サマリー

### Standards 軸：硬違反 4 件 / 判断の要 8 件

| ID | ヒューリスティック | 判定 | 主要場所 |
|----|---------------------|------|----------|
| S-02 | Duplicated Code | **硬違反** | `contract-summary.md` C-01/C-02/C-03 |
| S-03 | Feature Envy | **硬違反** | `validate_components.py` `layer_of()` |
| S-06 | Repeated Switches | **硬違反** | `validate_components.py` `layer_of()` 連鎖分岐 |
| S-07 | Shotgun Surgery | **硬違反** | `build-and-test-*` 4 ファイルの矛盾記述 |
| S-01 | Mysterious Name | 判断の要 | `validate_components.py`、`components.md` |
| S-04 | Data Clumps | 判断の要 | `contract-summary.md`、`Sources` ブロック重複 |
| S-05 | Primitive Obsession | 判断の要 | `validate_components.py` 文字列参照 |
| S-08 | Divergent Change | 判断の要 | エンティティ数不整合（12 vs 13） |
| S-09 | Speculative Generality | 判断の要 | `validate_components.py` 複数ブロック対応 |
| S-10 | Message Chains | 判断の要 | コンポーネント間相互作用記述 |
| S-11 | Middle Man | 判断の要 | PostureSessionManager 中継役 |
| S-12 | Refused Bequest | 該当なし | 継承関係なし |

### Spec 軸：硬違反 5 件 / 判断の要 6 件

| ID | 判定 | 主要事項 |
|----|------|----------|
| SP-01 | **硬違反** | components.md エンティティ数 13 主張 vs 12 実際 |
| SP-02 | 判断の要 | DisplayedPosture の扱いが不明確 |
| SP-03 | **硬違反** | validate_components.py 依存方向違反（FAIL） |
| SP-04 | **硬違反** | テスト実行有無の矛盾（「全合格」主張 vs 未実行） |
| SP-05 | **硬違反** | カバレッジ 54.5% vs 80% floor 未達 |
| SP-06 | **硬違反** | 5 つの uncovered NFR（NFR3/4/6/8/9） |
| SP-07 | 判断の要 | intent-statement MVP／フルパリティ矛盾 |
| SP-08 | **硬違反** | u-types テストのエッジケース欠如（5 ファイル） |
| SP-09 | 判断の要 | units-generation レビュー所見の残滓 |
| SP-10 | 判断の要 | spec.json 8 件の承認状態 mixed |
| SP-11 | 判断の要 | intents.json `ios-android-port: complete` は時期尚早 |

### 総合所見

本 PR はドキュメント中心（Swift 実装コードなし）であり、Build and Test ステージの実行証拠が不在。カバレッジ floor 未達、5 つの uncovered NFR、テストのエッジケース欠如など、実装品質に関わる硬違反が複数残っている。`intents.json` の `ios-android-port` を `complete` とする前に、SP-04/05/06/08 の解消と SP-01/02/03 の整合修正を必須とし、Standards 軸の S-02/03/06/07 の重複・分岐・矛盾を解消することを推奨する。

---

**報告書作成日**: 2027-01-01  
**レビュー対象 diff**: 7697 行（全行読了済み）  
**レビュー形式**: Standards 軸＋Spec 軸、分離出力、マージ・再ランク付けなし