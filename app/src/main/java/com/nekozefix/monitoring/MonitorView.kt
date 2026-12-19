package com.nekozefix.monitoring

import com.nekozefix.calibration.BaselineProvider
import com.nekozefix.calibration.CalibrationBaseline
import com.nekozefix.session.PostureEvent
import com.nekozefix.session.SessionController
import com.nekozefix.types.DisplayedPosture

/// 監視画面（ルート UI）。
/// 姿勢インジケータ、5.0s タイマー、閾値スライダー（MVP は固定デフォルト）、制御ボタン、ディムオーバーレイ、アラートステータスバナーを保持する。
/// C-05 経由で PostureSessionManager から姿勢評決・アラート状態を受信し、AlertPlayer を制御する (FR4, FR4.1, FR5, FR5.1, FR5.2)。
/// C-06 の BaselineProvider を消費し、校正基線を監視開始時に適用する。
class MonitorView(
    private val session: SessionController,
    private val alertPlayer: AlertPlayer,
    private val baselineProvider: BaselineProvider
) {

    /** 現在の姿勢評決。 */
    var currentVerdict: DisplayedPosture = DisplayedPosture.NOT_DETECTED
        private set

    /** アラート有効状態。 */
    var alertActive: Boolean = false
        private set

    /** 監視中か。 */
    var isMonitoring: Boolean = false
        private set

    /** タイマー表示秒数。 */
    var timerSeconds: Float = 0.0f
        private set

    /** 最後に評決を受信した時刻（エポックミリ秒、VerdictReceived から更新）。 */
    var lastVerdictReceivedAt: Long = 0L
        private set

    /** 現在適用中の校正基線（C-06）。未適用なら null。 */
    var currentBaseline: CalibrationBaseline? = null
        private set

    /** 姿勢イベントを処理する。C-05 セッションへ通知し、スラッチ検出/解消でアラートを開始/停止する。 */
    fun onPostureEvent(event: PostureEvent) {
        val result = session.onPostureEvent(event)
        if (!result.isSuccess) return // C-05 エラーパス：ログのみ、状態変更なし、再試行なし

        when (event) {
            is PostureEvent.VerdictReceived -> {
                currentVerdict = event.verdict.verdict
                lastVerdictReceivedAt = event.timestamp
            }
            PostureEvent.SlouchDetected -> {
                alertPlayer.startAlertLoop()
                alertActive = true
            }
            PostureEvent.SlouchCleared -> {
                alertPlayer.stopAlertLoop()
                alertActive = false
            }
        }
    }

    /** 監視を開始する。C-06 の校正基線を取得し適用する（失敗しても監視は継続）。 */
    fun startMonitoring() {
        isMonitoring = true
        timerSeconds = 0.0f
        applyBaseline()
    }

    /** C-06 ベースラインを取得し currentBaseline に反映する。失敗は黙って継続（MVP ポリシー）。 */
    private fun applyBaseline() {
        val result = baselineProvider.getBaseline()
        if (result.isSuccess) {
            currentBaseline = result.getOrDefault(null)
        }
    }

    /** 監視を停止する。 */
    fun stopMonitoring() {
        isMonitoring = false
        timerSeconds = 0.0f
    }

    /** 監視をリセットする（アラートも停止）。 */
    fun resetMonitoring() {
        isMonitoring = false
        timerSeconds = 0.0f
        currentVerdict = DisplayedPosture.NOT_DETECTED
        currentBaseline = null
        alertPlayer.stopAlertLoop()
        alertActive = false
    }

    // ===== UI コンポーネント =====

    /** 姿勢インジケータ：good / slouch / not-detected を色付きで表示。 */
    class PostureIndicator(val verdict: DisplayedPosture) {
        fun colorToken(): PostureColor = when (verdict) {
            DisplayedPosture.GOOD -> PostureColor.GOOD
            DisplayedPosture.SLOUCH -> PostureColor.SLOUCH
            DisplayedPosture.NOT_DETECTED -> PostureColor.NOT_DETECTED
        }
    }

    /**
     * インジケータ色の意味トークン。Android の画面層がこれを R.color.monitor_* へ変換する。
     * 純Kotlin側では Android リソースに依存しないためにトークンで扱う。
     */
    enum class PostureColor {
        GOOD, SLOUCH, NOT_DETECTED
    }

    /** 閾値スライダー：MVP は固定デフォルト閾値を使用（post-MVP でユーザー調整可）。 */
    class ThresholdSlider {
        /** 固定デフォルト角度閾値（度）。 */
        val defaultAngleThreshold: Float = 15.0f
        /** 固定デフォルト距離閾値。 */
        val defaultDistanceThreshold: Float = 0.15f
    }

    /** 制御ボタン：start / stop / reset。 */
    class ControlButtons(
        private val onStart: () -> Unit,
        private val onStop: () -> Unit,
        private val onReset: () -> Unit
    ) {
        fun tapStart() { onStart() }
        fun tapStop() { onStop() }
        fun tapReset() { onReset() }
    }

    /** ディムオーバーレイ：長時間不在時に画面を暗める。 */
    class DimOverlay(var isDimmed: Boolean = false)

    /** アラートステータスバナー：アラート有効/無効を表示。 */
    class AlertStateBanner(var alertActive: Boolean = false)
}

/// 監視画面のインタラクティブ UI 要素識別子（data-testid 用）。
sealed class MonitorViewId(val dataTestId: String) {
    object PostureIndicatorGood : MonitorViewId("indicator-good")
    object PostureIndicatorSlouch : MonitorViewId("indicator-slouch")
    object PostureIndicatorNotDetected : MonitorViewId("indicator-not-detected")
    object ButtonStart : MonitorViewId("button-start")
    object ButtonStop : MonitorViewId("button-stop")
    object ButtonReset : MonitorViewId("button-reset")
    object AlertBanner : MonitorViewId("alert-banner")
    object DimOverlay : MonitorViewId("dim-overlay")
    object ThresholdSlider : MonitorViewId("threshold-slider")
    object TimerDisplay : MonitorViewId("timer-display")
}
