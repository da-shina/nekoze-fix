package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CalibrationProgressTest {

    @Test
    fun validProgressRetainsFields() {
        val progress = CalibrationProgress(2.5f, 10)

        assertEquals(2.5f, progress.elapsedSeconds)
        assertEquals(10, progress.samples)
    }

    @Test
    fun boundaryElapsedSecondsAreAccepted() {
        val atZero = CalibrationProgress(0.0f, 0)
        val atMax = CalibrationProgress(5.0f, 100)

        assertEquals(0.0f, atZero.elapsedSeconds)
        assertEquals(5.0f, atMax.elapsedSeconds)
    }

    @Test
    fun zeroSamplesAreAccepted() {
        val progress = CalibrationProgress(1.0f, 0)

        assertEquals(0, progress.samples)
    }

    @Test
    fun elapsedSecondsAbove5Throws() {
        assertThrows<IllegalArgumentException> { CalibrationProgress(5.1f, 10) }
    }

    @Test
    fun negativeElapsedSecondsThrows() {
        assertThrows<IllegalArgumentException> { CalibrationProgress(-0.1f, 0) }
    }

    @Test
    fun nanElapsedSecondsThrows() {
        assertThrows<IllegalArgumentException> { CalibrationProgress(Float.NaN, 0) }
    }

    @Test
    fun negativeSamplesThrows() {
        assertThrows<IllegalArgumentException> { CalibrationProgress(1.0f, -1) }
    }
}
