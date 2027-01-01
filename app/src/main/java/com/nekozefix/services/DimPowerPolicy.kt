package com.nekozefix.services

/// 省電力段階の遷移ポリシー。
/// 画面暗転操作と人物の在不在で決まる監視の節電状態。
/// 通常・暗転・長時間不在の3値のみをとる（既定の不在しきい値: 60秒）。
enum class PowerStage {
    NORMAL, DIMMED, DIMMED_ABSENT
}

class DimPowerPolicy {

    /** 不在しきい値（秒）。人物なしが継続してこの値を超えると長時間不在とみなす。 */
    val absenceThresholdSeconds: Long = 60L

    /** 現在の省電力段階。 */
    var stage: PowerStage = PowerStage.NORMAL
        private set

    /** 人物が検出されているか。 */
    var isPersonDetected: Boolean = true
        private set

    /** 暗転モード中か。 */
    var isDimmed: Boolean = false
        private set

    /**
     * 人物検出状態と暗転状態を更新し、省電力段階を再計算する。
     *
     * @param personDetected 現在フレームに人物が検出されているか
     * @param nowMs モノトニック時刻（ミリ秒）
     * @param lastPersonDetectedAt 最後に人物が検出された時刻（ミリ秒、-1 は未検出）
     * @return 遷移後の省電力段階
     */
    fun tick(personDetected: Boolean, nowMs: Long, lastPersonDetectedAt: Long): PowerStage {
        isPersonDetected = personDetected
        if (personDetected) {
            isDimmed = false
            stage = PowerStage.NORMAL
        } else {
            val absentMs = nowMs - lastPersonDetectedAt
            if (absentMs >= absenceThresholdSeconds * 1000L) {
                stage = PowerStage.DIMMED_ABSENT
            } else {
                stage = PowerStage.DIMMED
            }
        }
        return stage
    }

    /** 暗転モードに移行する。 */
    fun enterDimMode() {
        isDimmed = true
        stage = PowerStage.DIMMED
    }

    /** 暗転モードを解除する。 */
    fun exitDimMode() {
        isDimmed = false
        if (isPersonDetected) {
            stage = PowerStage.NORMAL
        }
    }

    /** 現在の省電力段階を返す。 */
    fun currentStage(): PowerStage = stage
}
