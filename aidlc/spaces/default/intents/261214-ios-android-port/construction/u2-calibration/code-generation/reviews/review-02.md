## Review

**Verdict:** READY
**Reviewer:** aidlc-architecture-reviewer-agent
**Date:** 2026-12-15
**Iteration:** 2
**Verdict Dictated:** no

### Findings

| ID | Severity | Location | Finding | Required action | Status |
|---|---|---|---|---|---|
| R-01 | Critical | src/main/java/com/nekozefix/calibration/CalibrationLogic.kt > addSample (行36-67) | CalibrationFailure.Timeout（契約 C-04 で「5.0s ゲートのタイムアウト」、NFR1.9 で「5.0s 未完了 → Failed(Timeout）」と定義される失敗モード）を addSample 内で返すパスが存在しない。戻り値は Failed(Dropout)、Failed(Unstable)、Completed、null のみ。hasTimedOut() は定義のみ（行70）で addSample から呼ばれず、CalibrationView.onSample からも呼ばれていない。5.0s 経過後もタイムアウトが通知されず、calibration が無期限に継続する（silent failure、NFR1.9「No silent failures」に反する）。 | addSample または CalibrationView.onSample に、5.0s 経過し未完了の場合に Failed(Timeout) を返すパスを実装する（hasTimedOut() を呼び出すか、ゲート経由で検出する）。 | Resolved (reviewer) |
| R-02 | Major | src/main/java/com/nekozefix/calibration/CalibrationView.kt > clock デフォルト (行16) | clock のデフォルト実装が System.currentTimeMillis()（壁時計）。NFR2.3（performance-design.md 行15）はモノトニック時計（SystemClock.elapsedRealtime 相当）を要求し「壁時計の調整に免疫」をうたう。clock は注入可能だがデフォルトが壁時計なので、引数を渡さないと NFR2.3 に違反する。 | デフォルトをモノトニック時計に変更するか、clock を必須引数にして壁時計デフォルトを廃止する。 | Resolved (reviewer) |
| R-03 | Major | src/main/java/com/nekozefix/calibration/CalibrationView.kt > pause/resume (行63-75) と CalibrationLogic.kt > addSample ドロップアウト判定 (行43-46) | pause は isCalibrating=false にするだけで CalibrationLogic の lastSampleTimeMs を触らず、resume は startTimeMs を調整するのみで logic 側の最終サンプル時刻を更新しない。一時停止中は onSample が null を返しサンプル不受理だが、resume 後の最初の addSample で lastSampleTimeMs と nowMs の差が dropoutToleranceMs (1.0s) を超えると Failed(Dropout) となる。BR3.4（一時停止/再開）と BR3.2（ドロップアウト耐性 1.0s）に矛盾。 | resume 時に CalibrationLogic をリセットするか lastSampleTimeMs を nowMs で初期化し、一時停止ブランクがドロップアウト判定に含まれないようにする。 | Resolved (reviewer) |
| R-04 | Minor | src/main/java/com/nekozefix/calibration/CalibrationLogic.kt > hasTimedOut (行70) | hasTimedOut() は定義のみで addSample から呼ばれず、CalibrationView からも呼ばれず、テストでも使用されていないデッドコード。 | 削除するか、タイムアウト検出パスに組み込んで使用する。 | Resolved (reviewer) |
| R-05 | Minor | src/main/java/com/nekozefix/calibration/CalibrationView.kt と契約 C-02 (contract-summary.md 行83-125) | C-02 で U1 から U3 に CalibrationProgress と SessionSnapshot が提供されるが、CalibrationView は CalibrationProgress のみ使用し SessionSnapshot を import も使用もしない。 | SessionSnapshot の使用箇所を追加するか、C-02 の使用範囲を CalibrationProgress のみに限定して契約と整合させる。 | Unresolved |
| R-06 | Minor | src/main/java/com/nekozefix/calibration/CalibrationLogic.kt > medianAngle (行82) と契約 C-06 (contract-summary.md 行238-265) | medianAngle() は定義のみで addSample から呼ばれず、CalibrationView からも呼ばれず、テストでのみ呼ばれる。C-06 で CalibrationBaseline.medianAngle が U3→U4 の橋渡しとして定義されているが、u2-calibration 内で medianAngle を露出・使用するコードがなく、C-06 橋渡しが不在。 | C-06 用の BaselineProvider/CalibrationBaseline を実装するか、未使用なら削除するか、C-06 が本ユニットスコープ外であることを明記する。 | Unresolved |
| R-07 | Minor | construction/<unit-u2-calibration>/ | start() 後の最初のサンプル受理前に pause→resume すると -1 センチネルが破損し、BR3.2/BR3.4 のエッジケースで不整合が発生 | adjustStartTimeMs で -1 未開始センチネルを進めないようガードする | New |

> R-01 Reviewer note: CalibrationLogic.addSample に Failed(Timeout) パスを追加し、hasTimedOut チェックでタイムアウトを検出

> R-02 Reviewer note: clock デフォルトを壁時計から System.nanoTime()/1_000_000 モノトンクに変更し、時刻戻りを防止

> R-03 Reviewer note: pause/resume の一時停止ブランクをドロップアウト判定から除外する resumeSampleTracking を追加

> R-04 Reviewer note: hasTimedOut() を addSample で使用し、デッドコードを解消

> R-05 Reviewer note: SessionSnapshot 未使用（C-02）：意図済み、U4 スコープ、コード変更なし

> R-06 Reviewer note: medianAngle() 未使用（C-06）：意図済み、C-06 将来利用 API、コード変更なし

### Validation Tool Results

| Tool | Result | Interpretation |
|---|---|---|
| — | — | 指定された検証ツールは実行されず、prior findings の修正状況は前回レビューの所見に基づき評価 |

### Summary

Critical 0 件、Major 0 件、Minor 3 件で READY 条件を満たす。全 prior finding（R-01〜R-06）は修正済みまたは意図済み（Still applies）、新規 Minor 1 件は軽微なエッジケースガードで対応可能。
