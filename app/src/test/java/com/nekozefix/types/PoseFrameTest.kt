package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

class PoseFrameTest {

    private val keypoint = Keypoint(id = 1, x = 50.0f, y = 50.0f, confidence = 0.9f)

    @Test
    fun validFrameRetainsFields() {
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(keypoint),
            presence = DetectionPresence.DETECTED,
        )

        assertEquals(1000L, frame.timestamp)
        assertEquals(listOf(keypoint), frame.keypoints)
        assertEquals(DetectionPresence.DETECTED, frame.presence)
    }

    @Test
    fun notDetectedAllowsEmptyKeypoints() {
        val frame = PoseFrame(1000L, emptyList(), DetectionPresence.NOT_DETECTED)

        assertTrue(frame.keypoints.isEmpty())
    }

    @Test
    fun timestampZeroIsAccepted() {
        assertDoesNotThrow {
            PoseFrame(0L, listOf(keypoint), DetectionPresence.DETECTED)
        }
    }

    @Test
    fun negativeTimestampThrows() {
        assertThrows<IllegalArgumentException> {
            PoseFrame(-1L, emptyList(), DetectionPresence.NOT_DETECTED)
        }
    }

    @Test
    fun detectedWithEmptyKeypointsThrows() {
        assertThrows<IllegalArgumentException> {
            PoseFrame(1000L, emptyList(), DetectionPresence.DETECTED)
        }
    }
}
