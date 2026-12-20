package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class KeypointTest {

    @Test
    fun validKeypointRetainsFields() {
        val keypoint = Keypoint(id = 1, x = 50.0f, y = 25.0f, confidence = 0.9f)

        assertEquals(1, keypoint.id)
        assertEquals(50.0f, keypoint.x)
        assertEquals(25.0f, keypoint.y)
        assertEquals(0.9f, keypoint.confidence)
    }

    @Test
    fun boundaryCoordinatesAndConfidenceAreAccepted() {
        // x/y の両端(0と100)と confidence の両端(0と1)は範囲内。
        Keypoint(id = 1, x = 0.0f, y = 0.0f, confidence = 0.0f)
        Keypoint(id = 2, x = 100.0f, y = 100.0f, confidence = 1.0f)
    }

    @Test
    fun xBelowZeroThrows() {
        assertThrows<IllegalArgumentException> {
            Keypoint(id = 1, x = -1.0f, y = 50.0f, confidence = 0.5f)
        }
    }

    @Test
    fun xAbove100Throws() {
        assertThrows<IllegalArgumentException> {
            Keypoint(id = 1, x = 101.0f, y = 50.0f, confidence = 0.5f)
        }
    }

    @Test
    fun yBelowZeroThrows() {
        assertThrows<IllegalArgumentException> {
            Keypoint(id = 1, x = 50.0f, y = -1.0f, confidence = 0.5f)
        }
    }

    @Test
    fun yAbove100Throws() {
        assertThrows<IllegalArgumentException> {
            Keypoint(id = 1, x = 50.0f, y = 101.0f, confidence = 0.5f)
        }
    }

    @Test
    fun confidenceBelowZeroThrows() {
        assertThrows<IllegalArgumentException> {
            Keypoint(id = 1, x = 50.0f, y = 50.0f, confidence = -0.1f)
        }
    }

    @Test
    fun confidenceAboveOneThrows() {
        assertThrows<IllegalArgumentException> {
            Keypoint(id = 1, x = 50.0f, y = 50.0f, confidence = 1.1f)
        }
    }
}
