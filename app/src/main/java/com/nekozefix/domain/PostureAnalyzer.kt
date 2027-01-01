package com.nekozefix.domain

import com.nekozefix.types.DisplayedPosture
import com.nekozefix.types.DetectionPresence
import com.nekozefix.types.Keypoint
import com.nekozefix.types.PoseFrame
import com.nekozefix.types.PostureVerdict
import com.nekozefix.types.ReferenceVector

/// 純粋なドメイン姿勢判定 (ADR-004：Services を参照せず、重力/基準ベクトルは値渡し)。
/// 近傍側選択 → 肩-耳角度 → 前方突出距離 → 評価 の順に判定する。
class PostureAnalyzer {

    /** 肩-耳角度の閾値（度）。CONTEXT.md のデフォルト値 5.0 度。1.0〜20.0 度の範囲。 */
    private val shoulderEarAngleThresholdDegrees = 5.0

    /** 前方突出距離の閾値（正規化座標単位）。これ以上を「猫背」と判定する。 */
    private val forwardProtrusionThreshold = 15.0f

    /** ポーズのキーポイントID（ML Kit / ポーズ検出との対応）。 */
    private val LEFT_SHOULDER_ID = 11
    private val RIGHT_SHOULDER_ID = 12
    private val LEFT_EAR_ID = 7
    private val RIGHT_EAR_ID = 8

    /** ポーズフレームと基準ベクトルから姿勢評決を算出する。 */
    fun analyze(frame: PoseFrame, reference: ReferenceVector): PostureVerdict {
        val id = "verdict-${frame.timestamp}"
        val timestamp = frame.timestamp

        when (frame.presence) {
            DetectionPresence.NOT_DETECTED -> {
                return PostureVerdict(id, DisplayedPosture.NOT_DETECTED, timestamp)
            }
            DetectionPresence.DETECTED -> {
                if (frame.keypoints.isEmpty()) {
                    return PostureVerdict(id, DisplayedPosture.NOT_DETECTED, timestamp)
                }
                val nearSide = selectNearSide(frame.keypoints)
                val angle = shoulderEarAngle(nearSide.shoulder, nearSide.ear)
                val distance = forwardProtrusionDistance(nearSide.shoulder, nearSide.ear)
                val verdict = judge(angle, distance)
                return PostureVerdict(id, verdict, timestamp)
            }
        }
    }

    /** 検出キーポイントから近傍側（左/右）を選択する。 */
    private fun selectNearSide(keypoints: List<Keypoint>): NearSide {
        val shoulder = { id: Int -> keypoints.firstOrNull { it.id == id } }
        val ear = { id: Int -> keypoints.firstOrNull { it.id == id } }

        val leftShoulder = shoulder(LEFT_SHOULDER_ID)
        val rightShoulder = shoulder(RIGHT_SHOULDER_ID)
        val leftEar = ear(LEFT_EAR_ID)
        val rightEar = ear(RIGHT_EAR_ID)

        // 画像左寄り（x が小さい）肩を近傍側とする。キーが見つからない場合はフォールバック。
        return if (leftShoulder != null && (rightShoulder == null || leftShoulder.x <= rightShoulder.x)) {
            NearSide(leftShoulder, leftEar)
        } else if (rightShoulder != null) {
            NearSide(rightShoulder, rightEar)
        } else {
            NearSide(leftShoulder, leftEar)
        }
    }

    /** 肩から耳へのベクトルと垂直基準のなす角（度）を返す。 */
    private fun shoulderEarAngle(shoulder: Keypoint?, ear: Keypoint?): Float {
        if (shoulder == null || ear == null) return 0.0f
        val dx = ear.x - shoulder.x
        val dy = ear.y - shoulder.y
        return Math.abs(Math.toDegrees(Math.atan2(dx.toDouble(), -dy.toDouble()))).toFloat()
    }

    /** 耳が肩から前方へ突出する距離を返す（正規化座標単位）。 */
    private fun forwardProtrusionDistance(shoulder: Keypoint?, ear: Keypoint?): Float {
        if (shoulder == null || ear == null) return 0.0f
        return Math.abs(ear.x - shoulder.x)
    }

    /** 角度と距離から評決を判定する。 */
    private fun judge(angle: Float, distance: Float): DisplayedPosture {
        return if (angle > shoulderEarAngleThresholdDegrees || distance > forwardProtrusionThreshold) {
            DisplayedPosture.SLOUCH
        } else {
            DisplayedPosture.GOOD
        }
    }

    /** 近傍側の肩・耳キーポイント。 */
    private data class NearSide(
        val shoulder: Keypoint?,
        val ear: Keypoint?
    )
}
