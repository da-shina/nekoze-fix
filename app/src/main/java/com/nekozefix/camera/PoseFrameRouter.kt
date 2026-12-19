package com.nekozefix.camera

import com.nekozefix.calibration.BaselineProvider
import com.nekozefix.calibration.CalibrationView
import com.nekozefix.calibration.TimedConditionGate
import com.nekozefix.domain.PostureAnalyzer
import com.nekozefix.monitoring.MonitorView
import com.nekozefix.services.DimPowerPolicy
import com.nekozefix.session.PostureEvent
import com.nekozefix.types.DisplayedPosture
import com.nekozefix.types.PoseFrame
import kotlin.math.abs

/**
 * カメラフレーム([PoseFrame])を現在のフェーズに応じて振り分ける接着層。
 *
 * - 校正中: 近側の肩-耳角度を算出して [CalibrationView.onSample] へ渡す
 * - 監視中: [PostureAnalyzer] の評決を [MonitorView] へ通知し、
 *   猫背が5秒連続したらアラート開始、解消したら停止する
 *
 * カメラ・ML Kit には依存しない純Kotlinコードとして単体テスト可能にする。
 */
class PoseFrameRouter(
    private val calibrationView: CalibrationView,
    private val monitorView: MonitorView,
    private val baselineProvider: BaselineProvider,
    private val frameThrottle: FrameThrottle,
    private val dimPowerPolicy: DimPowerPolicy,
    private val analyzer: PostureAnalyzer = PostureAnalyzer(),
    private val onUpdate: () -> Unit = {},
) {

    private val slouchGate = TimedConditionGate(SLOUCH_CONFIRMATION_MS)

    fun onPoseFrame(frame: PoseFrame) {
        // FrameThrottle による推論間引き
        if (!frameThrottle.shouldInfer(frame.timestamp)) return

        if (calibrationView.isCalibrating) {
            val angle = nearSideEarShoulderAngleDegrees(frame) ?: return
            calibrationView.onSample(angle, frame.timestamp)
            onUpdate()
            return
        }

        if (monitorView.isMonitoring) {
            val baseline = baselineProvider.getBaseline().getOrNull() ?: return
            val verdict = analyzer.analyze(frame, baseline.referenceVector)
            monitorView.onPostureEvent(PostureEvent.VerdictReceived(verdict, frame.timestamp))

            val slouchConfirmed = slouchGate.check(
                conditionMet = verdict.verdict == DisplayedPosture.SLOUCH,
                nowMs = frame.timestamp,
            )
            if (slouchConfirmed) {
                monitorView.onPostureEvent(PostureEvent.SlouchDetected)
            } else if (verdict.verdict != DisplayedPosture.SLOUCH && monitorView.alertActive) {
                monitorView.onPostureEvent(PostureEvent.SlouchCleared)
            }
            onUpdate()
        }
    }

    /**
     * [PostureAnalyzer] と同じ近側選択で肩-耳角度(度)を算出する。
     * 左肩が存在し右肩より左(画像上)に無ければ左側、それ以外は右側を選ぶ。
     */
    private fun nearSideEarShoulderAngleDegrees(frame: PoseFrame): Float? {
        val leftShoulder = frame.keypoints.firstOrNull { it.id == LEFT_SHOULDER_ID }
        val rightShoulder = frame.keypoints.firstOrNull { it.id == RIGHT_SHOULDER_ID }

        val (shoulder, earId) = if (
            leftShoulder != null && (rightShoulder == null || leftShoulder.x <= rightShoulder.x)
        ) {
            leftShoulder to LEFT_EAR_ID
        } else if (rightShoulder != null) {
            rightShoulder to RIGHT_EAR_ID
        } else {
            return null
        }

        val ear = frame.keypoints.firstOrNull { it.id == earId } ?: return null
        val dx = ear.x - shoulder.x
        val dy = ear.y - shoulder.y
        return abs(Math.toDegrees(Math.atan2(dx.toDouble(), -dy.toDouble()))).toFloat()
    }

    private companion object {
        const val LEFT_SHOULDER_ID = 11
        const val RIGHT_SHOULDER_ID = 12
        const val LEFT_EAR_ID = 7
        const val RIGHT_EAR_ID = 8
        const val SLOUCH_CONFIRMATION_MS = 5_000L
    }
}
