package com.nekozefix.types

import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CameraAuthorizationTest {

    @Test
    fun exactlyThreeStatusesExist() {
        assertEquals(
            setOf(
                CameraAuthorization.GRANTED,
                CameraAuthorization.DENIED,
                CameraAuthorization.NOT_DETERMINED,
            ),
            CameraAuthorization.entries.toSet(),
        )
    }

    @Test
    fun notDeterminedCanTransitionToAnyStatus() {
        assertAll(
            { assertTrue(CameraAuthorization.NOT_DETERMINED.canTransitionTo(CameraAuthorization.GRANTED)) },
            { assertTrue(CameraAuthorization.NOT_DETERMINED.canTransitionTo(CameraAuthorization.DENIED)) },
            { assertTrue(CameraAuthorization.NOT_DETERMINED.canTransitionTo(CameraAuthorization.NOT_DETERMINED)) },
        )
    }

    @Test
    fun grantedCanTransitionToAnyStatus() {
        assertAll(
            { assertTrue(CameraAuthorization.GRANTED.canTransitionTo(CameraAuthorization.GRANTED)) },
            { assertTrue(CameraAuthorization.GRANTED.canTransitionTo(CameraAuthorization.DENIED)) },
            { assertTrue(CameraAuthorization.GRANTED.canTransitionTo(CameraAuthorization.NOT_DETERMINED)) },
        )
    }

    @Test
    fun deniedCanTransitionOnlyToGrantedOrNotDetermined() {
        assertAll(
            { assertTrue(CameraAuthorization.DENIED.canTransitionTo(CameraAuthorization.GRANTED)) },
            { assertTrue(CameraAuthorization.DENIED.canTransitionTo(CameraAuthorization.NOT_DETERMINED)) },
            { assertFalse(CameraAuthorization.DENIED.canTransitionTo(CameraAuthorization.DENIED)) },
        )
    }
}
