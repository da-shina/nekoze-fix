package com.nekozefix.calibration

import com.nekozefix.session.CalibrationFailure
import com.nekozefix.session.CalibrationListener
import com.nekozefix.session.CalibrationResult
import com.nekozefix.session.PostureSessionManager
import com.nekozefix.types.CameraAuthorization
import com.nekozefix.types.CalibrationProgress
import com.nekozefix.types.SkeletonGuide

/// 校正画面。カメラプレビュー、姿勢オーバーレイ、5.0s タイマー表示、
/// タップ開始/一時停止/再開を提供する (FR3, BR3.1-BR3.6)。
/// Android フレームワーク非依存のプレーンクラス。JUnit 5 でテスト可能。
class CalibrationView(
    private val session: PostureSessionManager,
    private val logic: CalibrationLogic,
    private val listener: CalibrationListener?,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000 },
    /** 骨格ガイド更新時の通知（Compose 再構成トリガー用）。 */
    var onSkeletonGuideChanged: (SkeletonGuide) -> Unit = {},
) {

    /** 校正中か。 */
    var isCalibrating: Boolean = false
        private set

    /** 経過秒数（0.0..5.0、BR3.6）。 */
    var elapsedSeconds: Float = 0.0f
        private set

    /** 最新の校正進捗。 */
    var progress: CalibrationProgress? = null
        private set

    /** カメラ権限状態（U1のCameraAuthorization、C-02）。 */
    var cameraAuthorization: CameraAuthorization = CameraAuthorization.NOT_DETERMINED

    /** 校正開始時刻（ミリ秒、-1 は未開始）。 */
    private var startTimeMs: Long = -1

    /** 一時停止開始時刻（-1 は一時停止中でない）。 */
    private var pauseStartMs: Long = -1

    /** 最新フレームの骨格ガイド（画面フィードバック表示用、PoseFrameRouter が更新する）。 */
    var skeletonGuide: SkeletonGuide = SkeletonGuide()
        private set

    /** 人物が検出されているか（最新フレーム基準）。 */
    var isPersonDetected: Boolean = false
        private set

    /** 人物はいるが肩キーポイントが欠測しているか。 */
    var isShoulderMissing: Boolean = false
        private set

    /** 両耳キーポイントが欠測しているか。 */
    var isEarMissing: Boolean = false
        private set

    /** 一時停止中か（原典の isCalibrationPaused 相当、取り消し線表示用）。 */
    val isPaused: Boolean
        get() = !isCalibrating && pauseStartMs >= 0 && progress != null

    /** 校正完了までの残り秒数（SPEC-mod-ui-08、CalibrationProgress 状態から導出、要求安定時間 5.0s 基準）。 */
    val remainingSeconds: Float
        get() = when {
            !isCalibrating && progress == null -> REQUIRED_STABLE_SECONDS // waitingForPerson
            isCalibrating -> (REQUIRED_STABLE_SECONDS - elapsedSeconds).coerceIn(0.0f, REQUIRED_STABLE_SECONDS) // accumulating
            else -> 0.0f // completed
        }

    /** 画面フィードバック向けの進捗メッセージ（原典 CalibrationView.progressMessage 相当）。 */
    val progressMessage: String
        get() = when {
            !isPersonDetected -> "人物が検出されません"
            isShoulderMissing -> "肩を認識できません。画面に肩まで収めてください。"
            isEarMissing -> "耳を認識できません。顔全体を画面に収めてください"
            else -> ""
        }

    /** PoseFrameRouter から最新フレームの認識フィードバックを受理する。 */
    fun updateSkeleton(
        guide: SkeletonGuide,
        personDetected: Boolean,
        shoulderMissing: Boolean,
        earMissing: Boolean,
    ) {
        skeletonGuide = guide
        isPersonDetected = personDetected
        isShoulderMissing = shoulderMissing
        isEarMissing = earMissing
        onSkeletonGuideChanged(guide)
    }

    /** 蓄積済み安定サンプルの中央値角度（基準保存用）。 */
    fun medianAngle(): Float? = logic.medianAngle()

    private companion object {
        /** 要求安定時間（秒）。SPEC-mod-ui-08 の表示基準。 */
        const val REQUIRED_STABLE_SECONDS = 5.0f
    }

    /** インタラクティブUI要素の data-testid（テストオートメーション用）。 */
    object TestId {
        const val View = "view-calibration"
        const val StartButton = "btn-start-calibration"
        const val PauseButton = "btn-pause-calibration"
        const val ResumeButton = "btn-resume-calibration"
        const val TimerDisplay = "view-calibration-timer"
        const val PostureOverlay = "view-calibration-overlay"
    }

    /** 校正を開始する (BR3.1)。カメラ権限未許可時は開始しない。 */
    fun start(nowMs: Long = clock()) {
        if (isCalibrating) return
        if (cameraAuthorization == CameraAuthorization.DENIED) return
        isCalibrating = true
        startTimeMs = nowMs
        pauseStartMs = -1
        logic.reset()
        elapsedSeconds = 0.0f
        progress = CalibrationProgress(0.0f, 0)
    }

    /** 校正を一時停止する (BR3.4)。 */
    fun pause(nowMs: Long) {
        if (!isCalibrating || pauseStartMs >= 0) return
        isCalibrating = false
        pauseStartMs = nowMs
    }

    /** 校正を再開する (BR3.4)。一時停止ブランクをドロップアウト判定とタイムアウト判定に含めない。 */
    fun resume(nowMs: Long) {
        if (isCalibrating || pauseStartMs < 0) return
        val pauseDurationMs = nowMs - pauseStartMs
        startTimeMs += pauseDurationMs
        logic.adjustStartTimeMs(pauseDurationMs)
        pauseStartMs = -1
        isCalibrating = true
        logic.resumeSampleTracking(nowMs)
    }

    /** タップによる開始/一時停止/再開を切り替える (BR3.4)。 */
    fun toggle(nowMs: Long) {
        if (isCalibrating) pause(nowMs) else resume(nowMs)
    }

    /** 指定時刻における経過秒数（0.0..5.0）。 */
    private fun elapsedAt(nowMs: Long): Float {
        if (startTimeMs < 0) return 0.0f
        val endMs = if (isCalibrating) nowMs else pauseStartMs.coerceAtLeast(0L)
        val ms = endMs - startTimeMs
        return ms.coerceIn(0L, 5000L) / 1000f
    }

    /**
     * 姿勢角度サンプルを1件受理し、校正結果を返す。
     * 完了時はセッションを監視フェーズへ遷移し、リスナーに通知する (C-04, BR3.3)。
     *
     * @param angleDegrees 姿勢角度（度）
     * @param nowMs モノトニック時刻（ミリ秒）
     * @return 校正結果（進行中なら null）
     */
    fun onSample(angleDegrees: Float, nowMs: Long): CalibrationResult? {
        if (!isCalibrating) return null
        val result = logic.addSample(angleDegrees, nowMs)
        elapsedSeconds = elapsedAt(nowMs)
        progress = CalibrationProgress(elapsedSeconds, logic.sampleCount())
        result?.let { onResult(it) }
        return result
    }

    private fun onResult(result: CalibrationResult) {
        when (result) {
            is CalibrationResult.Completed -> {
                isCalibrating = false
                session.completeCalibration() // setPhase(Monitoring) (BR3.3)
                listener?.onCalibrationResult(result) // C-04
            }
            is CalibrationResult.Failed -> when (result.reason) {
                is CalibrationFailure.Timeout -> {
                    // 5.0s タイムアウト：校正を終了
                    isCalibrating = false
                    listener?.onCalibrationResult(result)
                }
                is CalibrationFailure.Dropout -> {
                    // 1.0s 以上サンプル途切れ：校正を終了
                    isCalibrating = false
                    listener?.onCalibrationResult(result)
                }
                is CalibrationFailure.Unstable -> {
                    // ユーザーの動きで一時的に不安定：リセットのみで校正を継続
                    logic.reset()
                    listener?.onCalibrationResult(result)
                }
                is CalibrationFailure.Cancelled -> {
                    // ユーザーによるキャンセル：校正を終了
                    isCalibrating = false
                    listener?.onCalibrationResult(result)
                }
            }
        }
    }
}
