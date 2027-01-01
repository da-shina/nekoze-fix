package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class SessionPhaseTest {

    @Test
    fun exactlyFourPhasesExist() {
        assertEquals(4, SessionPhase::class.sealedSubclasses.size)
    }

    @Test
    fun phaseNamesAreSplashPermissionCalibrationAndMonitoring() {
        assertEquals(
            setOf("Splash", "Permission", "Calibration", "Monitoring"),
            SessionPhase::class.sealedSubclasses.map { it.simpleName }.toSet(),
        )
    }

    @Test
    fun phasesAreDistinctObjects() {
        val phases = listOf(
            SessionPhase.Splash,
            SessionPhase.Permission,
            SessionPhase.Calibration,
            SessionPhase.Monitoring,
        )

        assertEquals(4, phases.toSet().size)
        assertNotEquals(SessionPhase.Splash, SessionPhase.Monitoring)
    }
}
