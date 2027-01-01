package com.nekozefix.calibration

/// 汎用タイムド条件ゲート。
/// 条件が true かつ継続して requiredDurationMs を満たすと一度だけ true を返し、
/// 条件が false になるとリセットする（elapsedDuration → 0, fired → false）。
/// パフォーマンス設計: モノトニック時刻を使用しタイミング誤差 ≤100ms (NFR2.3)。
class TimedConditionGate(private val requiredDurationMs: Long) {

    /** ゲート開始時刻（-1 は未開始）。 */
    private var startTimeMs: Long = -1

    /** 発火済みフラグ（exactly-once）。 */
    private var fired: Boolean = false

    /**
     * 現在の条件状態とモノトニック時刻を受け取り、発火判定を返す。
     *
     * @param conditionMet 条件が成立しているか
     * @param nowMs モノトニック時刻（ミリ秒、通常は SystemClock.elapsedRealtime 相当）
     * @return requiredDurationMs の継続成立を満たし、かつ未発火なら true（以降は false）
     */
    fun check(conditionMet: Boolean, nowMs: Long): Boolean {
        if (!conditionMet) {
            startTimeMs = -1
            fired = false
            return false
        }
        if (startTimeMs < 0) {
            startTimeMs = nowMs
        }
        if (!fired && nowMs - startTimeMs >= requiredDurationMs) {
            fired = true
            return true
        }
        return false
    }

    /** 継続経過時間（ミリ秒）。条件未成立または未開始なら 0。 */
    fun elapsedDurationMs(conditionMet: Boolean, nowMs: Long): Long {
        if (!conditionMet || startTimeMs < 0) return 0
        return nowMs - startTimeMs
    }

    /** 一時停止期間分だけ開始時刻を進め、継続経過時間から一時停止ブランクを除外する（BR3.2）。 */
    fun adjustStartTimeMs(deltaMs: Long) {
        startTimeMs += deltaMs
    }

    /** ゲートを初期状態にリセットする。 */
    fun reset() {
        startTimeMs = -1
        fired = false
    }
}
