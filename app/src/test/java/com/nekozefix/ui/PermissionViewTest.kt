package com.nekozefix.ui

import com.nekozefix.types.CameraAuthorization
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

class PermissionViewTest {

    private val view = PermissionView()

    @Test
    fun contentForGrantedReturnsGranted() {
        assertEquals(PermissionContent.Granted, view.contentFor(CameraAuthorization.GRANTED))
    }

    @Test
    fun contentForDeniedReturnsDenied() {
        assertEquals(PermissionContent.Denied, view.contentFor(CameraAuthorization.DENIED))
    }

    @Test
    fun contentForNotDeterminedReturnsNotDetermined() {
        assertEquals(PermissionContent.NotDetermined, view.contentFor(CameraAuthorization.NOT_DETERMINED))
    }

    @Test
    fun dataTestIdsAreStableValues() {
        assertEquals("btn-request-camera", view.requestButtonDataTestId)
        assertEquals("btn-retry-camera", view.retryButtonDataTestId)
        assertEquals("btn-open-settings", view.settingsButtonDataTestId)
    }

    @Test
    fun onRequestClickedInvokesCallbackWhenSet() {
        var invoked = false
        view.onRequest = { invoked = true }

        view.onRequestClicked()

        assertTrue(invoked)
    }

    @Test
    fun onRetryClickedInvokesCallbackWhenSet() {
        var invoked = false
        view.onRetry = { invoked = true }

        view.onRetryClicked()

        assertTrue(invoked)
    }

    @Test
    fun onSettingsClickedInvokesCallbackWhenSet() {
        var invoked = false
        view.onSettings = { invoked = true }

        view.onSettingsClicked()

        assertTrue(invoked)
    }

    @Test
    fun clicksDoNotThrowWhenCallbacksUnset() {
        assertDoesNotThrow {
            view.onRequestClicked()
            view.onRetryClicked()
            view.onSettingsClicked()
        }
    }
}
