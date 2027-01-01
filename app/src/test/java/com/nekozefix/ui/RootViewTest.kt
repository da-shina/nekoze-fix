package com.nekozefix.ui

import com.nekozefix.session.PostureSessionManager
import com.nekozefix.types.SessionPhase
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RootViewTest {

    private fun sessionIn(phase: SessionPhase) =
        PostureSessionManager().apply { setPhase(phase) }

    @Test
    fun onLaunchSwitchesPhaseToPermission() {
        val session = sessionIn(SessionPhase.Splash)
        val view = RootView(session)

        view.onLaunch()

        assertEquals(SessionPhase.Permission, session.phase)
        assertEquals(SessionPhase.Permission, view.currentPhase)
    }

    @Test
    fun currentViewIdMatchesEachPhase() {
        assertAll(
            { assertEquals(ViewId.Splash, RootView(sessionIn(SessionPhase.Splash)).currentViewId()) },
            { assertEquals(ViewId.Permission, RootView(sessionIn(SessionPhase.Permission)).currentViewId()) },
            { assertEquals(ViewId.Calibration, RootView(sessionIn(SessionPhase.Calibration)).currentViewId()) },
            { assertEquals(ViewId.Monitoring, RootView(sessionIn(SessionPhase.Monitoring)).currentViewId()) },
        )
    }

    @Test
    fun currentPhaseReflectsSessionPhase() {
        val session = sessionIn(SessionPhase.Monitoring)

        assertEquals(SessionPhase.Monitoring, RootView(session).currentPhase)
    }

    @Test
    fun viewIdDataTestIdsAreStableValues() {
        assertEquals("view-splash", ViewId.Splash.dataTestId)
        assertEquals("view-permission", ViewId.Permission.dataTestId)
        assertEquals("view-calibration", ViewId.Calibration.dataTestId)
        assertEquals("view-monitoring", ViewId.Monitoring.dataTestId)
    }

    @Test
    fun onForegroundDoesNotTransitionWhenNotMonitoring() {
        val session = sessionIn(SessionPhase.Permission)
        val view = RootView(session)

        view.onForeground()

        assertEquals(SessionPhase.Permission, session.phase)
    }
}
