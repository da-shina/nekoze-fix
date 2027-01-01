package com.nekozefix.calibration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * TimedConditionGate の振る舞いを固定する。
 * 意味論: 条件が初めて成立した時刻から requiredDurationMs 継続した場合に一度だけ発火し、
 * 条件が false になると開始状態へリセットする。
 */
class TimedConditionGateTest {

    @Test
    fun firesExactlyOnceWhenConditionHeldForRequiredDuration() {
        val gate = TimedConditionGate(5_000)

        var now = 0L
        while (now < 5_000) {
            assertFalse(gate.check(conditionMet = true, nowMs = now), "nowMs=$now must not fire yet")
            now += 100
        }

        assertTrue(gate.check(conditionMet = true, nowMs = 5_000))
        assertFalse(gate.check(conditionMet = true, nowMs = 5_100))
        assertFalse(gate.check(conditionMet = true, nowMs = 10_000))
    }

    @Test
    fun doesNotFireBeforeRequiredDurationFromFirstTrueCheck() {
        val gate = TimedConditionGate(5_000)

        assertFalse(gate.check(conditionMet = true, nowMs = 0))
        assertFalse(gate.check(conditionMet = true, nowMs = 4_999))
        assertTrue(gate.check(conditionMet = true, nowMs = 5_000))
    }

    @Test
    fun elapsedDurationTracksTimeSinceConditionBecameTrue() {
        val gate = TimedConditionGate(5_000)
        gate.check(conditionMet = true, nowMs = 0)

        assertEquals(2_000L, gate.elapsedDurationMs(conditionMet = true, nowMs = 2_000))
        assertEquals(0L, gate.elapsedDurationMs(conditionMet = false, nowMs = 2_000))
    }

    @Test
    fun elapsedDurationIsZeroBeforeConditionEverTrue() {
        val gate = TimedConditionGate(5_000)

        assertEquals(0L, gate.elapsedDurationMs(conditionMet = true, nowMs = 0))
        assertEquals(0L, gate.elapsedDurationMs(conditionMet = false, nowMs = 0))
    }

    @Test
    fun falseConditionResetsGate() {
        val gate = TimedConditionGate(5_000)
        gate.check(conditionMet = true, nowMs = 0)
        gate.check(conditionMet = false, nowMs = 2_500)

        assertEquals(0L, gate.elapsedDurationMs(conditionMet = true, nowMs = 2_500))

        gate.check(conditionMet = true, nowMs = 3_000)
        assertFalse(gate.check(conditionMet = true, nowMs = 7_999))
        assertTrue(gate.check(conditionMet = true, nowMs = 8_000))
    }

    @Test
    fun interruptionOfConditionRestartsDuration() {
        val gate = TimedConditionGate(1_000)
        gate.check(conditionMet = true, nowMs = 0)
        gate.check(conditionMet = true, nowMs = 500)
        gate.check(conditionMet = false, nowMs = 600)
        gate.check(conditionMet = true, nowMs = 700)

        assertFalse(gate.check(conditionMet = true, nowMs = 1_500))
        assertTrue(gate.check(conditionMet = true, nowMs = 1_700))
    }

    @Test
    fun resetAllowsRefiring() {
        val gate = TimedConditionGate(1_000)

        assertFalse(gate.check(conditionMet = true, nowMs = 0))
        assertTrue(gate.check(conditionMet = true, nowMs = 1_000))

        gate.reset()

        assertFalse(gate.check(conditionMet = true, nowMs = 1_500))
        assertFalse(gate.check(conditionMet = true, nowMs = 2_499))
        assertTrue(gate.check(conditionMet = true, nowMs = 2_500))
    }

    @Test
    fun adjustStartTimeMsExcludesPauseFromElapsed() {
        val gate = TimedConditionGate(5_000)
        gate.check(conditionMet = true, nowMs = 0)

        gate.adjustStartTimeMs(3_000)

        assertFalse(gate.check(conditionMet = true, nowMs = 6_000))
        assertTrue(gate.check(conditionMet = true, nowMs = 8_000))
    }
}
