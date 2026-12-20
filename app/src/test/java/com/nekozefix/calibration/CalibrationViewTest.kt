package com.nekozefix.calibration

import com.nekozefix.session.CalibrationFailure
import com.nekozefix.session.CalibrationListener
import com.nekozefix.session.CalibrationResult
import com.nekozefix.session.PostureSessionManager
import com.nekozefix.types.CalibrationProgress
import com.nekozefix.types.CameraAuthorization
import com.nekozefix.types.SessionPhase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * CalibrationView の振る舞いを固定する。
 * 時刻は全て明示注入し、実時刻には依存しない。
 */
class CalibrationViewTest {

    private class RecordingListener : CalibrationListener {
        var received: CalibrationResult? = null
            private set

        override fun onCalibrationResult(result: CalibrationResult) {
            received = result
        }
    }

    private fun sessionIn(phase: SessionPhase) =
        PostureSessionManager().apply { setPhase(phase) }

    private fun newView(
        phase: SessionPhase = SessionPhase.Calibration,
        logic: CalibrationLogic = CalibrationLogic(requiredDurationMs = 5_000),
        listener: RecordingListener = RecordingListener(),
    ): Triple<CalibrationView, PostureSessionManager, RecordingListener> {
        val session = sessionIn(phase)
        return Triple(CalibrationView(session, logic, listener) { 0L }, session, listener)
    }

    @Test
    fun startBeginsCalibrationAndInitializesProgress() {
        val (view, _, listener) = newView(phase = SessionPhase.Permission)

        view.start(nowMs = 0L)

        assertTrue(view.isCalibrating)
        assertEquals(0.0f, view.elapsedSeconds)
        assertNotNull(view.progress)
        assertEquals(CalibrationProgress(0.0f, 0), view.progress)
        assertNull(listener.received)
    }

    @Test
    fun elapsedSecondsAdvancesWithSamplesUpTo5Seconds() {
        val (view, _, _) = newView()
        view.start(nowMs = 0L)

        view.onSample(angleDegrees = 45.0f, nowMs = 1_000)
        assertEquals(1.0f, view.elapsedSeconds)

        view.onSample(angleDegrees = 45.0f, nowMs = 2_000)
        assertEquals(2.0f, view.elapsedSeconds)
        assertEquals(CalibrationProgress(2.0f, 2), view.progress)

        view.onSample(angleDegrees = 45.0f, nowMs = 3_000)
        view.onSample(angleDegrees = 45.0f, nowMs = 4_000)
        view.onSample(angleDegrees = 45.0f, nowMs = 5_000)

        assertEquals(5.0f, view.elapsedSeconds)
        assertTrue(view.elapsedSeconds <= 5.0f)
    }

    @Test
    fun completionTransitionsSessionToMonitoringAndNotifiesListener() {
        val (view, session, listener) = newView()
        view.start(nowMs = 0L)

        var result: CalibrationResult? = null
        var now = 0L
        while (now <= 5_000 && result == null) {
            result = view.onSample(angleDegrees = 45.0f, nowMs = now)
            now += 500
        }

        assertEquals(CalibrationResult.Completed, result)
        assertTrue(session.isCalibrationComplete)
        assertEquals(SessionPhase.Monitoring, session.phase)
        assertEquals(CalibrationResult.Completed, listener.received)
        assertFalse(view.isCalibrating)
    }

    @Test
    fun pauseAndResumeExcludesPauseDurationFromProgress() {
        val (view, _, _) = newView()
        view.start(nowMs = 0L)
        view.onSample(angleDegrees = 45.0f, nowMs = 0)

        view.pause(nowMs = 1_000)
        assertFalse(view.isCalibrating)
        assertNull(view.onSample(angleDegrees = 45.0f, nowMs = 1_500))

        view.resume(nowMs = 2_000)
        assertTrue(view.isCalibrating)

        view.onSample(angleDegrees = 45.0f, nowMs = 3_000)
        // 経過時間は一時停止1秒を除くため 3.0s ではなく 2.0s。
        assertEquals(CalibrationProgress(2.0f, 2), view.progress)
    }

    @Test
    fun togglePausesAndResumes() {
        val (view, _, _) = newView()
        view.start(nowMs = 0L)

        view.toggle(nowMs = 1_000)
        assertFalse(view.isCalibrating)

        view.toggle(nowMs = 2_000)
        assertTrue(view.isCalibrating)
    }

    @Test
    fun deniedCameraAuthorizationDoesNotStart() {
        val (view, _, _) = newView()
        view.cameraAuthorization = CameraAuthorization.DENIED

        view.start(nowMs = 0L)

        assertFalse(view.isCalibrating)
        assertNull(view.progress)
    }

    @Test
    fun sampleBeforeStartReturnsNull() {
        val (view, _, _) = newView()

        assertNull(view.onSample(angleDegrees = 45.0f, nowMs = 0L))
        assertEquals(0.0f, view.elapsedSeconds)
    }

    @Test
    fun unstableFailureNotifiesListenerWithoutTransitioningSession() {
        val (view, session, listener) = newView()
        view.start(nowMs = 0L)
        view.onSample(angleDegrees = 45.0f, nowMs = 0)
        view.onSample(angleDegrees = 100.0f, nowMs = 100)

        assertEquals(CalibrationResult.Failed(CalibrationFailure.Unstable), listener.received)
        assertFalse(session.isCalibrationComplete)
        assertEquals(SessionPhase.Calibration, session.phase)
        // Unstable はリセットのみで校正を継続（ユーザーの動きに追従するため）
        assertTrue(view.isCalibrating)
    }

    @Test
    fun test_remainingSecondsCountsDownFromRequiredDuration() {
        val (view, _, _) = newView()
        // waitingForPerson: 残り時間は全量 (SPEC-mod-ui-08)
        assertEquals(5.0f, view.remainingSeconds)

        view.start(nowMs = 0L)
        view.onSample(angleDegrees = 45.0f, nowMs = 2_000)
        assertEquals(3.0f, view.remainingSeconds)

        view.onSample(angleDegrees = 45.0f, nowMs = 5_000)
        assertEquals(0.0f, view.remainingSeconds)
    }

    @Test
    fun test_isPausedReflectsPauseStateOnly() {
        val (view, _, _) = newView()

        assertFalse(view.isPaused)

        view.start(nowMs = 0L)
        assertFalse(view.isPaused)

        view.pause(nowMs = 1_000)
        assertTrue(view.isPaused)

        view.resume(nowMs = 2_000)
        assertFalse(view.isPaused)
    }

    @Test
    fun testIdsAreStableNonBlankValues() {
        val testIds = listOf(
            CalibrationView.TestId.View,
            CalibrationView.TestId.StartButton,
            CalibrationView.TestId.PauseButton,
            CalibrationView.TestId.ResumeButton,
            CalibrationView.TestId.TimerDisplay,
            CalibrationView.TestId.PostureOverlay,
        )

        assertEquals(
            listOf(
                "view-calibration",
                "btn-start-calibration",
                "btn-pause-calibration",
                "btn-resume-calibration",
                "view-calibration-timer",
                "view-calibration-overlay",
            ),
            testIds,
        )
        assertTrue(testIds.all { it.isNotBlank() })
    }
}
