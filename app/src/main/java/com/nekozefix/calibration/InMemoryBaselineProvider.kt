package com.nekozefix.calibration

/**
 * 校正で得た基線をメモリ上に保持する [BaselineProvider] の実装。
 * 基線が未設定(校正未完了)の間は失敗の [Result] を返し、消費側は基線なしで継続する。
 */
class InMemoryBaselineProvider : BaselineProvider {

    var baseline: CalibrationBaseline? = null

    override fun getBaseline(): Result<CalibrationBaseline> =
        baseline?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("Calibration baseline is not available yet"))
}
