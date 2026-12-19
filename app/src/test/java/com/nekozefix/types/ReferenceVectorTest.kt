package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ReferenceVectorTest {

    @Test
    fun validVectorRetainsFields() {
        val gravity = floatArrayOf(0f, 0f, -1f)
        val shoulderLine = floatArrayOf(1f, 0f, 0f)
        val imageVertical = floatArrayOf(0f, 1f, 0f)

        val vector = ReferenceVector(
            id = "r1",
            gravity = gravity,
            shoulderLine = shoulderLine,
            imageVertical = imageVertical,
        )

        assertEquals("r1", vector.id)
        assertArrayEquals(gravity, vector.gravity)
        assertArrayEquals(shoulderLine, vector.shoulderLine)
        assertArrayEquals(imageVertical, vector.imageVertical)
    }

    @Test
    fun blankIdThrows() {
        assertThrows<IllegalArgumentException> {
            ReferenceVector("", floatArrayOf(1f, 2f, 3f), floatArrayOf(4f, 5f, 6f), floatArrayOf(7f, 8f, 9f))
        }
    }

    @Test
    fun gravityWithWrongLengthThrows() {
        assertThrows<IllegalArgumentException> {
            ReferenceVector("r1", floatArrayOf(1f, 2f), floatArrayOf(4f, 5f, 6f), floatArrayOf(7f, 8f, 9f))
        }
        assertThrows<IllegalArgumentException> {
            ReferenceVector("r1", floatArrayOf(1f, 2f, 3f, 4f), floatArrayOf(4f, 5f, 6f), floatArrayOf(7f, 8f, 9f))
        }
    }

    @Test
    fun shoulderLineWithWrongLengthThrows() {
        assertThrows<IllegalArgumentException> {
            ReferenceVector("r1", floatArrayOf(1f, 2f, 3f), floatArrayOf(4f, 5f), floatArrayOf(7f, 8f, 9f))
        }
    }

    @Test
    fun imageVerticalWithWrongLengthThrows() {
        assertThrows<IllegalArgumentException> {
            ReferenceVector("r1", floatArrayOf(1f, 2f, 3f), floatArrayOf(4f, 5f, 6f), floatArrayOf(7f, 8f))
        }
    }
}
