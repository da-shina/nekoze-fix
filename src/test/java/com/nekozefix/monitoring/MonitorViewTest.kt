package com.nekozefix.monitoring

import com.nekozefix.calibration.BaselineProvider
import com.nekozefix.calibration.CalibrationBaseline
import com.nekozefix.session.PostureEvent
import com.nekozefix.session.SessionController
import com.nekozefix.session.SessionError
import com.nekozefix.types.DisplayedPosture
import com.nekozefix.types.PostureVerdict
import com.nekozefix.types.ReferenceVector
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** BaselineProvider のテスト用 fake。baseline 未設定なら失敗の Result を返す。 */
class FakeBaselineProvider : BaselineProvider {

    var baseline: CalibrationBaseline? = null

    override fun getBaseline(): Result<CalibrationBaseline> =
        baseline?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("not calibrated"))
}

/** SessionController のテスト用 fake。受信イベントと結果を差し替え可能にする。 */
class FakeSessionController : SessionController {

    val receivedEvents = mutableListOf<PostureEvent>()

    var onPostureEventResult: Result<Unit> = Result.success(Unit)

    override fun onPostureEvent(event: PostureEvent): Result<Unit> {
        receivedEvents += event
        return onPostureEventResult
    }

    override fun startAlertLoop(): Result<Unit> = Result.success(Unit)

    override fun stopAlertLoop(): Result<Unit> = Result.success(Unit)
}

class MonitorViewTest {

    private class Fixture(
        val session: FakeSessionController = FakeSessionController(),
        val mediaPlayer: FakeAlertMediaPlayer = FakeAlertMediaPlayer(),
        val baselineProvider: FakeBaselineProvider = FakeBaselineProvider(),
    ) {
        val view = MonitorView(session, AlertPlayer(mediaPlayer, ALERT_RES_ID), baselineProvider)

        companion object {
            const val ALERT_RES_ID = 0x7f050001
        }
    }

    private fun verdict(value: DisplayedPosture, timestamp: Long = 1000L) =
        PostureVerdict("v1", value, timestamp)

    @Test
    fun initialStateIsIdleWithNotDetectedVerdict() {
        val fixture = Fixture()

        assertEquals(DisplayedPosture.NOT_DETECTED, fixture.view.currentVerdict)
        assertFalse(fixture.view.alertActive)
        assertFalse(fixture.view.isMonitoring)
        assertEquals(0.0f, fixture.view.timerSeconds)
        assertEquals(0L, fixture.view.lastVerdictReceivedAt)
        assertNull(fixture.view.currentBaseline)
    }

    @Test
    fun verdictReceivedUpdatesVerdictAndTimestamp() {
        val fixture = Fixture()

        fixture.view.onPostureEvent(PostureEvent.VerdictReceived(verdict(DisplayedPosture.GOOD), 5000))

        assertEquals(DisplayedPosture.GOOD, fixture.view.currentVerdict)
        assertEquals(5000L, fixture.view.lastVerdictReceivedAt)
        assertEquals(
            listOf(PostureEvent.VerdictReceived(verdict(DisplayedPosture.GOOD), 5000)),
            fixture.session.receivedEvents,
        )
    }

    @Test
    fun slouchDetectedStartsAlertPlayback() {
        val fixture = Fixture()

        fixture.view.onPostureEvent(PostureEvent.SlouchDetected)

        assertTrue(fixture.view.alertActive)
        assertTrue(fixture.mediaPlayer.isPlaying())
        assertEquals(1, fixture.mediaPlayer.startLoopingCalls)
    }

    @Test
    fun slouchClearedStopsAlertPlayback() {
        val fixture = Fixture()
        fixture.view.onPostureEvent(PostureEvent.SlouchDetected)

        fixture.view.onPostureEvent(PostureEvent.SlouchCleared)

        assertFalse(fixture.view.alertActive)
        assertFalse(fixture.mediaPlayer.isPlaying())
        assertEquals(1, fixture.mediaPlayer.stopCalls)
    }

    @Test
    fun sessionFailureLeavesViewStateUnchanged() {
        val fixture = Fixture()
        fixture.view.onPostureEvent(PostureEvent.VerdictReceived(verdict(DisplayedPosture.GOOD), 1000))
        fixture.session.onPostureEventResult = Result.failure(SessionError.SessionNotInitialized)

        fixture.view.onPostureEvent(PostureEvent.VerdictReceived(verdict(DisplayedPosture.SLOUCH), 2000))
        fixture.view.onPostureEvent(PostureEvent.SlouchDetected)

        assertEquals(DisplayedPosture.GOOD, fixture.view.currentVerdict)
        assertEquals(1000L, fixture.view.lastVerdictReceivedAt)
        assertFalse(fixture.view.alertActive)
        assertFalse(fixture.mediaPlayer.isPlaying())
    }

    @Test
    fun startMonitoringSetsFlagAndResetsTimer() {
        val fixture = Fixture()

        fixture.view.startMonitoring()

        assertTrue(fixture.view.isMonitoring)
        assertEquals(0.0f, fixture.view.timerSeconds)
    }

    @Test
    fun startMonitoringAppliesAvailableBaseline() {
        val fixture = Fixture()
        fixture.baselineProvider.baseline = CalibrationBaseline(
            referenceVector = ReferenceVector(
                "ref",
                floatArrayOf(0f, 0f, 1f),
                floatArrayOf(0f, 1f, 0f),
                floatArrayOf(0f, 0f, 1f),
            ),
            medianAngle = 5.0f,
            sampleCount = 10,
        )

        fixture.view.startMonitoring()

        assertTrue(fixture.view.isMonitoring)
        assertEquals(10, fixture.view.currentBaseline?.sampleCount)
        assertEquals(5.0f, fixture.view.currentBaseline?.medianAngle)
    }

    @Test
    fun startMonitoringContinuesWithoutBaselineWhenProviderRejects() {
        val fixture = Fixture()

        fixture.view.startMonitoring()

        assertTrue(fixture.view.isMonitoring)
        assertNull(fixture.view.currentBaseline)
    }

    @Test
    fun stopMonitoringClearsFlag() {
        val fixture = Fixture()
        fixture.view.startMonitoring()

        fixture.view.stopMonitoring()

        assertFalse(fixture.view.isMonitoring)
    }

    @Test
    fun resetMonitoringStopsAlertAndClearsState() {
        val fixture = Fixture()
        fixture.baselineProvider.baseline = CalibrationBaseline(
            referenceVector = ReferenceVector(
                "ref",
                floatArrayOf(0f, 0f, 1f),
                floatArrayOf(0f, 1f, 0f),
                floatArrayOf(0f, 0f, 1f),
            ),
            medianAngle = 5.0f,
            sampleCount = 10,
        )
        fixture.view.startMonitoring()
        fixture.view.onPostureEvent(PostureEvent.VerdictReceived(verdict(DisplayedPosture.SLOUCH), 1000))
        fixture.view.onPostureEvent(PostureEvent.SlouchDetected)

        fixture.view.resetMonitoring()

        assertFalse(fixture.view.isMonitoring)
        assertEquals(DisplayedPosture.NOT_DETECTED, fixture.view.currentVerdict)
        assertNull(fixture.view.currentBaseline)
        assertFalse(fixture.view.alertActive)
        assertFalse(fixture.mediaPlayer.isPlaying())
        assertEquals(1, fixture.mediaPlayer.stopCalls)
    }

    @Test
    fun postureIndicatorRetainsVerdictAndColorToken() {
        val good = MonitorView.PostureIndicator(DisplayedPosture.GOOD)
        val slouch = MonitorView.PostureIndicator(DisplayedPosture.SLOUCH)
        val notDetected = MonitorView.PostureIndicator(DisplayedPosture.NOT_DETECTED)

        assertEquals(DisplayedPosture.GOOD, good.verdict)
        assertEquals(DisplayedPosture.SLOUCH, slouch.verdict)
        assertEquals(DisplayedPosture.NOT_DETECTED, notDetected.verdict)
        assertEquals(MonitorView.PostureColor.GOOD, good.colorToken())
        assertEquals(MonitorView.PostureColor.SLOUCH, slouch.colorToken())
        assertEquals(MonitorView.PostureColor.NOT_DETECTED, notDetected.colorToken())
    }

    @Test
    fun thresholdSliderDefaultsAreFixed() {
        val slider = MonitorView.ThresholdSlider()

        assertEquals(15.0f, slider.defaultAngleThreshold)
        assertEquals(0.15f, slider.defaultDistanceThreshold)
    }

    @Test
    fun controlButtonsInvokeCallbacks() {
        var startCalls = 0
        var stopCalls = 0
        var resetCalls = 0
        val buttons = MonitorView.ControlButtons(
            onStart = { startCalls++ },
            onStop = { stopCalls++ },
            onReset = { resetCalls++ },
        )

        buttons.tapStart()
        buttons.tapStop()
        buttons.tapReset()
        buttons.tapStart()

        assertEquals(2, startCalls)
        assertEquals(1, stopCalls)
        assertEquals(1, resetCalls)
    }

    @Test
    fun dimOverlayAndAlertBannerHoldState() {
        val dimOverlay = MonitorView.DimOverlay()
        val alertBanner = MonitorView.AlertStateBanner()

        assertFalse(dimOverlay.isDimmed)
        assertFalse(alertBanner.alertActive)

        dimOverlay.isDimmed = true
        alertBanner.alertActive = true

        assertTrue(dimOverlay.isDimmed)
        assertTrue(alertBanner.alertActive)
    }

    @Test
    fun monitorViewIdsHaveStableDataTestIds() {
        assertEquals("indicator-good", MonitorViewId.PostureIndicatorGood.dataTestId)
        assertEquals("indicator-slouch", MonitorViewId.PostureIndicatorSlouch.dataTestId)
        assertEquals("indicator-not-detected", MonitorViewId.PostureIndicatorNotDetected.dataTestId)
        assertEquals("button-start", MonitorViewId.ButtonStart.dataTestId)
        assertEquals("button-stop", MonitorViewId.ButtonStop.dataTestId)
        assertEquals("button-reset", MonitorViewId.ButtonReset.dataTestId)
        assertEquals("alert-banner", MonitorViewId.AlertBanner.dataTestId)
        assertEquals("dim-overlay", MonitorViewId.DimOverlay.dataTestId)
        assertEquals("threshold-slider", MonitorViewId.ThresholdSlider.dataTestId)
        assertEquals("timer-display", MonitorViewId.TimerDisplay.dataTestId)
    }
}
