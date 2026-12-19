package com.nekozefix.types

/// セッションフェーズ。密閉クラスとして 4 つのオブジェクト（シングルトン）を定義し、
/// 常に 1 つのみが有効（BR1.7）。フェーズ遷移は Session 層の setPhase 経由で行う（BR1.6）。
sealed class SessionPhase {
    object Splash : SessionPhase()
    object Permission : SessionPhase()
    object Calibration : SessionPhase()
    object Monitoring : SessionPhase()
}
