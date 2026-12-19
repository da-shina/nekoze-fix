package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MotionUpdateFrequencyTest {

    @Test
    fun hzValuesAre30_15And10() {
        assertEquals(30, MotionUpdateFrequency.HZ_30.hz)
        assertEquals(15, MotionUpdateFrequency.HZ_15.hz)
        assertEquals(10, MotionUpdateFrequency.HZ_10.hz)
    }

    @Test
    fun exactlyThreeFrequenciesExistWithDistinctHz() {
        assertEquals(3, MotionUpdateFrequency.entries.size)
        assertEquals(
            setOf(30, 15, 10),
            MotionUpdateFrequency.entries.map { it.hz }.toSet(),
        )
    }
}
