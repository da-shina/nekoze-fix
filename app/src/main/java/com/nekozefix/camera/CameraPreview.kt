package com.nekozefix.camera

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.nekozefix.services.DeviceRotationService
import com.nekozefix.types.PoseFrame

/**
 * CameraX によるカメラプレビュー表示 + 前面/背面切り替え (FR1)。
 * PreviewView を Compose でラップし、ProcessCameraProvider でカメラをバインドしてプレビュー映像を表示する。
 * [switchCamera] で前面/背面カメラを切り替える。
 * [onPoseFrame] で ML Kit ポーズ推論結果を受け取る。
 * DeviceRotationService でデバイス回転角を取得し、プレビュー角を適用する (SPEC-mod-ui-06)。
 * アセット非依存、ネットワーク非依存（端末内処理のみ）。
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onCameraSwitched: ((isFront: Boolean) -> Unit)? = null,
    onPoseFrame: ((PoseFrame) -> Unit)? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current

    var isFront by remember { mutableStateOf(false) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var preview by remember { mutableStateOf<Preview?>(null) }

    // DeviceRotationService でデバイス回転角を取得し、プレビュー角と ImageAnalysis 角を適用 (SPEC-mod-ui-06)
    var targetRotation by remember { mutableIntStateOf(android.view.Surface.ROTATION_0) }
    val rotationService = remember(context) {
        DeviceRotationService(context) { rotation ->
            // プレビュー角をデバイス回転角に合わせる
            val newRotation = when {
                Math.abs(rotation.pitch) > Math.abs(rotation.roll) ->
                    if (rotation.pitch > 0f) android.view.Surface.ROTATION_180 else android.view.Surface.ROTATION_0
                else ->
                    if (rotation.roll > 0f) android.view.Surface.ROTATION_270 else android.view.Surface.ROTATION_90
            }
            targetRotation = newRotation
            preview?.setTargetRotation(newRotation)
        }
    }

    fun bindCamera() {
        val previewView = previewViewRef ?: return
        val future = ProcessCameraProvider.getInstance(context)
        cameraProvider = future.get()
        val newPreview = Preview.Builder().build()
        newPreview.setSurfaceProvider(previewView.surfaceProvider)
        preview = newPreview
        val cameraSelector = if (isFront) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        val useCases = mutableListOf<androidx.camera.core.UseCase>(newPreview)
        if (onPoseFrame != null) {
            val imageAnalysis = ImageAnalysis.Builder()
            .setTargetRotation(targetRotation)
            .build()
            imageAnalysis.setAnalyzer(
                java.util.concurrent.Executor { r -> r.run() },
                MlKitPoseFrameAnalyzer { frame -> onPoseFrame(frame) },
            )
            useCases.add(imageAnalysis)
        }
        try {
            cameraProvider?.unbindAll()
            cameraProvider?.bindToLifecycle(lifecycleOwner, cameraSelector, *useCases.toTypedArray())
        } catch (e: Exception) {
            // カメラ利用不可時はサイレントに失敗（UI はそのまま）
        }
        rotationService.start()
        onCameraSwitched?.invoke(isFront)
    }

    fun switchCamera() {
        isFront = !isFront
        bindCamera()
    }

    // カメラバインドは previewViewRef が設定された時点で1回だけ行う
    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                )
                // カメラ画像をビュー全体に引き伸ばして表示し、オーバーレイCanvasと座標系を整合
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        modifier = modifier.fillMaxSize(),
        update = { previewView ->
            previewViewRef = previewView
            if (cameraProvider == null) {
                bindCamera()
            }
        },
    )

    // カメラ切替ボタン（プレビューの右上にオーバーレイ）
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopEnd,
    ) {
        TextButton(
            onClick = { switchCamera() },
            modifier = Modifier.padding(8.dp),
        ) {
            Text(text = if (isFront) "背面" else "前面")
        }
    }
}
