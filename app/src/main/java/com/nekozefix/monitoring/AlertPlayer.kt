package com.nekozefix.monitoring

/// アラート再生サービス。
/// MediaPlayer によるループ再生を制御し、SlouchDetected で開始、SlouchCleared で即時停止する (FR5.1, FR5.2, FR5.3)。
/// SessionError（CameraUnavailable / SessionNotInitialized）はログのみ、再試行なし、クラッシュ伝搬なし（C-05 エラーパス方針）。
class AlertPlayer(
    private val mediaPlayer: AlertMediaPlayer,
    /** アラート音声の raw リソース ID。プロダクションは R.raw.alert_sound を渡す。 */
    private val alertResId: Int
) {

    /** アラート再生中か。 */
    private var alertActive: Boolean = false

    /** アラートループを開始する。すでに再生中なら何もしない。 */
    fun startAlertLoop() {
        if (alertActive) return
        mediaPlayer.startLooping(alertResId)
        alertActive = true
    }

    /** アラートループを停止する。再生中でなければ何もしない。 */
    fun stopAlertLoop() {
        if (!alertActive) return
        mediaPlayer.stop()
        alertActive = false
    }

    /** アラート再生中かを返す。 */
    fun isAlertActive(): Boolean = alertActive
}
