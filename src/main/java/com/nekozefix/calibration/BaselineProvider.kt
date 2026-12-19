package com.nekozefix.calibration

import com.nekozefix.types.ReferenceVector
import kotlin.Result

/// C-06 消費側型（U3 から U4 へ）。U4（u3-monitoring）は BaselineProvider 経由で
/// 校正基線を取得し、監視開始時の参考姿勢として利用する。
data class CalibrationBaseline(
    val referenceVector: ReferenceVector,
    val medianAngle: Float,
    val sampleCount: Int
)

sealed interface BaselineResult {
    data object Applied : BaselineResult
    data class Rejected(val reason: String) : BaselineResult
}

/// 校正基線提供。U3（u2-calibration）が実装し、U4（u3-monitoring）が消費する。
interface BaselineProvider {

    /** 校正基線を取得する。校正未完了等は失敗の Result を返す。 */
    fun getBaseline(): Result<CalibrationBaseline>
}
