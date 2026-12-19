package com.nekozefix.ui

import com.nekozefix.session.PostureSessionManager
import com.nekozefix.types.SessionPhase

/// アプリのルートビュー。
/// セッションフェーズに応じて Splash / Permission / Calibration / Monitor ビューを切り替える (FR1.1, FR1.2, BR2.1, BR2.2)。
/// バックグラウンド/フォアグラウンド復帰もここで受け付け、セッションに委ねる (FR6.1, FR6.2, BR2.9, BR2.10)。
class RootView(private val session: PostureSessionManager) {

    /** 現在アクティブなセッションフェーズ。 */
    val currentPhase: SessionPhase get() = session.phase

    /** 現在表示すべきビューの識別子。 */
    fun currentViewId(): ViewId {
        return when (val phase = session.phase) {
            SessionPhase.Splash -> ViewId.Splash
            SessionPhase.Permission -> ViewId.Permission
            SessionPhase.Calibration -> ViewId.Calibration
            SessionPhase.Monitoring -> ViewId.Monitoring
        }
    }

    /** アプリ起動時の初期化：スプラッシュ表示から許可フェーズへ遷移 (BR2.1, BR2.2)。 */
    fun onLaunch() {
        session.setPhase(SessionPhase.Permission)
    }

    /** バックグラウンド遷移：カメラ/オーディオを一時停止し監視フラグを保持 (BR2.9)。 */
    fun onBackground() {
        session.onBackground()
    }

    /** フォアグラウンド復帰：監視フラグ且つ校正完了なら監視を再開 (BR2.10)。 */
    fun onForeground() {
        session.onForeground()
    }
}

/// 表示可能なビュー識別子。各ビューにテストオートメーション用の data-testid を持たせる。
sealed class ViewId(val dataTestId: String) {
    object Splash : ViewId("view-splash")
    object Permission : ViewId("view-permission")
    object Calibration : ViewId("view-calibration")
    object Monitoring : ViewId("view-monitoring")
}
