package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class DetectionPresenceTest {

    @Test
    fun exactlyDetectedAndNotDetectedExist() {
        assertEquals(
            setOf(DetectionPresence.DETECTED, DetectionPresence.NOT_DETECTED),
            DetectionPresence.entries.toSet(),
        )
    }

    @Test
    fun detectedAndNotDetectedAreDistinct() {
        assertNotEquals(DetectionPresence.DETECTED, DetectionPresence.NOT_DETECTED)
    }
}
