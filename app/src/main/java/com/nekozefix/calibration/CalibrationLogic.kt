package com.nekozefix.calibration

import com.nekozefix.session.CalibrationFailure
import com.nekozefix.session.CalibrationResult

/// 純粋ドメイン姿勢蓄積ロジック（ADR-004 ドメイン純潔）。
/// Services への参照を持たず、gravity / reference-vector は値渡しで受け取る。
/// median ±5° 安定性チェック、1.0s ドロップアウト耐性、5.0s 安定累積完了で
/// CalibrationResult.Completed を通知する (BR3.2, BR3.5)。
class CalibrationLogic(
    /** 安定とみなす最大角度偏差（度）。デフォルト 5.0°。 */
    private val stabilityThresholdDegrees: Float = 5.0f,
    /** サンプルギャップの許容上限（ミリ秒）。デフォルト 1.0s。 */
    private val dropoutToleranceMs: Long = 1_000L,
    /** 安定累積の要求時間（ミリ秒）。デフォルト 5.0s。 */
    private val requiredDurationMs: Long = 5_000L,
) {

    private val gate = TimedConditionGate(requiredDurationMs)
    private val buffer = AngleBuffer(30)

    /** 最初のサンプル受理時刻（-1 は未受理）。 */
    private var startTimeMs: Long = -1
    /** 前回サンプル受理時刻（ドロップアウト判定用、-1 は未受理）。 */
    private var lastSampleTimeMs: Long = -1
    /** 直前の安定サンプル角度（安定性比較用、null は未設定）。 */
    private var previousStableAngle: Float? = null

    /**
     * 姿勢角度サンプルを1件受理し、校正結果を返す。
     *
     * @param angleDegrees 姿勢角度（度）
     * @param nowMs モノトニック時刻（ミリ秒）
     * @return 完了/失敗なら CalibrationResult、進行中なら null
     */
    fun addSample(angleDegrees: Float, nowMs: Long): CalibrationResult? {
        require(nowMs >= 0) { "nowMs must be non-negative, got $nowMs" }
        if (startTimeMs < 0) {
            startTimeMs = nowMs
        }

        // タイムアウト判定：5.0s 経過し未完了なら Failed(Timeout)（契約 C-04 / NFR1.9）
        if (hasTimedOut(nowMs)) {
            reset()
            return CalibrationResult.Failed(CalibrationFailure.Timeout)
        }

        // ドロップアウト判定：前回サンプルからのギャップが耐性を超えればリセット
        if (lastSampleTimeMs >= 0 && nowMs - lastSampleTimeMs > dropoutToleranceMs) {
            reset()
            return CalibrationResult.Failed(CalibrationFailure.Dropout)
        }
        lastSampleTimeMs = nowMs

        // 安定性チェック：前回安定角度との差が閾値以内か
        val isStable = previousStableAngle == null ||
            kotlin.math.abs(angleDegrees - previousStableAngle!!) <= stabilityThresholdDegrees
        if (!isStable) {
            reset()
            return CalibrationResult.Failed(CalibrationFailure.Unstable)
        }

        // 安定サンプルとして蓄積
        buffer.add(angleDegrees)
        previousStableAngle = angleDegrees

        // 5.0s 安定累積ゲート
        if (gate.check(conditionMet = true, nowMs = nowMs)) {
            return CalibrationResult.Completed
        }

        return null
    }

    /** 開始から requiredDurationMs を超過し未完了なら true（5.0s ちょうどはゲートで Completed）。 */
    fun hasTimedOut(nowMs: Long): Boolean = startTimeMs >= 0 && nowMs - startTimeMs > requiredDurationMs

    /** 一時停止からの再開時：サンプル追跡時刻を nowMs で初期化し、一時停止ブランクをドロップアウト判定に含めない。 */
    fun resumeSampleTracking(nowMs: Long) {
        lastSampleTimeMs = nowMs
    }

    /** 一時停止期間分だけ開始時刻を進め、5.0s タイムアウト判定から一時停止ブランクを除外する（BR3.2/BR3.4）。 */
    fun adjustStartTimeMs(deltaMs: Long) {
        startTimeMs += deltaMs
        gate.adjustStartTimeMs(deltaMs)
    }

    /** 現在の蓄積状態をリセットする。 */
    fun reset() {
        buffer.clear()
        previousStableAngle = null
        startTimeMs = -1
        lastSampleTimeMs = -1
        gate.reset()
    }

    /** 直近Nサンプルの中央値角度を返す（サンプルなしなら null）。 */
    fun medianAngle(): Float? = buffer.median()

    /** 蓄積済み安定サンプル数。 */
    fun sampleCount(): Int = buffer.size()
}

/// 固定長バッファ。角度サンプルを保持し中央値を算出する（NFR2.4: 固定長バッファ再利用）。
private class AngleBuffer(private val capacity: Int) {
    private val samples = ArrayList<Float>()

    fun add(value: Float) {
        if (samples.size >= capacity) samples.removeAt(0)
        samples.add(value)
    }

    fun size(): Int = samples.size

    fun clear() {
        samples.clear()
    }

    fun median(): Float? {
        if (samples.isEmpty()) return null
        return samples.sorted()[samples.size / 2]
    }
}
