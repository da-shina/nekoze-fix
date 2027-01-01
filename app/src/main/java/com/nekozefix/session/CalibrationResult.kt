package com.nekozefix.session

/// 校正結果の密閉インターフェイス。
/// Completed（完了）または Failed（失敗）のいずれか（C-04）。
sealed interface CalibrationResult {
    /// 校正が正常に完了した。
    data object Completed : CalibrationResult

    /// 校正が失敗した。失敗理由を保持する。
    data class Failed(val reason: CalibrationFailure) : CalibrationResult
}

/// 校正失敗の理由。密閉クラスとして 4 つのバリアントを定義（C-04）。
sealed class CalibrationFailure(val message: String) {
    /// 5.0s の校正ゲートがタイムアウトした。
    object Timeout : CalibrationFailure("Calibration timed out after 5.0s")

    /// 姿勢サンプルが中央値 ±5° 以内に安定しなかった。
    object Unstable : CalibrationFailure("Posture samples did not stabilize within median ±5°")

    /// ドロップアウト耐性（1.0s）を超えた。
    object Dropout : CalibrationFailure("Dropout tolerance (1.0s) exceeded")

    /// ユーザーによるキャンセル。
    object Cancelled : CalibrationFailure("Calibration cancelled by user")
}
