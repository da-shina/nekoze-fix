package com.nekozefix.session

import kotlin.Result

/// セッションコントローラ（C-05）。
/// U2（PostureSessionManager）が提供し、U4（u3-monitoring）が呼び出し側として利用する。
/// すべての呼び出しは同期的に結果を返し、自動リトライは行わない。
interface SessionController {

    /// 姿勢イベントを処理する。成功時は Unit、エラー時は SessionError（ログのみ、再試行なし）。
    fun onPostureEvent(event: PostureEvent): Result<Unit>

    /// アラートループを開始する。成功時は Unit、エラー時は SessionError。
    fun startAlertLoop(): Result<Unit>

    /// アラートループを停止する。成功時は Unit、エラー時は SessionError。
    fun stopAlertLoop(): Result<Unit>
}
