package com.nekozefix.types

/// 校正進捗。経過秒数とサンプル数を保持する。
/// BR1.5: elapsedSeconds は 5.0 を超えてはならない。
data class CalibrationProgress(
    val elapsedSeconds: Float,
    val samples: Int
) {
    init {
        require(elapsedSeconds in 0.0f..5.0f) {
            "elapsedSeconds must be within [0.0, 5.0], got $elapsedSeconds"
        }
        require(samples >= 0) { "samples must be non-negative, got $samples" }
    }
}
