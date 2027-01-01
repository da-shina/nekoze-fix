package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DisplayedPostureTest {

    @Test
    fun exactlyGoodSlouchAndNotDetectedExist() {
        assertEquals(
            setOf(
                DisplayedPosture.GOOD,
                DisplayedPosture.SLOUCH,
                DisplayedPosture.NOT_DETECTED,
            ),
            DisplayedPosture.entries.toSet(),
        )
    }
}
