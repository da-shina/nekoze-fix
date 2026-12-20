# Discovered Rules (Draft)

> このステージのリードが作成した初稿。人間が明示したハード制約のみを記載する。
> memory/team.md の ## Forbidden / ## Mandated に対応。

## Mandated

- ALWAYS すべての処理を端末内で実行する；ネットワーク、サーバー、データベースを持たない（ビジネス制約）
- ALWAYS 従来型コミットのプレフィックス（`fix/`、`feat/`、`refactor/`、`docs/`、`test/`）と日本語の説明を使用する（チーム慣例）
- ALWAYS ドメイン層を純粋に保ち、Services への参照を行わない（重力は値渡しとする）

## Forbidden

- NEVER 認証情報、API キー、シークレットをソースコードにハードコードする（セキュリティ制約）
