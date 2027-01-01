package com.nekozefix.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

class SplashViewTest {

    @Test
    fun startButtonDataTestIdIsStableValue() {
        assertEquals("btn-start-calibration", SplashView().startButtonDataTestId)
    }

    @Test
    fun onStartDefaultsToNull() {
        assertNull(SplashView().onStart)
    }

    @Test
    fun onStartClickedInvokesCallbackWhenSet() {
        val view = SplashView()
        var invoked = false
        view.onStart = { invoked = true }

        view.onStartClicked()

        assertTrue(invoked)
    }

    @Test
    fun onStartClickedDoesNotThrowWhenCallbackUnset() {
        assertDoesNotThrow { SplashView().onStartClicked() }
    }

    @Test
    fun onStartCallbackIsReplaceable() {
        val view = SplashView()
        var firstInvoked = false
        var secondInvoked = false

        view.onStart = { firstInvoked = true }
        view.onStartClicked()
        view.onStart = { secondInvoked = true }
        view.onStartClicked()

        assertTrue(firstInvoked)
        assertTrue(secondInvoked)
    }

    @Test
    fun multipleClicksInvokeCallbackEachTime() {
        val view = SplashView()
        var count = 0
        view.onStart = { count++ }

        view.onStartClicked()
        view.onStartClicked()

        assertEquals(2, count)
    }
}
