package com.nekozefix.calibration

import com.nekozefix.session.CalibrationFailure
import com.nekozefix.session.CalibrationResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * CalibrationLogic の振る舞いを固定する。
 * 前提: 要求時間 5.0s、安定閾値 ±5°、ドロップアウト耐性 1.0s(既定値)。
 */
class CalibrationLogicTest {

    private fun newLogic() = CalibrationLogic(requiredDurationMs = 5_000)

    /** 100ms 刻みで安定サンプルを供給し、完了した時刻を返す。 */
    private fun feedStableSamples(logic: CalibrationLogic, fromMs: Long, toMs: Long): CalibrationResult? {
        var result: CalibrationResult? = null
        var now = fromMs
        while (now <= toMs && result == null) {
            result = logic.addSample(45.0f, now)
            now += 100
        }
        return result
    }

    @Test
    fun completesAfter5SecondsOfStableSamples() {
        val logic = newLogic()

        val result = feedStableSamples(logic, fromMs = 0, toMs = 5_000)

        assertNotNull(result)
        assertEquals(CalibrationResult.Completed, result)
        // 蓄積バッファは直近30サンプルの固定長リングバッファ。
        assertEquals(30, logic.sampleCount())
    }

    @Test
    fun doesNotCompleteBefore5Seconds() {
        val logic = newLogic()

        var now = 0L
        while (now < 5_000) {
            assertNull(logic.addSample(45.0f, now), "nowMs=$now must not complete yet")
            now += 500
        }

        assertEquals(CalibrationResult.Completed, logic.addSample(45.0f, 5_000))
    }

    @Test
    fun sampleExactlyAtStabilityThresholdIsAccepted() {
        val logic = newLogic()

        logic.addSample(45.0f, 0)
        val result = logic.addSample(50.0f, 100)

        assertNull(result)
        assertEquals(2, logic.sampleCount())
    }

    @Test
    fun unstableSampleBeyondThresholdFailsAndResets() {
        val logic = newLogic()
        logic.addSample(45.0f, 0)

        val result = logic.addSample(100.0f, 100)

        assertEquals(CalibrationResult.Failed(CalibrationFailure.Unstable), result)
        assertEquals(0, logic.sampleCount())
        assertNull(logic.medianAngle())
    }

    @Test
    fun accumulationRestartsAfterFailure() {
        val logic = newLogic()
        logic.addSample(45.0f, 0)
        logic.addSample(100.0f, 100)

        val result = logic.addSample(30.0f, 200)

        assertNull(result)
        assertEquals(1, logic.sampleCount())
        assertEquals(30.0f, logic.medianAngle())
    }

    @Test
    fun gapBeyondDropoutToleranceFailsWithDropout() {
        val logic = newLogic()
        logic.addSample(45.0f, 0)

        val result = logic.addSample(45.0f, 1_500)

        assertEquals(CalibrationResult.Failed(CalibrationFailure.Dropout), result)
        assertEquals(0, logic.sampleCount())
    }

    @Test
    fun gapExactlyAtDropoutToleranceIsAccepted() {
        val logic = newLogic()
        logic.addSample(45.0f, 0)

        val result = logic.addSample(45.0f, 1_000)

        assertNull(result)
        assertEquals(2, logic.sampleCount())
    }

    @Test
    fun elapsedBeyondRequiredDurationWithoutCompletionFailsWithTimeout() {
        // ドロップアウト耐性を大きくし、タイムアウト(5.0s超過)が先に判定される条件にする。
        val logic = CalibrationLogic(requiredDurationMs = 5_000, dropoutToleranceMs = 100_000)
        logic.addSample(45.0f, 0)

        val result = logic.addSample(45.0f, 5_001)

        assertEquals(CalibrationResult.Failed(CalibrationFailure.Timeout), result)
    }

    @Test
    fun negativeNowMsThrows() {
        val logic = CalibrationLogic()

        assertThrows<IllegalArgumentException> { logic.addSample(45.0f, -1) }
    }

    @Test
    fun resetClearsAccumulatedState() {
        val logic = newLogic()
        logic.addSample(45.0f, 0)
        logic.addSample(46.0f, 100)

        logic.reset()

        assertEquals(0, logic.sampleCount())
        assertNull(logic.medianAngle())
        assertNull(logic.addSample(45.0f, 200))
        assertEquals(1, logic.sampleCount())
    }

    @Test
    fun medianAngleReturnsMedianOfAccumulatedSamples() {
        val logic = CalibrationLogic()
        logic.addSample(30.0f, 0)
        logic.addSample(10.0f, 100)
        logic.addSample(20.0f, 200)

        assertEquals(20.0f, logic.medianAngle())
    }

    @Test
    fun resumeSampleTrackingIgnoresPauseFromDropoutCheck() {
        val logic = newLogic()
        logic.addSample(45.0f, 0)
        logic.addSample(45.0f, 500)

        // 3.5s の一時停止を挟んでも、再開後にドロップアウトで失敗しない。
        logic.resumeSampleTracking(4_000)
        assertNull(logic.addSample(45.0f, 4_500))

        assertEquals(CalibrationResult.Completed, logic.addSample(45.0f, 5_000))
    }

    @Test
    fun adjustStartTimeMsExcludesPauseFromTimeoutAndGate() {
        val logic = CalibrationLogic(requiredDurationMs = 5_000, dropoutToleranceMs = 100_000)
        logic.addSample(45.0f, 0)

        // 開始時刻を3s進める(ポーズ休止分の除外)。絶対時刻6sでも経過は3s扱いになる。
        logic.adjustStartTimeMs(3_000)
        val result = logic.addSample(45.0f, 6_000)

        assertNull(result)
        assertEquals(2, logic.sampleCount())
        assertEquals(45.0f, logic.medianAngle())
    }
}
