# Evidence (Draft)

## Participants

- リード（aidlc-pipeline-deploy-agent、CI/CD・リリース担当）のみ。Collaborators は off で、サポートエージェントの派遣はなし。貢献ファイルなし。

## Inspected artifacts

- `aidlc/spaces/default/intents/261214-ios-android-port/aidlc-state.md` — プロジェクト種別 Brownfield、スコープ mvp、深度 Standard、フェーズ inception、ステージ practices-discovery。Guard Policy off、Sensors on、Learnings on、Summary Confirmation on、Plan Approval on、Collaborators off、Construction Checkpoints enabled、Construction Execution serial、unit-major。
- `aidlc/spaces/default/codekb/NekozeFix-spec/business-overview.md` — iOS 姿勢矯正／なでしこ検知アプリ、iOS 17 ベース、端末内処理のみ、ネットワーク／バックエンド／データベースなし、4 設定を UserDefaults に保持、ポートレート／ランドスケープ・前後カメラ切り替え対応。
- `aidlc/spaces/default/codekb/NekozeFix-spec/architecture.md` — 5 層単方向依存（UI → Session → Services → Domain → Types）、`@MainActor` セッションマネージャ、テストスイート／ビルド／CI なし。
- `aidlc/spaces/default/codekb/NekozeFix-spec/code-structure.md` — Markdown 仕様リポジトリ、ビルド可能なアプリコードなし、パッケージマニフェストなし、テストスイートなし、CI 設定なし。原典ソースは `/Users/cabos/GitHub/nekoze-fix/NekozeFix`（参照のみ）。
- `aidlc/spaces/default/codekb/NekozeFix-spec/api-documentation.md` — 15 の外部 API 契約（すべて Apple システムフレームワーク）、ネットワーク API なし。境界でのエラーハンドリング文書化済み。
- `aidlc/spaces/default/codekb/NekozeFix-spec/component-inventory.md` — 23 Swift ソースコンポーネント、5 層、エントリポイント 1、`PostureSessionManager` が神オブジェクト、`PostureTypes` が普遍契約。
- `aidlc/spaces/default/codekb/NekozeFix-spec/technology-stack.md` — Swift／SwiftUI、AVFoundation、CoreMotion、Vision、QuartzCore、UIKit、Combine、Foundation。ビルド／ツールングなし。
- `aidlc/spaces/default/codekb/NekozeFix-spec/dependencies.md` — 外部パッケージ依存ゼロ、Apple システムフレームワークのみ。
- `aidlc/spaces/default/codekb/NekozeFix-spec/code-quality-assessment.md` — テスト／リンタ／CI なし、全仕様 `verification: unverified`、タイミングクリティカルな動的検証未実施。

## Inspected git state

- カレントブランチ: `main`。HEAD: `fe63dbb3ab4cbe7b570f6b7300ba04a9a428af90`。
- リモート: `origin git@github.com:da-shina/nekoze-fix.git`。
- ブランチ慣例: `feature/*`（リモート追跡のみ）、`fix/*`、`refactor/*`、`license/*`、`guardrail/*`。プルリクエスト番号付きマージコミット（例: `Merge pull request #34`）。
- コミットメッセージ: 従来型コミット＋日本語説明（例: `fix(ipad-keypoint): iPad landscape でカメラ解像度を 720p に変更しキーポイント認識を改善`）。

## Interview decisions

インタビューの 5 問すべてに "A"（リード初稿をそのまま承認）が回答された。

- Q1 Way of Working: A → 統合ブランチは `main`
- Q2 Walking Skeleton: A → ウォーキングスケルトンを先に構築（Types → Domain → Services → Session → UI）、Construction Verification Command で E2E 検証後、人間のスケルトンチェックポイント承認
- Q3 Testing Posture: A → test-after、各テスト層を実装後その層のテストを記述・実行、mvp スコープで 80% 行カバー率の下限とマージ前 CI 実行
- Q4 Deployment: A → マージ時にステージング相当（内部テストトラック／アルファ）へデプロイ、本番（Play Store プロダクショントラック）は手動承認（テックリード＋プロダクトオーナー）＋ スモークテストとロールバックを必須化
- Q5 Code Style: A → Kotlin イディオム、ktlint/detekt、camelCase、シークレットのハードコード禁止

## Unresolved uncertainty

- Android ビルドツールング（Gradle 等）の選定が未定。
- テストフレームワーク（JUnit 等）・カバー率計測ツールの選定が未定。
- CI プロバイダ（GitHub Actions 等）の選定が未定。
- アプリ署名・配信トラック（内部テスト／アルファ／プロダクション）の運用詳細が未定。
- ウォーキングスケルトンが本プロジェクトの性質（仕様リポジトリからの移植）に適合するかの判断が未完了。
