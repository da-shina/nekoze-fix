package com.nekozefix.session

/// 校正結果を受け取るリスナー（C-04）。
/// U3（u2-calibration）が校正完了・失敗を U2 に通知する際に呼び出す。
interface CalibrationListener {
    /// 校正結果を通知する。
    fun onCalibrationResult(result: CalibrationResult)
}
