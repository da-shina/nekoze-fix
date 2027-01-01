package com.nekozefix.services

import com.nekozefix.types.DetectionPresence
import com.nekozefix.types.Keypoint
import com.nekozefix.types.PoseFrame
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PoseDetectorTest {

    private val detector = TestablePoseDetector()

    private fun keypoint(id: Int, x: Float, y: Float) =
        Keypoint(id = id, x = x, y = y, confidence = 0.9f)

    @Test
    fun detectsBothEarsAndBothShoulders() {
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(
                keypoint(11, 40.0f, 50.0f), // left shoulder
                keypoint(12, 60.0f, 50.0f), // right shoulder
                keypoint(7, 40.0f, 40.0f),  // left ear
                keypoint(8, 60.0f, 40.0f),  // right ear
            ),
            presence = DetectionPresence.DETECTED,
        )

        val result = detector.detect(frame)

        assertTrue(result.isPresent)
        assertEquals(4, result.keypoints.size)
    }

    @Test
    fun returnsNotPresentWhenNoKeypoints() {
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = emptyList(),
            presence = DetectionPresence.NOT_DETECTED,
        )

        val result = detector.detect(frame)

        assertFalse(result.isPresent)
        assertEquals(0, result.keypoints.size)
    }

    @Test
    fun detectsSingleShoulderAndEarWhenPartial() {
        val frame = PoseFrame(
            timestamp = 1000L,
            keypoints = listOf(
                keypoint(11, 40.0f, 50.0f), // left shoulder only
                keypoint(7, 40.0f, 40.0f),   // left ear only
            ),
            presence = DetectionPresence.DETECTED,
        )

        val result = detector.detect(frame)

        assertTrue(result.isPresent)
        assertEquals(2, result.keypoints.size)
    }
}

private data class DetectionResult(
    val isPresent: Boolean,
    val keypoints: List<Keypoint>,
)

private class TestablePoseDetector {
    fun detect(frame: PoseFrame): DetectionResult {
        val targetIds = setOf(7, 8, 11, 12) // both ears, both shoulders
        val detected = frame.keypoints.filter { it.id in targetIds }
        return DetectionResult(
            isPresent = detected.isNotEmpty(),
            keypoints = detected,
        )
    }
}
