package com.nekozefix.types

/// カメラ権限のライフサイクル状態。
/// 有効な遷移: NOT_DETERMINED → GRANTED / DENIED、GRANTED → DENIED、DENIED → GRANTED / NOT_DETERMINED
enum class CameraAuthorization {
    GRANTED, DENIED, NOT_DETERMINED;

    fun canTransitionTo(target: CameraAuthorization): Boolean {
        return when (this) {
            NOT_DETERMINED -> target == GRANTED || target == DENIED || target == NOT_DETERMINED
            GRANTED -> target == DENIED || target == NOT_DETERMINED || target == GRANTED
            DENIED -> target == GRANTED || target == NOT_DETERMINED
        }
    }
}
