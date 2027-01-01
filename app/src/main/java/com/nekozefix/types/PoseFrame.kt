package com.nekozefix.types

/// タイムスタンプとキーポイントリスト、検出状態を持つポーズフレーム。
/// BR1.3: timestamp はエポックミリ秒（単調増加は呼び出し側で保証）。
/// BR1.4: presence == DETECTED なら keypoints は空であってはならない。
/// BR1.12: timestamp は null 非許容、エポックミリ秒。
data class PoseFrame(
    val timestamp: Long,
    val keypoints: List<Keypoint>,
    val presence: DetectionPresence,
    /** プレビュー画像のアスペクト比（AspectFit 補正用）。 */
    val imageAspectRatio: Float = 4.0f / 3.0f
) {
    init {
        require(timestamp >= 0) {
            "timestamp must be non-negative (millis since epoch), got $timestamp"
        }
        if (presence == DetectionPresence.DETECTED) {
            require(keypoints.isNotEmpty()) {
                "keypoints must be non-empty when presence is DETECTED"
            }
        }
    }
}
