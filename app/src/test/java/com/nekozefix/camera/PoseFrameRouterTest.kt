package com.nekozefix.camera

import com.nekozefix.calibration.BaselineProvider
import com.nekozefix.calibration.CalibrationBaseline
import com.nekozefix.calibration.CalibrationLogic
import com.nekozefix.calibration.CalibrationView
import com.nekozefix.camera.FrameThrottle
import com.nekozefix.monitoring.AlertPlayer
import com.nekozefix.monitoring.FakeAlertMediaPlayer
import com.nekozefix.monitoring.MonitorView
import com.nekozefix.services.DimPowerPolicy
import com.nekozefix.session.CalibrationListener
import com.nekozefix.session.CalibrationResult
import com.nekozefix.session.PostureSessionManager
import com.nekozefix.types.DetectionPresence
import com.nekozefix.types.DisplayedPosture
import com.nekozefix.types.Keypoint
import com.nekozefix.types.PoseFrame
import com.nekozefix.types.ReferenceVector
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PoseFrameRouterTest {

    private val recordingListener = object : CalibrationListener {
        override fun onCalibrationResult(result: CalibrationResult) = Unit
    }

    private val baseline = CalibrationBaseline(
        referenceVector = ReferenceVector(
            "ref",
            floatArrayOf(0f, 0f, 1f),
            floatArrayOf(0f, 1f, 0f),
            floatArrayOf(0f, 0f, 1f),
        ),
        medianAngle = 5.0f,
        sampleCount = 10,
    )

    private class StubBaselineProvider(
        var value: CalibrationBaseline? = null,
    ) : BaselineProvider {
        override fun getBaseline(): Result<CalibrationBaseline> =
            value?.let { Result.success(it) }
                ?: Result.failure(IllegalStateException("no baseline"))
    }

    private fun keypoint(id: Int, x: Float, y: Float) =
        Keypoint(id = id, x = x, y = y, confidence = 0.9f)

    /** 耳が肩の真上にある良好姿勢のフレーム(角度0度)。 */
    private fun uprightFrame(timestamp: Long) = PoseFrame(
        timestamp = timestamp,
        keypoints = listOf(keypoint(11, 50.0f, 50.0f), keypoint(7, 50.0f, 40.0f)),
        presence = DetectionPresence.DETECTED,
    )

    /** 耳が前方へ突出した猫背フレーム(角度90度・距離20)。 */
    private fun slouchFrame(timestamp: Long) = PoseFrame(
        timestamp = timestamp,
        keypoints = listOf(keypoint(11, 50.0f, 50.0f), keypoint(7, 70.0f, 50.0f)),
        presence = DetectionPresence.DETECTED,
    )

    private fun newCalibrationFixture(): Pair<CalibrationView, PoseFrameRouter> {
        val session = PostureSessionManager().apply {
            setPhase(com.nekozefix.types.SessionPhase.Calibration)
        }
        val calibrationView = CalibrationView(session, CalibrationLogic(requiredDurationMs = 5_000), recordingListener) { 0L }
        val monitorView = MonitorView(
            session,
            AlertPlayer(FakeAlertMediaPlayer(), 1),
            StubBaselineProvider(baseline),
        )
        return calibrationView to PoseFrameRouter(
            calibrationView,
            monitorView,
            StubBaselineProvider(baseline),
            FrameThrottle(),
            DimPowerPolicy(),
        )
    }

    @Test
    fun calibrationSamplesAreForwardedWhileCalibrating() {
        val (calibrationView, router) = newCalibrationFixture()
        calibrationView.start(nowMs = 0)

        router.onPoseFrame(uprightFrame(100))
        router.onPoseFrame(uprightFrame(200))

        assertEquals(2, calibrationView.progress?.samples)
        assertEquals(0.2f, calibrationView.progress?.elapsedSeconds)
    }

    @Test
    fun framesWithoutEarOrShoulderAreIgnoredDuringCalibration() {
        val (calibrationView, router) = newCalibrationFixture()
        calibrationView.start(nowMs = 0)

        // 肩のみ存在するフレームでは角度を算出できずサンプルは増えない。
        router.onPoseFrame(
            PoseFrame(100, listOf(keypoint(11, 50.0f, 50.0f)), DetectionPresence.DETECTED),
        )

        assertEquals(0, calibrationView.progress?.samples)
    }

    @Test
    fun framesAreIgnoredWhenNeitherCalibratingNorMonitoring() {
        val (calibrationView, router) = newCalibrationFixture()

        router.onPoseFrame(uprightFrame(100))

        assertNull(calibrationView.progress)
    }

    /** 肩・耳が揃ったフレーム(耳は肩の真上)。 */
    private fun fullFrame(timestamp: Long) = PoseFrame(
        timestamp = timestamp,
        keypoints = listOf(
            keypoint(11, 40.0f, 50.0f), // 左肩
            keypoint(12, 60.0f, 50.0f), // 右肩
            keypoint(7, 40.0f, 40.0f), // 左耳
            keypoint(8, 60.0f, 40.0f), // 右耳
        ),
        presence = DetectionPresence.DETECTED,
    )

    @Test
    fun test_calibrationFeedbackPublishesSkeletonAndPersonDetected() {
        val (calibrationView, router) = newCalibrationFixture()
        calibrationView.start(nowMs = 0)

        router.onPoseFrame(fullFrame(100))

        assertTrue(calibrationView.isPersonDetected)
        assertFalse(calibrationView.isShoulderMissing)
        assertFalse(calibrationView.isEarMissing)
        val guide = calibrationView.skeletonGuide
        assertEquals(40.0f, guide.leftShoulder?.get(0))
        assertEquals(40.0f, guide.leftEar?.get(1))
        // 近側ラインは左肩-左耳 (左肩 x が小さい側)
        assertEquals(40.0f, guide.nearSideLine?.get(0))
        assertEquals(40.0f, guide.nearSideLine?.get(2))
        assertEquals("", calibrationView.progressMessage)
    }

    @Test
    fun test_calibrationFeedbackReportsPersonMissingWhenNoLandmarks() {
        val (calibrationView, router) = newCalibrationFixture()
        calibrationView.start(nowMs = 0)
        router.onPoseFrame(fullFrame(100))
        assertTrue(calibrationView.isPersonDetected)

        router.onPoseFrame(
            PoseFrame(300, emptyList(), DetectionPresence.NOT_DETECTED),
        )

        assertFalse(calibrationView.isPersonDetected)
        assertEquals("人物が検出されません", calibrationView.progressMessage)
        assertNull(calibrationView.skeletonGuide.leftShoulder)
    }

    @Test
    fun test_calibrationFeedbackReportsShoulderMissingGuidance() {
        val (calibrationView, router) = newCalibrationFixture()
        calibrationView.start(nowMs = 0)

        // 耳のみ検出され肩が無いフレーム
        router.onPoseFrame(
            PoseFrame(100, listOf(keypoint(7, 40.0f, 40.0f)), DetectionPresence.DETECTED),
        )

        assertTrue(calibrationView.isPersonDetected)
        assertTrue(calibrationView.isShoulderMissing)
        assertEquals("肩を認識できません。画面に肩まで収めてください。", calibrationView.progressMessage)
    }

    @Test
    fun test_calibrationFeedbackReportsEarMissingGuidance() {
        val (calibrationView, router) = newCalibrationFixture()
        calibrationView.start(nowMs = 0)

        // 肩のみ検出され耳が無いフレーム
        router.onPoseFrame(
            PoseFrame(
                100,
                listOf(keypoint(11, 40.0f, 50.0f), keypoint(12, 60.0f, 50.0f)),
                DetectionPresence.DETECTED,
            ),
        )

        assertTrue(calibrationView.isEarMissing)
        assertEquals("耳を認識できません。顔全体を画面に収めてください", calibrationView.progressMessage)
    }

    @Test
    fun test_calibrationFeedbackIgnoresLowConfidenceKeypoints() {
        val (calibrationView, router) = newCalibrationFixture()
        calibrationView.start(nowMs = 0)

        // 信頼度 0.1 の耳は欠測扱い (iOS minimumKeypointConfidence 0.3 相当)
        router.onPoseFrame(
            PoseFrame(
                100,
                listOf(
                    keypoint(11, 40.0f, 50.0f),
                    Keypoint(id = 7, x = 40.0f, y = 40.0f, confidence = 0.1f),
                ),
                DetectionPresence.DETECTED,
            ),
        )

        assertTrue(calibrationView.isEarMissing)
        assertNull(calibrationView.skeletonGuide.leftEar)
    }

    @Test
    fun monitoringStartsAlertOnlyAfter5SecondsOfContinuousSlouch() {
        val session = PostureSessionManager().apply {
            setPhase(com.nekozefix.types.SessionPhase.Monitoring)
        }
        val mediaPlayer = FakeAlertMediaPlayer()
        val monitorView = MonitorView(session, AlertPlayer(mediaPlayer, 1), StubBaselineProvider(baseline))
        val router = PoseFrameRouter(
            CalibrationView(session, CalibrationLogic(requiredDurationMs = 5_000), recordingListener) { 0L },
            monitorView,
            StubBaselineProvider(baseline),
            FrameThrottle(),
            DimPowerPolicy(),
        )
        monitorView.startMonitoring()

        // 良好姿勢ではアラートにならない。
        router.onPoseFrame(uprightFrame(0))
        assertEquals(DisplayedPosture.GOOD, monitorView.currentVerdict)
        assertFalse(monitorView.alertActive)

        // 猫背が1秒から5秒未満ではまだ確定しない。
        for (timestamp in 1_000L..5_000L step 1_000) {
            router.onPoseFrame(slouchFrame(timestamp))
        }
        assertEquals(DisplayedPosture.SLOUCH, monitorView.currentVerdict)
        assertFalse(monitorView.alertActive)

        // 5秒連続で確定しアラート開始する。
        router.onPoseFrame(slouchFrame(6_000))
        assertTrue(monitorView.alertActive)
        assertTrue(mediaPlayer.isPlaying())

        // 姿勢が戻ればアラート停止する。
        router.onPoseFrame(uprightFrame(7_000))
        assertFalse(monitorView.alertActive)
        assertFalse(mediaPlayer.isPlaying())
    }

    @Test
    fun monitoringSkipsVerdictWhenBaselineIsUnavailable() {
        val session = PostureSessionManager().apply {
            setPhase(com.nekozefix.types.SessionPhase.Monitoring)
        }
        val monitorView = MonitorView(
            session,
            AlertPlayer(FakeAlertMediaPlayer(), 1),
            StubBaselineProvider(null),
        )
        val router = PoseFrameRouter(
            CalibrationView(session, CalibrationLogic(requiredDurationMs = 5_000), recordingListener) { 0L },
            monitorView,
            StubBaselineProvider(null),
            FrameThrottle(),
            DimPowerPolicy(),
        )
        monitorView.startMonitoring()

        router.onPoseFrame(slouchFrame(0))

        assertEquals(DisplayedPosture.NOT_DETECTED, monitorView.currentVerdict)
        assertFalse(monitorView.alertActive)
    }
}
