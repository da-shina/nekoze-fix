package com.nekozefix.services

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DimPowerPolicyTest {

    @Test
    fun personDetectedKeepsNormalStage() {
        val policy = DimPowerPolicy()

        val stage = policy.tick(personDetected = true, nowMs = 0, lastPersonDetectedAt = 0)

        assertEquals(PowerStage.NORMAL, stage)
        assertFalse(policy.isDimmed)
    }

    @Test
    fun absenceBelowThresholdKeepsDimmedNotAbsent() {
        val policy = DimPowerPolicy()

        // 60秒未満の不在: DIMMED だが DIMMED_ABSENT にならない
        val stage = policy.tick(personDetected = false, nowMs = 30_000, lastPersonDetectedAt = 0)

        assertEquals(PowerStage.DIMMED, stage)
    }

    @Test
    fun absenceAtOrBeyondThresholdTransitionsToDimmedAbsent() {
        val policy = DimPowerPolicy()

        // 60秒ちょうど: 長時間不在
        val stage = policy.tick(personDetected = false, nowMs = 60_000, lastPersonDetectedAt = 0)

        assertEquals(PowerStage.DIMMED_ABSENT, stage)

        // 60秒超過も同様
        val stage2 = policy.tick(personDetected = false, nowMs = 61_000, lastPersonDetectedAt = 0)
        assertEquals(PowerStage.DIMMED_ABSENT, stage2)
    }

    @Test
    fun personReturningFromAbsenceRestoresNormal() {
        val policy = DimPowerPolicy()
        policy.tick(personDetected = false, nowMs = 70_000, lastPersonDetectedAt = 0)

        assertEquals(PowerStage.DIMMED_ABSENT, policy.currentStage())

        val stage = policy.tick(personDetected = true, nowMs = 70_000, lastPersonDetectedAt = 70_000)

        assertEquals(PowerStage.NORMAL, stage)
        assertFalse(policy.isDimmed)
    }

    @Test
    fun enterExitDimModeControlsDimmedFlag() {
        val policy = DimPowerPolicy()

        policy.enterDimMode()
        assertTrue(policy.isDimmed)
        assertEquals(PowerStage.DIMMED, policy.currentStage())

        policy.exitDimMode()
        assertFalse(policy.isDimmed)
        assertEquals(PowerStage.NORMAL, policy.currentStage())
    }
}
