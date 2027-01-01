# Team-Level Rules

> This team's affirmed practices and corrections. Loaded after `org.md` as
> strict-additive guidance.
> Populated by the practices-discovery affirmation gate. Edit at the gate,
> not directly.

## Way of Working

チームは GitHub Flow に準拠したトランクベース開発を行う。作業ブランチは `main` から切り出し、短命の機能ブランチとして運用し、完了後はプルリクエスト経由で `main` へマージする。

- **Integration branch**: main
- ブランチ命名: `feature/*`、`fix/*`、`refactor/*` など、既存の git 履歴の慣例を維持
- コミットメッセージは Conventional Commits 形式 `<type>(<feature>): <要約>` に統一する（type は `feat` / `fix` / `docs` / `refactor` / `revert` / `wip`、feature は spec 名、要約は日本語）。詳細は `.kiro/steering/structure.md` の Commit Convention に従う
- マージはスクワッシュまたはリベースを用いて `main` 上に線形ヒストリーを維持。通常のマージコミットを作成するマージは選択肢から除外
- ホットフィックスは `main` から切り出し、expedited レビューを経て `main` へ戻す

## Walking Skeleton

ウォーキングスケルトンは、Android 移植における最小の統合済みスライス（Types → Domain → Services → Session → UI が一貫して動作する一端）とする。org.md の skeleton 設定が off の場合、または Unit DAG がない場合はスケルトンのチェックポイントを省略する。それ以外の場合、全パーツ単位のステージ（コード生成を含む）を通し、意図に記録された Construction Verification Command でエンドツーエンドを検証した上で、人間のスケルトンチェックポイント承認を必要とする。

- スケルトンは本プロジェクトのリアルなエンドツーエンド結果を示すものでなければならない
- スケルトン承認後、Construction の自律性・ゲート方針を決定する
- Construction Checkpoints は enabled、Construction Execution は serial、unit-major

## Testing Posture

- **Methodology**: test-after
- **Ordering**: 適用可能な各テスト層（Types → Domain → Services → Session → UI）を実装した後、各層のテストを記述・実行し、既存スイートを緑のまま保つ。
- mvp スコープでは 80% 行カバー率の下限とマージ前の CI 実行を追加（org.md の Testing Posture により）
- 猫背判定ゲート（5.0 秒継続）や校正蓄積（5.0 秒安定）などタイミングクリティカルなドメインロジックには、幸福パスと少なくとも 2 つのエラー/エッジケースをカバーするテストを設ける

## Guard Policy

<!-- Affirmed by the team. Mode: strict, relaxed, or off. Strict here holds for every intent, whatever one person asks in chat; relaxed or off here applies to every intent whose policy came from its scope, unless project.md or the person sets another; changing this line changes it. A section under the retired Change Control heading, written by an earlier release, is still read. -->

## Deployment

- アプリは完全に端末内処理であり、ネットワーク・バックエンド・データベースを持たない
- マージ時にステージング相当の配信（内部テストトラック / アルファ）へデプロイする
- 本番リリース（Play Store プロダクショントラック）は手動承認（テックリード + プロダクトオーナー）を経て行う
- 各デプロイにはスモークテスト／ヘルスチェックを定義し、ロールバック手順を必ず含める

## Code Style

- 言語: Kotlin（Android 移植インテント ios-android-port に限り、Swift のスタイルを持ち込まず Kotlin イディオムに従う。iOS 向けインテントではこの指定は適用されない）
- フォーマッタ: ktlint / Google Java Format に準ずる（Android 移植インテント ios-android-port に限り適用。iOS 向けインテントでは適用されない）
- リンター: detekt（CI 前に実行し失敗時はブロック。Android 移植インテント ios-android-port に限り適用。iOS 向けインテントでは適用されない）
- 命名規則: camelCase（Kotlin イディオム）
- シークレットはハードコードせず、環境変数またはシークレットマネージャを使用
## Forbidden

<!-- Team-specific forbidden patterns -->

## Mandated

<!-- Team-specific mandates -->

## Corrections

<!-- Self-learning loop appends here. -->
