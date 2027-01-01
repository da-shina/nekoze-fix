package com.nekozefix.types

/// セッション状態のスナップショット。1 つのフェーズと 1 つの評決を参照（BR1.8）。
data class SessionSnapshot(
    val id: String,
    val phase: SessionPhase,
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
