package com.nekozefix.session

import com.nekozefix.types.CameraAuthorization
import com.nekozefix.types.SessionPhase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SessionLifecycleTest {

    @Test
    fun initialPhaseIsSplash() {
        val session = PostureSessionManager()

        assertEquals(SessionPhase.Splash, session.phase)
        assertFalse(session.isMonitoring)
        assertFalse(session.isCalibrationComplete)
    }

    @Test
    fun grantCameraPermissionTransitionsToCalibration() {
        val session = PostureSessionManager()

        session.grantCameraPermission()

        assertTrue(session.isCameraAuthorized)
        assertEquals(SessionPhase.Calibration, session.phase)
    }

    @Test
    fun completeCalibrationTransitionsToMonitoring() {
        val session = PostureSessionManager()

        session.completeCalibration()

        assertTrue(session.isCalibrationComplete)
        assertTrue(session.isMonitoring)
        assertEquals(SessionPhase.Monitoring, session.phase)
    }

    @Test
    fun onForegroundResumesMonitoringWhenCalibrated() {
        val session = PostureSessionManager()
        session.completeCalibration()
        session.onBackground()
        session.onForeground()

        assertTrue(session.isMonitoring)
        assertEquals(SessionPhase.Monitoring, session.phase)
    }

    @Test
    fun denyCameraPermissionKeepsNonGrantedState() {
        val session = PostureSessionManager()

        session.denyCameraPermission()

        assertFalse(session.isCameraAuthorized)
        assertEquals(SessionPhase.Splash, session.phase)
    }
}
