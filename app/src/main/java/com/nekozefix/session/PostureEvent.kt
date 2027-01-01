package com.nekozefix.session

import com.nekozefix.types.PostureVerdict

/// 姿勢イベント（C-05）。
/// VerdictReceived / SlouchDetected / SlouchCleared の 3 バリアント。
sealed interface PostureEvent {

    /// 姿勢評決を受信。
    data class VerdictReceived(val verdict: PostureVerdict, val timestamp: Long) : PostureEvent

    /// スラッチ検出（5.0s 継続）。
    data object SlouchDetected : PostureEvent

    /// スラッチ解消（姿勢改善）。
    data object SlouchCleared : PostureEvent
}
