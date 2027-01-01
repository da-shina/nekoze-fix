package com.nekozefix.calibration

import com.nekozefix.types.ReferenceVector
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class InMemoryBaselineProviderTest {

    @Test
    fun `getBaseline returns failure when no baseline set`() {
        val provider = InMemoryBaselineProvider()
        val result = provider.getBaseline()
        assertFalse(result.isSuccess)
        assertInstanceOf(IllegalStateException::class.java, result.exceptionOrNull())
    }

    @Test
    fun `getBaseline returns success after baseline set`() {
        val provider = InMemoryBaselineProvider()
        val vector = ReferenceVector("v1", floatArrayOf(0f, 0f, 9.81f), floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, -1f, 0f))
        val baseline = CalibrationBaseline(vector, 0f, 10)
        provider.baseline = baseline
        val result = provider.getBaseline()
        assertTrue(result.isSuccess)
        assertEquals(baseline, result.getOrThrow())
    }

    @Test
    fun `getBaseline returns same instance after set`() {
        val provider = InMemoryBaselineProvider()
        val vector = ReferenceVector("v1", floatArrayOf(1f, 2f, 3f), floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, -1f, 0f))
        val baseline = CalibrationBaseline(vector, 45f, 5)
        provider.baseline = baseline
        assertSame(baseline, provider.getBaseline().getOrThrow())
    }
}
