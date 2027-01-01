package com.nekozefix.types

/// 正規化座標系のキーポイント値オブジェクト。
/// BR1.1: x, y は [0, 100] の範囲。
/// BR1.2: confidence は [0.0, 1.0] の範囲。
data class Keypoint(
    val id: Int,
    val x: Float,
    val y: Float,
    val confidence: Float
) {
    init {
        require(x in 0f..100f) { "x must be within [0, 100], got $x" }
        require(y in 0f..100f) { "y must be within [0, 100], got $y" }
        require(confidence in 0.0f..1.0f) {
            "confidence must be within [0.0, 1.0], got $confidence"
        }
    }
}
