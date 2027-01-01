package com.nekozefix.session

import com.nekozefix.types.CameraAuthorization
import com.nekozefix.types.SessionPhase
import kotlin.Result

/// セッションフェーズの状態機械 (4 相: Splash → Permission → Calibration → Monitoring)。
/// フェーズ遷移は setPhase のみが書き込み経路 (BR2.7)、常に 1 つのフェーズのみが有効 (BR2.8)。
/// NekozeFixApp が唯一のインスタンスを所有し、RootView に注入する (FR1, FR1.1, FR1.2)。
/// C-05 SessionController を実装し、U4（u3-monitoring）から姿勢イベントとアラート制御を受け付ける。
class PostureSessionManager : SessionController {

    /** 現在のフェーズ（読み取り専用。書き込みは setPhase 経由のみ） */
    private var _phase: SessionPhase = SessionPhase.Splash
    val phase: SessionPhase get() = _phase

    /** 監視フラグ。バックグラウンド時も維持される (BR2.9)。 */
    private var monitoringFlag: Boolean = false
    val isMonitoring: Boolean get() = monitoringFlag

    /** 校正完了フラグ。 */
    private var calibrationComplete: Boolean = false
    val isCalibrationComplete: Boolean get() = calibrationComplete

    /** バックグラウンド中か。 */
    private var backgrounded: Boolean = false
    val isBackgrounded: Boolean get() = backgrounded

    /** カメラ権限状態。未許可時は C-05 の CameraUnavailable を返す経路を持つ。 */
    private var cameraAuthorization: CameraAuthorization = CameraAuthorization.NOT_DETERMINED
    val isCameraAuthorized: Boolean get() = cameraAuthorization == CameraAuthorization.GRANTED

    /** フェーズ遷移の唯一の書き込み経路 (BR2.7, BR2.8)。 */
    fun setPhase(newPhase: SessionPhase) {
        _phase = newPhase
    }

    /** カメラ権限が許可されたときの遷移：許可 → 校正 (BR2.4)。 */
    fun grantCameraPermission() {
        cameraAuthorization = CameraAuthorization.GRANTED
        setPhase(SessionPhase.Calibration)
    }

    /** カメラ権限が拒否されたとき：許可フェーズに留まり再試行/設定パスを提示 (BR2.5)。 */
    fun denyCameraPermission() {
        cameraAuthorization = CameraAuthorization.DENIED
        // 許可フェーズを維持。UI 側が PermissionContent.Denied を表示する。
    }

    /** 校正完了：監視フラグを立て、監視フェーズへ遷移 (U3 から呼ばれる)。 */
    fun completeCalibration() {
        calibrationComplete = true
        monitoringFlag = true
        setPhase(SessionPhase.Monitoring)
    }

    /** バックグラウンド遷移：カメラ/オーディオを一時停止し監視フラグを維持 (BR2.9)。 */
    fun onBackground() {
        backgrounded = true
    }

    /** フォアグラウンド復帰：監視フラグ且つ校正完了なら監視を再開、そうでなければ現フェーズを維持 (BR2.10)。 */
    fun onForeground() {
        backgrounded = false
        if (monitoringFlag && calibrationComplete) {
            setPhase(SessionPhase.Monitoring)
        }
    }

    // --- C-05 SessionController 実装 ---

    /** 姿勢イベントを処理する。未初期化セッションは SessionNotInitialized、それ以外は成功を返す。 */
    override fun onPostureEvent(event: PostureEvent): Result<Unit> {
        if (_phase != SessionPhase.Monitoring) {
            return Result.failure<Unit>(SessionError.SessionNotInitialized)
        }
        return when (event) {
            is PostureEvent.VerdictReceived -> {
                // 評価を U4 側へ反映（現状は状態のみ保持し、評決は値渡しで受け取る）
                Result.success(Unit)
            }
            PostureEvent.SlouchDetected -> {
                // SlouchDetected は純粋なイベント通知（spec: C-05 via AlertPlayer）。
                // セッションフラグへの副作用は持たせない。
                Result.success(Unit)
            }
            PostureEvent.SlouchCleared -> {
                Result.success(Unit)
            }
        }
    }

    /** アラートループを開始する。カメラ未許可時は CameraUnavailable を返す。 */
    override fun startAlertLoop(): Result<Unit> {
        if (cameraAuthorization != CameraAuthorization.GRANTED) {
            return Result.failure<Unit>(SessionError.CameraUnavailable)
        }
        monitoringFlag = true
        return Result.success(Unit)
    }

    /** アラートループを停止する。監視フラグを下ろし、成功を返す。 */
    override fun stopAlertLoop(): Result<Unit> {
        monitoringFlag = false
        return Result.success(Unit)
    }
}
