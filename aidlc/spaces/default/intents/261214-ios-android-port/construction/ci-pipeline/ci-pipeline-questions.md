# CI Pipeline — Questions

## Q1. [CI] どの CI ツールを使用しますか？

ビルド・テスト実行を回す CI ツールを選択してください。

- A. CodePipeline / CodeBuild
- B. GitHub Actions
- C. Jenkins
- X. Other (please specify)

[Answer]: GitHub Actions

## Q2. [デプロイ] ブランチ戦略は？

チームの `## Way of Working`（GitHub Flow / トランクベース開発）に合わせて選択してください。

- A. トランクベース開発（main へ短命ブランチをスクワッシュマージ）
- B. GitHub Flow（main + フィーチャーブランチ + PR）
- C. GitFlow（main/develop + feature/release/hotfix）
- D. リリースブランチ（main + リリースブランチ）
- X. Other (please specify)

[Answer]: GitHub Flow

## Q3. [品質] マージ前の品質ゲートは？（複数選択可）

パイプラインでブロッキングとする品質ゲートを選択してください。

- A. リンター（lint エラーなし）
- B. テストカバー率（>= 80% 行カバー率、低下なし）
- C. セキュリティスキャン（Critical/High なし）
- D. 統合テスト（100% パス）
- E. 手動承認（テックリード / プロダクトオーナー）
- X. Other (please specify)

[Answer]: リンター、テストカバー率

## Q4. [リリース] アーティファクトリポジトリは？

ビルド成果物を保管するリポジトリを選択してください。

- A. Amazon ECR
- B. AWS CodeArtifact
- C. Amazon S3
- X. Other (please specify)

[Answer]: なし