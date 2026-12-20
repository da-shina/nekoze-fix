package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

class PostureVerdictTest {

    @Test
    fun validVerdictRetainsFields() {
        val verdict = PostureVerdict(id = "v1", verdict = DisplayedPosture.GOOD, timestamp = 1000L)

        assertEquals("v1", verdict.id)
        assertEquals(DisplayedPosture.GOOD, verdict.verdict)
        assertEquals(1000L, verdict.timestamp)
    }

    @Test
    fun allVerdictValuesAreAccepted() {
        assertDoesNotThrow {
            PostureVerdict("v1", DisplayedPosture.GOOD, 1000L)
            PostureVerdict("v2", DisplayedPosture.SLOUCH, 2000L)
            PostureVerdict("v3", DisplayedPosture.NOT_DETECTED, 3000L)
        }
    }

    @Test
    fun timestampZeroIsAccepted() {
        assertDoesNotThrow { PostureVerdict("v1", DisplayedPosture.GOOD, 0L) }
    }

    @Test
    fun blankIdThrows() {
        assertThrows<IllegalArgumentException> {
            PostureVerdict("", DisplayedPosture.GOOD, 1000L)
        }
        assertThrows<IllegalArgumentException> {
            PostureVerdict("   ", DisplayedPosture.GOOD, 1000L)
        }
    }

    @Test
    fun negativeTimestampThrows() {
        assertThrows<IllegalArgumentException> {
            PostureVerdict("v1", DisplayedPosture.GOOD, -1L)
        }
    }
}
