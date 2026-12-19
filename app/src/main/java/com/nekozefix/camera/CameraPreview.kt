package com.nekozefix.camera

import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView

/**
 * CameraX によるカメラプレビュー表示 (FR1)。
 * PreviewView を Compose でラップして表示する。実際のカメラバインドは
 * 呼び出し側のライフサイクルで行う。
 * アセット非依存、ネットワーク非依存（端末内処理のみ）。
 */
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current

    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                )
            }
        },
        modifier = modifier.fillMaxSize(),
    )
}
