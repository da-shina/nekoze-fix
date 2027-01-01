package com.nekozefix.services

import com.nekozefix.types.MotionUpdateFrequency
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MotionServiceTest {

    @Test
    fun defaultFrequencyIs30Hz() {
        val service = MotionService()

        assertEquals(MotionUpdateFrequency.HZ_30, service.frequency)
    }

    @Test
    fun applyFrequencyChangesFrequency() {
        val service = MotionService()

        service.applyFrequency(MotionUpdateFrequency.HZ_10)

        assertEquals(MotionUpdateFrequency.HZ_10, service.frequency)
    }

    @Test
    fun updateGravityStoresLatestGravity() {
        val service = MotionService()

        service.updateGravity(floatArrayOf(0.0f, -1.0f, 0.0f))

        assertArrayEquals(floatArrayOf(0.0f, -1.0f, 0.0f), service.latestGravityInKeypointSpace)
    }

    @Test
    fun identicalGravityUpdateIsSuppressed() {
        val service = MotionService()
        service.updateGravity(floatArrayOf(0.0f, -1.0f, 0.0f))

        service.updateGravity(floatArrayOf(0.0f, -1.0f, 0.0f))

        assertArrayEquals(floatArrayOf(0.0f, -1.0f, 0.0f), service.latestGravityInKeypointSpace)
    }

    @Test
    fun invalidGravityArrayIsIgnored() {
        val service = MotionService()
        service.updateGravity(floatArrayOf(0.0f, -1.0f, 0.0f))

        service.updateGravity(floatArrayOf(0.0f, -1.0f)) // 2要素: 不正

        assertArrayEquals(floatArrayOf(0.0f, -1.0f, 0.0f), service.latestGravityInKeypointSpace)
    }
}
