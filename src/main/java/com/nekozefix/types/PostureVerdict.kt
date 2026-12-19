package com.nekozefix.types

/// 姿勢判定結果。id と DisplayedPosture 評決、エポックミリ秒のタイムスタンプを持つ。
/// BR1.8: 1 つの評決と 1 つのタイムスタンプを参照。
data class PostureVerdict(
    val id: String,
    val verdict: DisplayedPosture,
    val timestamp: Long
) {
    init {
        require(id.isNotBlank()) { "id must not be blank" }
        require(timestamp >= 0) {
            "timestamp must be non-negative (millis since epoch), got $timestamp"
        }
    }
}
