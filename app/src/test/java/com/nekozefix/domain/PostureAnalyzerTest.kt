package com.nekozefix.domain

import com.nekozefix.types.DetectionPresence
import com.nekozefix.types.DisplayedPosture
import com.nekozefix.types.Keypoint
import com.nekozefix.types.PoseFrame
import com.nekozefix.types.ReferenceVector
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PostureAnalyzerTest {

    private val analyzer = PostureAnalyzer()

    private val reference = ReferenceVector(
        id = "ref1",
        gravity = floatArrayOf(0.0f, -1.0f, 0.0f),
        shoulderLine = floatArrayOf(1.0f, 0.0f, 0.0f),
        imageVertical = floatArrayOf(0.0f, 0.0f, 1.0f),
    )

    private fun keypoint(id: Int, x: Float, y: Float) = Keypoint(id = id, x = x, y = y, confidence = 0.9f)

    // 肩(11)・耳(7)。耳が肩の真上にある姿勢。
    private fun uprightFrame(timestamp: Long = 1000L) = PoseFrame(
        timestamp = timestamp,
        keypoints = listOf(keypoint(11, 50.0f, 50.0f), keypoint(7, 50.0f, 40.0f)),
        presence = DetectionPresence.DETECTED,
    )

    @Test
    fun goodPostureWhenEarIsAboveShoulder() {
        val verdict = analyzer.analyze(uprightFrame(), reference)

        assertEquals(DisplayedPosture.GOOD, verdict.verdict)
    }

    @Test
    fun slouchWhenEarProtrudesForward() {
        // 耳が肩から前方(+x)へ20突出する: 角度90°・距離20の両方が閾値超過。
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(keypoint(11, 50.0f, 50.0f), keypoint(7, 70.0f, 50.0f)),
            presence = DetectionPresence.DETECTED,
        )

        val verdict = analyzer.analyze(frame, reference)

        assertEquals(DisplayedPosture.SLOUCH, verdict.verdict)
    }

    @Test
    fun slouchWhenAngleExceedsThresholdEvenIfDistanceIsSmall() {
        // dx=10, dy=-10: 角度45°(閾値超過)だが距離10(閾値内)。
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(keypoint(11, 50.0f, 50.0f), keypoint(7, 60.0f, 40.0f)),
            presence = DetectionPresence.DETECTED,
        )

        val verdict = analyzer.analyze(frame, reference)

        assertEquals(DisplayedPosture.SLOUCH, verdict.verdict)
    }

    @Test
    fun slouchWhenForwardDistanceExceedsThresholdEvenIfAngleIsSmall() {
        // dx=20, dy=-80: 角度約14°(閾値内)だが距離20(閾値超過)。
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(keypoint(11, 30.0f, 90.0f), keypoint(7, 50.0f, 10.0f)),
            presence = DetectionPresence.DETECTED,
        )

        val verdict = analyzer.analyze(frame, reference)

        assertEquals(DisplayedPosture.SLOUCH, verdict.verdict)
    }

    @Test
    fun notDetectedWhenPresenceIsNotDetected() {
        val frame = PoseFrame(1000L, emptyList(), DetectionPresence.NOT_DETECTED)

        val verdict = analyzer.analyze(frame, reference)

        assertEquals(DisplayedPosture.NOT_DETECTED, verdict.verdict)
    }

    @Test
    fun verdictIdAndTimestampMirrorFrameTimestamp() {
        val frame = PoseFrame(1234L, emptyList(), DetectionPresence.NOT_DETECTED)

        val verdict = analyzer.analyze(frame, reference)

        assertEquals("verdict-1234", verdict.id)
        assertEquals(1234L, verdict.timestamp)
    }

    @Test
    fun zeroTimestampIsAccepted() {
        val verdict = analyzer.analyze(uprightFrame(timestamp = 0L), reference)

        assertEquals("verdict-0", verdict.id)
        assertEquals(0L, verdict.timestamp)
        assertEquals(DisplayedPosture.GOOD, verdict.verdict)
    }

    @Test
    fun missingEarFallsBackToGoodWithoutThrowing() {
        // 肩のみ存在し耳が無い場合は角度・距離とも0として GOOD にフォールバックする。
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(keypoint(11, 50.0f, 50.0f)),
            presence = DetectionPresence.DETECTED,
        )

        val verdict = analyzer.analyze(frame, reference)

        assertEquals(DisplayedPosture.GOOD, verdict.verdict)
    }

    @Test
    fun missingShoulderFallsBackToGoodWithoutThrowing() {
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(keypoint(7, 50.0f, 40.0f)),
            presence = DetectionPresence.DETECTED,
        )

        val verdict = analyzer.analyze(frame, reference)

        assertEquals(DisplayedPosture.GOOD, verdict.verdict)
    }
}
