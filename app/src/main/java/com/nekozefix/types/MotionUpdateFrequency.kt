package com.nekozefix.types

/// 重力取得頻度の候補（30Hz / 15Hz / 10Hz）。
/// BR1.11: 許可値はこの3値に閉じる。
enum class MotionUpdateFrequency(val hz: Int) {
    HZ_30(30), HZ_15(15), HZ_10(10)
}
