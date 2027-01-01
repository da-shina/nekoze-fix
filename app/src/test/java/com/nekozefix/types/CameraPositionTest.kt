package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class CameraPositionTest {

    @Test
    fun exactlyFrontAndBackExist() {
        assertEquals(
            setOf(CameraPosition.FRONT, CameraPosition.BACK),
            CameraPosition.entries.toSet(),
        )
    }

    @Test
    fun frontAndBackAreDistinct() {
        assertNotEquals(CameraPosition.FRONT, CameraPosition.BACK)
    }
}
