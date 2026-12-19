package com.nekozefix.camera

import com.nekozefix.calibration.BaselineProvider
import com.nekozefix.calibration.CalibrationBaseline
import com.nekozefix.calibration.CalibrationView
import com.nekozefix.calibration.TimedConditionGate
import com.nekozefix.domain.PostureAnalyzer
import com.nekozefix.monitoring.MonitorView
import com.nekozefix.services.DimPowerPolicy
import com.nekozefix.session.CalibrationResult
import com.nekozefix.session.PostureEvent
import com.nekozefix.types.DetectionPresence
import com.nekozefix.types.DisplayedPosture
import com.nekozefix.types.Keypoint
import com.nekozefix.types.PoseFrame
import com.nekozefix.types.ReferenceVector
import com.nekozefix.types.SkeletonGuide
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
    /** 校正完了時に基準を保存先へ渡す（未配線だと監視側が基準なしで常に早期復帰する）。 */
    private val onBaselineCalibrated: (CalibrationBaseline) -> Unit = {},
) {

    private val slouchGate = TimedConditionGate(SLOUCH_CONFIRMATION_MS)

    /** 低信頼度キーポイントは欠測扱いとする閾値（iOS minimumKeypointConfidence 0.3 に合わせる）。 */
    private val KEYPOINT_CONFIDENCE_THRESHOLD = 0.3f

    fun onPoseFrame(frame: PoseFrame) {
        // FrameThrottle による推論間引き
        if (!frameThrottle.shouldInfer(frame.timestamp)) return

        if (calibrationView.isCalibrating) {
            // 角度が算出できなくても（肩・耳欠測など）画面フィードバックは必ず送る。
            publishCalibrationFeedback(frame)
            val angle = nearSideEarShoulderAngleDegrees(frame)
            if (angle != null) {
                val result = calibrationView.onSample(angle, frame.timestamp)
                // 校正完了時に基線を保存先へ渡す（監視側の基準ベクトルの元になる）。
                if (result is CalibrationResult.Completed) {
                    publishBaselineOnComplete(
                        calibrationView.medianAngle() ?: 0.0f,
                        calibrationView.progress?.samples ?: 0,
                    )
                }
            }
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
     * 校正中フレームから骨格ガイドと欠測状態を構築し、CalibrationView へフィードバックする。
     * 表示専用で判定ロジックを持たない（Domain 層の PostureAnalyzer への参照を持たない）。
     */
    private fun publishCalibrationFeedback(frame: PoseFrame) {
        val leftShoulder = trustedKeypoint(frame, LEFT_SHOULDER_ID)
        val rightShoulder = trustedKeypoint(frame, RIGHT_SHOULDER_ID)
        val leftEar = trustedKeypoint(frame, LEFT_EAR_ID)
        val rightEar = trustedKeypoint(frame, RIGHT_EAR_ID)

        val personDetected = frame.presence == DetectionPresence.DETECTED && frame.keypoints.isNotEmpty()

        // 肩欠測：どちらの肩も信頼できない場合
        val shoulderMissing = personDetected && leftShoulder == null && rightShoulder == null
        // 耳欠測：どちらの耳も信頼できない場合（人物は検出されている前提）
        val earMissing = personDetected && leftEar == null && rightEar == null

        // 近側選択（leftShoulder が存在し右肩より左(画像上)に無ければ左側、それ以外は右側）
        val nearSide = if (
            leftShoulder != null && (rightShoulder == null || leftShoulder.x <= rightShoulder.x)
        ) {
            leftShoulder to leftEar
        } else if (rightShoulder != null) {
            rightShoulder to rightEar
        } else {
            null
        }

        val nearShoulder = nearSide?.first
        val nearEar = nearSide?.second

        val angleDegrees = if (nearShoulder != null && nearEar != null) {
            val dx = nearEar.x - nearShoulder.x
            val dy = nearEar.y - nearShoulder.y
            abs(Math.toDegrees(Math.atan2(dx.toDouble(), -dy.toDouble()))).toFloat()
        } else {
            0.0f
        }

        val distance = if (nearShoulder != null && nearEar != null) {
            abs(nearShoulder.x - nearEar.x)
        } else {
            0.0f
        }

        fun kpArray(kp: Keypoint?): FloatArray? = kp?.let { floatArrayOf(it.x, it.y) }

        val referenceLine = if (leftShoulder != null && rightShoulder != null) {
            floatArrayOf(leftShoulder.x, leftShoulder.y, rightShoulder.x, rightShoulder.y)
        } else {
            null
        }

        val nearSideLine = if (nearShoulder != null && nearEar != null) {
            floatArrayOf(
                nearShoulder.x, nearShoulder.y,
                nearEar.x, nearEar.y,
            )
        } else {
            null
        }

        // 画像座標系の天方向（y上向き）を基準ベクトルとする（原典 referenceVector に相当）
        val referenceUp = floatArrayOf(0f, -1f)

        val guide = SkeletonGuide(
            leftEar = kpArray(leftEar),
            rightEar = kpArray(rightEar),
            leftShoulder = kpArray(leftShoulder),
            rightShoulder = kpArray(rightShoulder),
            referenceLine = referenceLine,
            nearSideLine = nearSideLine,
            referenceUp = referenceUp,
            slouchAngleDegrees = angleDegrees,
            earShoulderDistance = distance,
        )

        calibrationView.updateSkeleton(guide, personDetected, shoulderMissing, earMissing)
    }

    /** 信頼度閾値以上のキーポイントのみ返す。 */
    private fun trustedKeypoint(frame: PoseFrame, id: Int): Keypoint? =
        frame.keypoints.firstOrNull { it.id == id && it.confidence >= KEYPOINT_CONFIDENCE_THRESHOLD }

    /** 校正完了時に基線を保存先へ渡す。監視中の基準ベクトル・基準距離の元になる。 */
    private fun publishBaselineOnComplete(medianAngle: Float, sampleCount: Int) {
        // 近側肩-耳ベクトルを基準線として保持（最後の有効フレームから再構築は router が保持しないため、
        // ここでは medianAngle とサンプル数のみを基線とし、referenceVector は画像垂直をフォールバックとする）
        val baseline = CalibrationBaseline(
            referenceVector = ReferenceVector(
                id = "calibration-${System.currentTimeMillis()}",
                gravity = floatArrayOf(0f, 0f, -1f),
                shoulderLine = floatArrayOf(0f, 0f, 0f),
                imageVertical = floatArrayOf(0f, -1f, 0f),
            ),
            medianAngle = medianAngle,
            sampleCount = sampleCount,
        )
        onBaselineCalibrated(baseline)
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
