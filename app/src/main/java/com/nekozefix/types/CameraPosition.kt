package com.nekozefix.types

/// カメラの前後方向。UI → Services → Domain → Types の一方向依存を守る値オブジェクト。
enum class CameraPosition(val value: String) {
    FRONT("front"), BACK("back")
}
