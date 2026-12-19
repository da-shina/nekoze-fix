package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

class SessionSnapshotTest {

    @Test
    fun validSnapshotRetainsFields() {
        val snapshot = SessionSnapshot(
            id = "s1",
            phase = SessionPhase.Calibration,
            verdict = DisplayedPosture.GOOD,
            timestamp = 1000L,
        )

        assertEquals("s1", snapshot.id)
        assertEquals(SessionPhase.Calibration, snapshot.phase)
        assertEquals(DisplayedPosture.GOOD, snapshot.verdict)
        assertEquals(1000L, snapshot.timestamp)
    }

    @Test
    fun allPhaseAndVerdictCombinationsAreAccepted() {
        assertDoesNotThrow {
            SessionSnapshot("s1", SessionPhase.Splash, DisplayedPosture.GOOD, 1000L)
            SessionSnapshot("s2", SessionPhase.Permission, DisplayedPosture.SLOUCH, 2000L)
            SessionSnapshot("s3", SessionPhase.Calibration, DisplayedPosture.NOT_DETECTED, 3000L)
            SessionSnapshot("s4", SessionPhase.Monitoring, DisplayedPosture.GOOD, 4000L)
        }
    }

    @Test
    fun timestampZeroIsAccepted() {
        assertDoesNotThrow {
            SessionSnapshot("s1", SessionPhase.Calibration, DisplayedPosture.GOOD, 0L)
        }
    }

    @Test
    fun blankIdThrows() {
        assertThrows<IllegalArgumentException> {
            SessionSnapshot("", SessionPhase.Calibration, DisplayedPosture.GOOD, 1000L)
        }
        assertThrows<IllegalArgumentException> {
            SessionSnapshot("   ", SessionPhase.Calibration, DisplayedPosture.GOOD, 1000L)
        }
    }

    @Test
    fun negativeTimestampThrows() {
        assertThrows<IllegalArgumentException> {
            SessionSnapshot("s1", SessionPhase.Calibration, DisplayedPosture.GOOD, -1L)
        }
    }
}
