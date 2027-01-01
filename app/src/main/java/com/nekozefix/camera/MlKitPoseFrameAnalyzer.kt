package com.nekozefix.camera

import android.os.SystemClock
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.annotation.OptIn
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.nekozefix.types.DetectionPresence
import com.nekozefix.types.Keypoint
import com.nekozefix.types.PoseFrame

/**
 * CameraX の [ImageAnalysis] フレームを ML Kit Pose Detection に流し、
 * 純Kotlin側の [PoseFrame] へ変換してコールバックするアナライザ。
 * ランドマーク座標は画像サイズに対する比率を [0, 100] に正規化する
 * ([com.nekozefix.domain.PostureAnalyzer] の入力規約に合わせる)。
 */
class MlKitPoseFrameAnalyzer(
    private val onFrame: (PoseFrame) -> Unit,
) : ImageAnalysis.Analyzer {

    private val options = PoseDetectorOptions.Builder()
        .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
        .build()
    private val detector = PoseDetection.getClient(options)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(proxy: ImageProxy) {
        val mediaImage = proxy.image
        if (mediaImage == null) {
            proxy.close()
            return
        }

        val rotationDegrees = proxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)
        val timestamp = SystemClock.elapsedRealtime()

        // ML Kit のランドマーク座標は回転後の画像基準。90°回転時は幅と高さを入れ替える。
        val swapped = rotationDegrees == 90 || rotationDegrees == 270
        val effectiveWidth = (if (swapped) proxy.height else proxy.width).toFloat()
        val effectiveHeight = (if (swapped) proxy.width else proxy.height).toFloat()
        val imageAspectRatio = effectiveWidth / effectiveHeight

        detector.process(inputImage)
            .addOnSuccessListener { pose ->
                val keypoints = pose.allPoseLandmarks.map { landmark ->
                    Keypoint(
                        id = landmark.landmarkType,
                        x = (landmark.position.x / effectiveWidth * 100.0f).coerceIn(0f, 100f),
                        y = (landmark.position.y / effectiveHeight * 100.0f).coerceIn(0f, 100f),
                        confidence = landmark.inFrameLikelihood.coerceIn(0.0f, 1.0f),
                    )
                }
                onFrame(
                    PoseFrame(
                        timestamp = timestamp,
                        keypoints = keypoints,
                        presence = if (keypoints.isEmpty()) {
                            DetectionPresence.NOT_DETECTED
                        } else {
                            DetectionPresence.DETECTED
                        },
                        imageAspectRatio = imageAspectRatio,
                    ),
                )
            }
            .addOnFailureListener {
                onFrame(PoseFrame(timestamp, emptyList(), DetectionPresence.NOT_DETECTED))
            }
            .addOnCompleteListener {
                proxy.close()
            }
    }

    fun shutdown() {
        detector.close()
    }
}
